package me.horse.port.service.util;

import me.horse.port.Engine;
import me.horse.port.module.Category;
import me.horse.port.module.impl.combat.antibot.AntiBotModule;
import me.horse.port.server.ServerType;
import me.horse.port.util.Timer;
import me.horse.port.util.RandomUtil;
import me.horse.port.util.anticheat.ServerTracker;
import me.horse.port.util.anticheat.blocker.BlockerState;
import me.horse.port.util.anticheat.model.AntiCheatModel;
import me.horse.port.logging.Logger;
import me.horse.port.logging.LogLevel;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import it.unimi.dsi.fastutil.chars.CharArrayList;
import net.minecraft.util.EnumChatFormatting;
import me.horse.port.tag.PlayerTag;
import net.minecraft.client.Minecraft;
import java.net.InetAddress;

public final class ServiceUtil {
    public static boolean pendingTasksReady = true;
    public static double movementAdjustment = new java.util.Random().nextDouble();
    public static int preferredConfigurationId;

    private ServiceUtil() {
    }

    public static boolean isPlayerStateRestricted() {
        return false;
    }

    public static void reportFeatureUse(Object feature) {
    }

    public static String formatAddress(BlockerState address) {
        String result = address.field12 + ":" + address.field48;
        if (result.length() >= 162) result = result.substring(0, 160);
        InetAddress resolved = address.field16;
        if (resolved != null) result += " " + resolved.getHostAddress();
        return result;
    }

    public static boolean isValidName(String name) {
        return name.length() >= 3 && name.matches("^[a-zA-Z0-9]*$") && name.length() <= 16;
    }

    public static void closeOverlay(boolean scheduled, Runnable action) {
        if (scheduled) Minecraft.getMinecraft().addScheduledTask(action);
        else action.run();
    }

    public static boolean isActiveModel(Object model) {
        BlockerState state = ServerTracker.INSTANCE.serverState;
        if (state == null || state.antiCheatModel == null) return false;
        AntiCheatModel current = state.antiCheatModel;
        return current.serverType == model && current.isAllChecksPassed();
    }

    public static void sendToBackend(byte[] packet) {
    }

    public static int addServerDelay(int delay) {
        BlockerState state = ServerTracker.INSTANCE.serverState;
        if (state == null) return delay + 50;
        var watcher = state.packetWatcher;
        int average = watcher.delayCount == 0 ? 0 : watcher.totalDelay / watcher.delayCount;
        return delay + Math.max(average, 50);
    }

    public static void runPendingTasks() {
    }
}
