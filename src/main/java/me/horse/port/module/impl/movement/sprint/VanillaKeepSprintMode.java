package me.horse.port.module.impl.movement.sprint;

import me.horse.port.event.AttackSlowdownEvent;
import me.horse.port.event.EventHandler;
import me.horse.port.setting.BooleanSetting;
import me.horse.port.setting.NumberSetting;
import me.horse.port.setting.SettingContainer;

public final class VanillaKeepSprintMode extends KeepSprintMode {
    public static VanillaKeepSprintMode INSTANCE;
    public final NumberSetting slowdown;
    public final BooleanSetting sprintReset;

    public VanillaKeepSprintMode(SprintModule module, SettingContainer parent) {
        super(module, "Vanilla");
        INSTANCE = this;
        slowdown = new NumberSetting(parent, "Slowdown", 0, 0, 100, 1,
                () -> module.keepSprintMode.getValue() != this);
        slowdown.formatter(setting -> setting.getInt() == 40 ? "Default" : setting.getInt() + "%");
        sprintReset = new BooleanSetting(parent, "Sprint reset", false,
                () -> module.keepSprintMode.getValue() != this);
    }

    @EventHandler
    public void onAttackSlowdown(AttackSlowdownEvent event) {
        if (!isActive()) return;
        if (sprintReset.isEnabled() && SprintModule.shouldResetSprint()) {
            event.factor = 0.6D;
            return;
        }
        event.factor = 1.0D - slowdown.getValue().doubleValue() / 100.0D;
    }
}
