package me.horse.core.module;

import me.horse.module.Category;
import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;

import static me.horse.module.Category.*;

final class Catalog {
    private static final Map<String, Object[]> INFO = new HashMap<>();

    static {
        add("AimAssist", COMBAT, "Pulls your aim toward targets");
        add("AutoClicker", COMBAT, "Clicks for you while holding attack");
        add("KillAura", COMBAT, "Attacks targets around you", Keyboard.KEY_E);
        add("Velocity", COMBAT, "Cuts or delays knockback");
        add("Reach", COMBAT, "Hits from further away");
        add("HitSelect", COMBAT, "Only lets hits through at good moments");
        add("WTap", COMBAT, "Resets sprint after hits for more knockback");
        add("NoHitDelay", COMBAT, "Removes the miss click cooldown");
        add("AntiFireball", COMBAT, "Hits fireballs away");
        add("GhostHand", COMBAT, "Clicks through certain entities");
        add("TargetStrafe", COMBAT, "Circles around the aura target");
        add("LagRange", COMBAT, "Lags you out near enemies to get first hit");
        add("AutoHeal", COMBAT, "Uses heads, soups and potions when low");

        add("Sprint", MOVEMENT, "Always sprints");
        add("KeepSprint", MOVEMENT, "Keeps sprint speed when hitting");
        add("NoSlow", MOVEMENT, "No slowdown while using items");
        add("SafeWalk", MOVEMENT, "Stops you walking off edges");
        add("Speed", MOVEMENT, "Moves faster");
        add("InvWalk", MOVEMENT, "Walk with inventories open");
        add("NoJumpDelay", MOVEMENT, "Removes the delay between jumps");
        add("Fly", MOVEMENT, "Lets you fly");
        add("LongJump", MOVEMENT, "Jumps further");
        add("Jesus", MOVEMENT, "Walk on water");
        add("Timer", MOVEMENT, "Changes game speed");
        add("AntiVoid", MOVEMENT, "Saves you when falling into the void");

        add("Scaffold", PLAYER, "Places blocks under you", Keyboard.KEY_L);
        add("BridgeAssist", PLAYER, "Sneaks for you at block edges while bridging");
        add("Clutch", PLAYER, "Places a block under you when you fall or get knocked off");
        add("FastPlace", PLAYER, "Places blocks faster");
        add("SpeedMine", PLAYER, "Breaks blocks faster", "FastMine");
        add("Blink", PLAYER, "Holds your packets then sends them at once");
        add("AutoTool", PLAYER, "Swaps to the best tool");
        add("NoFall", PLAYER, "Cancels fall damage");
        add("ChestStealer", PLAYER, "Takes items out of chests");
        add("InvManager", PLAYER, "Sorts and cleans your inventory");
        add("BedNuker", PLAYER, "Breaks beds through walls");
        add("AntiObbyTrap", PLAYER, "Mines out when you get trapped");
        add("NoRotate", PLAYER, "Ignores server set rotations");

        add("ESP", RENDER, "Highlights players");
        add("NameTags", RENDER, "Better name tags");
        add("Chams", RENDER, "See players through walls");
        add("ChestESP", RENDER, "Highlights chests");
        add("BedESP", RENDER, "Highlights beds");
        add("ItemESP", RENDER, "Highlights dropped items");
        add("Tracers", RENDER, "Lines to players");
        add("Trajectories", RENDER, "Shows where projectiles land");
        add("Indicators", RENDER, "Arrows to incoming projectiles");
        add("TargetHUD", RENDER, "Shows info on your target");
        add("NoHurtCam", RENDER, "Less screen shake on hit");
        add("AntiDebuff", RENDER, "Hides blindness and nausea");
        add("Fullbright", RENDER, "Max brightness");
        add("Xray", RENDER, "See ores through blocks");
        add("ViewClip", RENDER, "Third person camera clips through blocks");
        add("BedTracker", RENDER, "Tells you when your bed is in danger");

        add("MCF", MISC, "Middle click to friend players");
        add("NickHider", MISC, "Hides your name");
        add("AntiObfuscate", MISC, "Removes obfuscated chat text");
        add("Spammer", MISC, "Spams a message");
        add("LightningTracker", MISC, "Shows where lightning strikes");
        add("HUD", MISC, "");
    }

    private static void add(String id, Category category, String description) {
        add(id, category, description, Keyboard.KEY_NONE, id);
    }

    private static void add(String id, Category category, String description, int key) {
        add(id, category, description, key, id);
    }

    private static void add(String id, Category category, String description, String display) {
        add(id, category, description, Keyboard.KEY_NONE, display);
    }

    private static void add(String id, Category category, String description, int key, String display) {
        INFO.put(id, new Object[]{category, description, key, display});
    }

    private static Object[] info(String id) {
        Object[] info = INFO.get(id);
        return info != null ? info : new Object[]{MISC, "", Keyboard.KEY_NONE, id};
    }

    static Category category(String id) {
        return (Category) info(id)[0];
    }

    static String description(String id) {
        return (String) info(id)[1];
    }

    static int key(String id, int fallback) {
        int key = (int) info(id)[2];
        return key != Keyboard.KEY_NONE ? key : fallback;
    }

    static String name(String id) {
        return (String) info(id)[3];
    }

    // their hud stays off, ours draws the module list
    static boolean enabled(String id, boolean fallback) {
        return !id.equals("HUD") && fallback;
    }
}
