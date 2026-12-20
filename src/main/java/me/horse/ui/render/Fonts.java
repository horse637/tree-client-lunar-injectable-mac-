package me.horse.ui.render;

import me.horse.Tree;

import java.awt.Font;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public final class Fonts {
    private static final String TEXT = buildTextCharset();
    private static final Map<String, Font> FACES = new HashMap<>();
    private static final Map<String, TextRenderer> CACHE = new HashMap<>();

    private Fonts() {
    }

    public static TextRenderer regular(float size) {
        return get("inter-regular", size, TEXT);
    }

    public static TextRenderer medium(float size) {
        return get("inter-medium", size, TEXT);
    }

    public static TextRenderer semibold(float size) {
        return get("inter-semibold", size, TEXT);
    }

    public static TextRenderer icons(float size) {
        return get("icons", size, Icons.ALL);
    }

    private static TextRenderer get(String face, float size, String charset) {
        return CACHE.computeIfAbsent(face + size, k -> new TextRenderer(face(face), size, charset));
    }

    private static Font face(String name) {
        return FACES.computeIfAbsent(name, n -> {
            try (InputStream in = Fonts.class.getResourceAsStream("/assets/tree/fonts/" + n + ".ttf")) {
                return Font.createFont(Font.TRUETYPE_FONT, in);
            } catch (Exception e) {
                Tree.LOGGER.error("Could not load font {}", n, e);
                return new Font(Font.SANS_SERIF, Font.PLAIN, 1);
            }
        });
    }

    private static String buildTextCharset() {
        StringBuilder sb = new StringBuilder();
        for (char c = 32; c < 127; c++) sb.append(c);
        for (char c = 160; c < 256; c++) sb.append(c);
        return sb.append("\u2022\u2026\u2013\u2014\u2190\u2191\u2192\u2193").toString();
    }
}
