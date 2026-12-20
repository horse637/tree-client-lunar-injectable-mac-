package me.horse.port.module.impl.render.hud.playerlist;

import net.minecraft.util.EnumChatFormatting;

final class TeamColorSwitchMap {

    static final int[] COLOR = new int[EnumChatFormatting.values().length];

    static {
        COLOR[EnumChatFormatting.RED.ordinal()] = 1;
        COLOR[EnumChatFormatting.BLUE.ordinal()] = 2;
        COLOR[EnumChatFormatting.GREEN.ordinal()] = 3;
        COLOR[EnumChatFormatting.YELLOW.ordinal()] = 4;
        COLOR[EnumChatFormatting.AQUA.ordinal()] = 5;
        COLOR[EnumChatFormatting.WHITE.ordinal()] = 6;
        COLOR[EnumChatFormatting.LIGHT_PURPLE.ordinal()] = 7;
        COLOR[EnumChatFormatting.DARK_GRAY.ordinal()] = 8;
    }
}
