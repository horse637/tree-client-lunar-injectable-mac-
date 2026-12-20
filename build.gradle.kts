plugins {
    java
    id("net.weavemc.gradle") version "1.4.1"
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
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
}

repositories {
    mavenCentral()
    maven("https://gitlab.com/api/v4/projects/80566527/packages/maven")
    maven("https://repo.spongepowered.org/maven/")
}

dependencies {
    compileOnly("net.weavemc.api:api:1.4.1")
    compileOnly("org.spongepowered:mixin:0.8.5")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.jar {
    archiveBaseName.set("tree-lunar")
}
