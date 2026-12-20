package me.horse.ui.render;

import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

final class Shader {
    private final int program;
    private final Map<String, Integer> uniforms = new HashMap<>();

    Shader(String name) throws IOException {
        int vert = compile(GL20.GL_VERTEX_SHADER, read(name + ".vsh"));
        int frag = compile(GL20.GL_FRAGMENT_SHADER, read(name + ".fsh"));
        program = GL20.glCreateProgram();
        GL20.glAttachShader(program, vert);
        GL20.glAttachShader(program, frag);
        GL20.glLinkProgram(program);
        GL20.glDeleteShader(vert);
        GL20.glDeleteShader(frag);
        if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            throw new IOException("link failed: " + GL20.glGetProgramInfoLog(program, 1024));
        }
    }

    void bind() {
        GL20.glUseProgram(program);
    }

    static void unbind() {
        GL20.glUseProgram(0);
    }

    void set(String name, float... v) {
        int loc = uniforms.computeIfAbsent(name, n -> GL20.glGetUniformLocation(program, n));
        switch (v.length) {
            case 1: GL20.glUniform1f(loc, v[0]); break;
            case 2: GL20.glUniform2f(loc, v[0], v[1]); break;
            case 3: GL20.glUniform3f(loc, v[0], v[1], v[2]); break;
            case 4: GL20.glUniform4f(loc, v[0], v[1], v[2], v[3]); break;
            default: throw new IllegalArgumentException();
        }
    }

    private static int compile(int type, String source) throws IOException {
        int id = GL20.glCreateShader(type);
        GL20.glShaderSource(id, source);
        GL20.glCompileShader(id);
        if (GL20.glGetShaderi(id, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            throw new IOException("compile failed: " + GL20.glGetShaderInfoLog(id, 1024));
        }
        return id;
    }

    private static String read(String file) throws IOException {
        try (InputStream in = Shader.class.getResourceAsStream("/assets/tree/shaders/" + file)) {
            if (in == null) throw new IOException("missing " + file);
            return IOUtils.toString(in, StandardCharsets.UTF_8);
        }
    }
}
