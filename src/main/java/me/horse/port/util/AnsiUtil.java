package me.horse.port.util;

import net.minecraft.util.EnumChatFormatting;

public final class AnsiUtil {
    public static final java.util.regex.Pattern ANSI_PATTERN;
    public static final java.util.Map<Integer, net.minecraft.util.EnumChatFormatting> ANSI_FORMATS;
    static {
        ANSI_PATTERN = java.util.regex.Pattern.compile("\\u001B\\[[0-?]*[ -/]*[@-~]");
        ANSI_FORMATS = java.util.Map.of(0, EnumChatFormatting.RESET, 1, EnumChatFormatting.BOLD,
                3, EnumChatFormatting.ITALIC, 23, EnumChatFormatting.RESET, 39, EnumChatFormatting.WHITE,
                21, EnumChatFormatting.UNDERLINE, 33, net.minecraft.util.EnumChatFormatting.YELLOW);
    }
    public static String stripAnsi(String text) { return ANSI_PATTERN.matcher(text).replaceAll(""); }
}
