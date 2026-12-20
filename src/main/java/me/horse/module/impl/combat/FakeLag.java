package me.horse.module.impl.combat;

import me.horse.event.Listener;
import me.horse.event.Subscribe;
import me.horse.event.impl.Render3DEvent;
import me.horse.event.impl.TickEvent;
import me.horse.module.Category;
import me.horse.module.Module;
import me.horse.module.ModuleInfo;
import me.horse.setting.BooleanSetting;
import me.horse.setting.ColorSetting;
import me.horse.setting.ModeSetting;
import me.horse.setting.NumberSetting;
import me.horse.ui.Theme;
import me.horse.util.InvUtil;
import me.horse.util.LagManager;
import me.horse.util.Render3D;
import me.horse.util.TargetUtil;
import net.minecraft.util.Vec3;

// holds your packets back so you look laggy to everyone else
@ModuleInfo(name = "FakeLag", description = "Delays your packets to look laggy", category = Category.COMBAT)
public final class FakeLag extends Module {
    private final ModeSetting mode = register(new ModeSetting("Mode", "Static", "Static", "Pulse"));
    private final NumberSetting inbound = register(new NumberSetting("Inbound", 50, 0, 1000, 10).unit("ms"));
    private final NumberSetting outbound = register(new NumberSetting("Outbound", 50, 0, 1000, 10).unit("ms"));
    private final BooleanSetting realtimeDamage = register(new BooleanSetting("Realtime damage", false));
    private final BooleanSetting nearEnemy = register(new BooleanSetting("Only near enemies", false));
    private final NumberSetting enemyRange = register(new NumberSetting("Enemy range", 6, 3, 12, 0.5)).visibleWhen(nearEnemy::isEnabled);
    private final BooleanSetting holdingWeapon = register(new BooleanSetting("Holding weapon", false));
    private final BooleanSetting attacked = register(new BooleanSetting("Attacked", false));
    private final BooleanSetting inGame = register(new BooleanSetting("No screen open", false));
    private final BooleanSetting showServer = register(new BooleanSetting("Show server position", true));
    private final ColorSetting serverColour = register(new ColorSetting("Server position colour", 0xFFFF5555, Theme.PRESETS)).visibleWhen(showServer::isEnabled);

    private int attackedTicks;
    private int lastAttacker;
    private long pulseIn, pulseOut;

    public FakeLag() {
        group("Delay", mode, inbound, outbound, realtimeDamage);
        group("Conditions", nearEnemy, enemyRange, holdingWeapon, attacked, inGame);
        group("Visuals", showServer, serverColour);
    }

    @Override
    public String getSuffix() {
        return mode.get();
    }

    @Override
    protected void onDisable() {
        LagManager.clear(this);
    }

    private boolean active() {
        if (!isInGame() || inGame.isEnabled() && mc.currentScreen != null) return false;
        if (holdingWeapon.isEnabled() && !InvUtil.holdingWeapon()) return false;
        if (attacked.isEnabled() && attackedTicks == 0) return false;
        return !nearEnemy.isEnabled() || TargetUtil.closestEnemy(enemyRange.getDouble()) != null;
    }

    @Subscribe
    private final Listener<TickEvent> onTick = e -> {
        if (!isInGame()) return;
        if (attackedTicks > 0) attackedTicks--;
        int by = mc.thePlayer.getLastAttackerTime();
        if (by != lastAttacker) attackedTicks = 20;
        lastAttacker = by;

        if (!active()) {
            LagManager.clear(this);
            return;
        }
        if (mode.is("Static")) {
            LagManager.set(this, inbound.getInt(), outbound.getInt(), realtimeDamage.isEnabled());
            return;
        }
        // pulse: hold everything, dump it all at once every interval
        LagManager.set(this, inbound.getInt() > 0 ? LagManager.HOLD : 0, outbound.getInt() > 0 ? LagManager.HOLD : 0, realtimeDamage.isEnabled());
        pulseIn -= 50;
        pulseOut -= 50;
        if (pulseIn <= 0) {
            LagManager.flushIn();
            pulseIn += inbound.getInt();
        }
        if (pulseOut <= 0) {
            LagManager.flushOut();
            pulseOut += outbound.getInt();
        }
    };

    @Subscribe
    private final Listener<Render3DEvent> onRender = e -> {
        Vec3 pos = LagManager.serverPos();
        if (showServer.isEnabled() && pos != null && mc.gameSettings.thirdPersonView != 0) {
            Render3D.playerBox(pos, serverColour.getRgb(), e.getPartialTicks());
        }
    };
}
