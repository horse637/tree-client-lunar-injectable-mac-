package me.horse.port.module.impl.movement.highjump;

import me.horse.port.Engine;
import me.horse.port.bind.Bind;
import me.horse.port.event.CancellablePlayerUpdateEvent;
import me.horse.port.event.EventHandler;
import me.horse.port.module.Category;
import me.horse.port.module.Module;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.KeybindSetting;
import me.horse.port.setting.ModeSetting;
import me.horse.port.setting.NumberSetting;
import me.horse.port.util.WorldUtil;

public final class HighJumpModule extends Module {
    public static HighJumpModule INSTANCE;
    public final ModeSetting<HighJumpMode> mode;
    public final NumberSetting height;
    public final NumberSetting maxJumps;
    public final BooleanSetting voidOnly;
    public final Bind holdBind;
    public int jumps;

    public HighJumpModule() {
        super("High Jump", Category.MOVEMENT);
        INSTANCE = this;
        mode = new ModeSetting<>(this, "Mode", HighJumpMode.REWOUND, HighJumpMode.values());
        height = new NumberSetting(this, "Height", 1.0D, 0.5D, 5.0D, 0.01D);
        maxJumps = new NumberSetting(this, "Max. jumps", 5, 1, 5, 1)
                .formatter(setting -> setting.getInt() == setting.getMax().intValue()
                        ? "Unlimited"
                        : Integer.toString(setting.getInt()));
        voidOnly = new BooleanSetting(this, "Void only", true, "On", "Off");
        holdBind = Engine.INSTANCE.bindManager.register("highjump.optionalbind", bindMode -> {
        }, "High Jump Bind");
        new KeybindSetting(this, "Hold Bind", holdBind);
    }

    public boolean canJump() {
        if (!isEnabled()) return false;
        if (!holdBind.isHeld()) return false;
        int max = maxJumps.getMax().intValue();
        int configured = maxJumps.getInt();
        if (configured != max && jumps >= configured) return false;
        if (voidOnly.isEnabled() && !voidOnly.isHidden()) {
            return WorldUtil.isOverVoid();
        }
        return true;
    }

    @EventHandler
    public void onUpdate(CancellablePlayerUpdateEvent event) {
        if (event.isCancelled() || mc.thePlayer == null) return;
        if (mc.thePlayer.onGround) {
            jumps = 0;
            return;
        }
        if (!canJump()) return;
        double jumpHeight = height.getDouble();
        if (mc.thePlayer.tree$lastGroundY - mc.thePlayer.posY > jumpHeight + 3.0D) {
            mc.thePlayer.motionY = jumpHeight;
            ++jumps;
        }
    }

    @Override
    public String getSuffix() {
        return mode.getValue().getName();
    }
}
