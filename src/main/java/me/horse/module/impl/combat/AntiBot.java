package me.horse.module.impl.combat;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.TickEvent;
import me.horse.event.impl.WorldLoadEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import net.minecraft.entity.player.EntityPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

// flags fake players so combat modules skip them. once someone passes a check they keep passing it
@ModuleInfo(name = "AntiBot", description = "Stops combat modules targeting server bots", category = Category.COMBAT)
public final class AntiBot extends Module {
    private final NumberSetting minAge = register(new NumberSetting("Minimum entity age", 0, 0, 10, 0.05).unit("s"));
    private final BooleanSetting stationary = register(new BooleanSetting("Always stationary", false));
    private final ModeSetting invalidUuid = register(new ModeSetting("Invalid UUID", "Stationary only", "Off", "Stationary only", "Always"));
    private final BooleanSetting sleeping = register(new BooleanSetting("Sleeping", false));
    private final BooleanSetting invisible = register(new BooleanSetting("Always invisible", true));
    private final BooleanSetting username = register(new BooleanSetting("Invalid username", true));

    private static final Set<Integer> bots = new HashSet<>();
    private final Map<UUID, Track> tracked = new HashMap<>();

    private static final class Track {
        double moved;
        boolean age, visible, name;
    }

    public AntiBot() {
        group("Checks", minAge, stationary, invalidUuid, sleeping, invisible, username);
    }

    public static boolean flagged(EntityPlayer p) {
        return bots.contains(p.getEntityId());
    }

    @Override
    protected void onDisable() {
        bots.clear();
        tracked.clear();
    }

    @Subscribe
    private final Listener<WorldLoadEvent> onWorld = e -> onDisable();

    @Subscribe
    private final Listener<TickEvent> onTick = e -> {
        if (!isInGame()) return;
        bots.clear();
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            if (p == mc.thePlayer) continue;
            Track t = tracked.computeIfAbsent(p.getUniqueID(), k -> new Track());
            double dx = p.prevPosX - p.posX, dz = p.prevPosZ - p.posZ;
            t.moved += dx * dx + dz * dz;
            if (bot(p, t)) bots.add(p.getEntityId());
        }
    };

    private boolean bot(EntityPlayer p, Track t) {
        // offline-mode style uuids are version 2 on most server npc plugins
        boolean v2 = p.getUniqueID().version() == 2;
        if (stationary.isEnabled() && t.moved < 1) return true;
        if (!invalidUuid.is("Off") && v2 && (t.moved < 1 || invalidUuid.is("Always"))) return true;
        if (sleeping.isEnabled() && p.isPlayerSleeping()) return true;
        if (invisible.isEnabled() && !t.visible) {
            if (p.isInvisibleToPlayer(mc.thePlayer) && noArmor(p)) return true;
            if (p.ticksExisted >= 21) t.visible = true;
        }
        if (minAge.getDouble() > 0 && !t.age) {
            if (p.ticksExisted < minAge.getDouble() * 20) return true;
            t.age = true;
        }
        if (username.isEnabled() && !t.name) {
            if (!validName(p.getName())) return true;
            t.name = true;
        }
        return false;
    }

    private static boolean noArmor(EntityPlayer p) {
        for (int i = 0; i < 4; i++) if (p.inventory.armorInventory[i] != null) return false;
        return true;
    }

    private static boolean validName(String name) {
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '\u00a7') {
                i++;
                continue;
            }
            if (Character.isLetterOrDigit(c) && c < 128 || c == '_') return true;
        }
        return false;
    }
}
