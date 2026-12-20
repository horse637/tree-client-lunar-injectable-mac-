package me.horse.port.util;

import net.minecraft.client.gui.*;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import me.horse.port.Engine;
import me.horse.port.logging.Logger;
import me.horse.port.logging.LogLevel;
import me.horse.port.setting.Setting;

public final class ScreenUtil implements MinecraftInstance {
    public static boolean isScreenOpen() {
        return mc.currentScreen != null || Engine.inventoryStateTracker.open;
    }

    public static boolean isContainerOpen(Class<?>... types) {
        if (mc.currentScreen == null) return false;
        for (Class<?> type : types) if (type.isInstance(mc.currentScreen)) return true;
        return false;
    }

    public static boolean isAnyScreenOpen() {
        return mc != null && mc.currentScreen != null;
    }

    public static java.util.function.BooleanSupplier clientScreen = () -> false;

    public static boolean isClientScreenOpen() {
        return clientScreen.getAsBoolean();
    }

    public static boolean isSettingsScreenOpen() {
        return isContainerOpen(GuiSnooper.class, net.minecraft.client.gui.achievement.GuiAchievements.class,
                GuiScreenResourcePacks.class, GuiControls.class, GuiIngameMenu.class, ScreenChatOptions.class,
                GuiVideoSettings.class, GuiLanguage.class, GuiScreenOptionsSounds.class, GuiCustomizeSkin.class, GuiOptions.class);
    }

    public static boolean canMoveInScreen() {
        if (mc != null && mc.currentScreen != null && mc.currentScreen.getClass() == GuiContainerCreative.class
                && GuiContainerCreative.selectedTabIndex == 5) return true;
        return mc.currentScreen instanceof GuiChat;
    }
}
