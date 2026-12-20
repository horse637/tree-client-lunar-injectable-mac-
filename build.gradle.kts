import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.FieldNode
import org.objectweb.asm.tree.MethodInsnNode
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

buildscript {
    repositories { mavenCentral() }
    dependencies { classpath("org.ow2.asm:asm-tree:9.7.1") }
}

plugins {
    java
    id("net.weavemc.gradle") version "1.4.1"
    id("com.gradleup.shadow") version "9.2.2"
}

group = "me.horse"
version = project.property("version") as String

weave {
    configure {
        name = "Tree"
        modId = "tree"
        entryPoints = listOf("me.horse.TreeMod")
        tweakers = listOf("me.horse.TreeTweaker")
        mixinConfigs = listOf("mixins.tree.json")
        mcpMappings()
    }
    version("1.8.9")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

repositories {
    mavenCentral()
    maven("https://gitlab.com/api/v4/projects/80566527/packages/maven")
    maven("https://repo.spongepowered.org/maven/")
}

val shade: Configuration by configurations.creating

dependencies {
    compileOnly("net.weavemc.api:api:1.4.1")
    compileOnly("org.spongepowered:mixin:0.8.5")
    implementation("it.unimi.dsi:fastutil:8.5.12")
    implementation("org.joml:joml:1.10.5")
    shade("it.unimi.dsi:fastutil:8.5.12")
    shade("org.joml:joml:1.10.5")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-nowarn", "-Xmaxerrs", "10000"))
}

// game classes as the compiler sees them: everything public, plus the fields the widener adds at runtime
val mcJar = layout.projectDirectory.file(".gradle/weave/client-mcp-named.jar")
val fieldsFile = layout.projectDirectory.file("src/main/resources/tree-fields.txt")
val overlayJar = layout.buildDirectory.file("tree/mc-overlay.jar")
val accessFile = layout.buildDirectory.file("tree/access/tree-access.txt")

fun pub(acc: Int) = (acc and (Opcodes.ACC_PRIVATE or Opcodes.ACC_PROTECTED).inv()) or Opcodes.ACC_PUBLIC

fun readFields(): Map<String, List<List<String>>> = fieldsFile.asFile.readLines()
    .map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
    .map { it.split(Regex("\\s+")) }.groupBy { it[0] }

val treeOverlay by tasks.registering {
    inputs.file(mcJar)
    inputs.file(fieldsFile)
    outputs.file(overlayJar)
    doLast {
        val add = readFields()
        val out = overlayJar.get().asFile
        out.parentFile.mkdirs()
        ZipFile(mcJar.asFile).use { zip ->
            ZipOutputStream(out.outputStream()).use { zos ->
                for (e in zip.entries()) {
                    var bytes = zip.getInputStream(e).readBytes()
                    if (e.name.startsWith("net/minecraft/") && e.name.endsWith(".class")) {
                        val node = ClassNode()
                        ClassReader(bytes).accept(node, 0)
                        node.access = pub(node.access)
                        node.fields.forEach { f -> f.access = pub(f.access).let { if (it and Opcodes.ACC_STATIC == 0) it and Opcodes.ACC_FINAL.inv() else it } }
                        node.methods.forEach { it.access = pub(it.access) }
                        node.innerClasses.forEach { it.access = pub(it.access) }
                        add[node.name]?.forEach { node.fields.add(FieldNode(Opcodes.ACC_PUBLIC, it[1], it[2], null, null)) }
                        bytes = ClassWriter(0).also { node.accept(it) }.toByteArray()
                    }
                    zos.putNextEntry(ZipEntry(e.name))
                    zos.write(bytes)
                    zos.closeEntry()
                }
            }
        }
    }
}

tasks.compileJava {
    dependsOn(treeOverlay)
    classpath = files(overlayJar) + classpath
}

// which non-public game members our code actually touches, so the runtime widener only opens those
val treeAccess by tasks.registering {
    dependsOn(tasks.compileJava)
    inputs.files(tasks.compileJava.map { it.destinationDirectory })
    outputs.file(accessFile)
    doLast {
        val classes = HashMap<String, ClassNode>()
        ZipFile(mcJar.asFile).use { zip ->
            for (e in zip.entries()) if (e.name.endsWith(".class")) {
                val node = ClassNode()
                ClassReader(zip.getInputStream(e).readBytes()).accept(node, ClassReader.SKIP_CODE)
                classes[node.name] = node
            }
        }
        val out = sortedSetOf<String>()
        fun needClass(name: String) {
            val c = classes[name] ?: return
            if (c.access and Opcodes.ACC_PUBLIC == 0) out.add("c $name")
            c.outerClass?.let { needClass(it) }
            c.innerClasses.filter { it.name == name && it.access and Opcodes.ACC_PUBLIC == 0 }.forEach { out.add("i ${it.outerName ?: name} $name") }
        }
        fun field(owner: String, name: String, desc: String, write: Boolean) {
            var o: String? = owner
            while (o != null) {
                val c = classes[o] ?: return
                val f = c.fields.firstOrNull { it.name == name && it.desc == desc }
                if (f != null) {
                    needClass(o)
                    val finalWrite = write && f.access and Opcodes.ACC_FINAL != 0 && f.access and Opcodes.ACC_STATIC == 0
                    if (f.access and Opcodes.ACC_PUBLIC == 0 || finalWrite) out.add("f $o $name $desc")
                    return
                }
                o = c.superName
            }
        }
        fun method(owner: String, name: String, desc: String) {
            var o: String? = owner
            val seen = ArrayDeque<String>()
            while (o != null) {
                val c = classes[o] ?: return
                val m = c.methods.firstOrNull { it.name == name && it.desc == desc }
                if (m != null) {
                    needClass(o)
                    if (m.access and Opcodes.ACC_PUBLIC == 0) out.add("m $o $name $desc")
                    return
                }
                c.interfaces.forEach { seen.add(it) }
                o = c.superName
            }
        }
        val dir = tasks.compileJava.get().destinationDirectory.get().asFile
        dir.walkTopDown().filter { it.isFile && it.name.endsWith(".class") }.forEach { file ->
            val node = ClassNode()
            ClassReader(file.readBytes()).accept(node, 0)
            fun type(t: Type) {
                val s = if (t.sort == Type.ARRAY) t.elementType else t
                if (s.sort == Type.OBJECT && s.internalName.startsWith("net/minecraft/")) needClass(s.internalName)
            }
            node.superName?.let { if (it.startsWith("net/minecraft/")) needClass(it) }
            for (m in node.methods) {
                for (insn in m.instructions) {
                    when (insn) {
                        is FieldInsnNode -> if (insn.owner.startsWith("net/minecraft/"))
                            field(insn.owner, insn.name, insn.desc, insn.opcode == Opcodes.PUTFIELD || insn.opcode == Opcodes.PUTSTATIC)
                        is MethodInsnNode -> if (insn.owner.startsWith("net/minecraft/")) {
                            method(insn.owner, insn.name, insn.desc)
                            Type.getArgumentTypes(insn.desc).forEach { type(it) }
                        }
                        is org.objectweb.asm.tree.TypeInsnNode -> if (insn.desc.startsWith("net/minecraft/")) needClass(insn.desc)
                    }
                }
            }
        }
        // overrides of protected game methods were made public in source, that's fine at runtime
        readFields().values.flatten().forEach { out.add("a ${it[0]} ${it[1]} ${it[2]}") }
        accessFile.get().asFile.apply { parentFile.mkdirs(); writeText(out.joinToString("\n") + "\n") }
    }
}

sourceSets.main { resources.srcDir(layout.buildDirectory.dir("tree/access")) }
tasks.processResources { dependsOn(treeAccess); exclude("tree-fields.txt") }

tasks.jar {
    archiveBaseName.set("tree-lunar")
    archiveClassifier.set("thin")
}

tasks.shadowJar {
    archiveBaseName.set("tree-lunar")
    archiveClassifier.set("")
    configurations = listOf(shade)
    relocate("it.unimi.dsi.fastutil", "me.horse.lib.fastutil")
    relocate("org.joml", "me.horse.lib.joml")
    minimize()
    dependsOn(tasks.jar)
    from(tasks.jar.map { zipTree(it.archiveFile) }) { include("weave.mod.json") }
}

tasks.build { dependsOn(tasks.shadowJar) }
