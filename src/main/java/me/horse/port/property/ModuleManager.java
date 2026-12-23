package me.horse.port.property;

import me.horse.port.module.Module;
import me.horse.port.module.Category;
import me.horse.port.util.HashUtil;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ModuleManager extends Manager<Module> {
    public final Map<Class<? extends Module>, Module> byClass;
    public Object field20;

    public ModuleManager() {
        byClass = new HashMap<>();
        add(new me.horse.port.module.impl.combat.killaura.KillAuraModule());
        add(new me.horse.port.module.impl.combat.velocity.VelocityModule());
        add(new me.horse.port.module.impl.combat.antibot.AntiBotModule());
        add(new me.horse.port.module.impl.combat.autoblock.AutoBlockModule());
        add(new me.horse.port.module.impl.combat.criticals.CriticalsModule());
        add(new me.horse.port.module.impl.combat.MoreKnockbackModule());
        add(new me.horse.port.module.impl.combat.backtrack.LagBreakModule());
        add(new me.horse.port.module.impl.combat.backtrack.BackTrackModule());
        add(new me.horse.port.module.impl.combat.HitSelectModule());
        add(new me.horse.port.module.impl.combat.displacement.DisplacementModule());
        add(new me.horse.port.module.impl.combat.autoheal.AutoHealModule());
        add(new me.horse.port.module.impl.combat.NoClickDelayModule());
        add(new me.horse.port.module.impl.combat.antifireball.AntiFireballModule());
        add(new me.horse.port.module.impl.combat.builder.BuilderModule());
        add(new me.horse.port.module.impl.combat.TeamsDetectionModule());
        add(new me.horse.port.module.impl.combat.ReachModule());
        add(new me.horse.port.module.impl.combat.HitboxesModule());
        add(new me.horse.port.module.impl.combat.RegenModule());
        add(new me.horse.port.module.impl.player.AntiCheatModule());
        add(new me.horse.port.module.impl.player.inventory.InventoryModule());
        add(new me.horse.port.module.impl.player.AntiDebuffModule());
        add(new me.horse.port.module.impl.player.AutoRespawnModule());
        add(new me.horse.port.module.impl.player.GameSpeedModule());
        add(new me.horse.port.module.impl.player.NoRotateModule());
        add(new me.horse.port.module.impl.player.BlinkModule());
        add(new me.horse.port.module.impl.player.BlockSwapModule());
        add(new me.horse.port.module.impl.player.nofall.NoFallModule());
        add(new me.horse.port.module.impl.player.fastuse.FastUseModule());
        add(new me.horse.port.module.impl.player.FastPlaceModule());
        add(new me.horse.port.module.impl.player.DropConfirmModule());
        add(new me.horse.port.module.impl.player.breaker.BreakerModule());
        add(new me.horse.port.module.impl.player.autopotion.AutoPotionModule());
        add(new me.horse.port.module.impl.player.AntiAimModule());
        add(new me.horse.port.module.impl.player.killevent.KillEventModule());
        add(new me.horse.port.module.impl.player.ghosthand.GhostHandModule());
        add(new me.horse.port.module.impl.movement.inventorymove.InventoryMoveModule());
        add(new me.horse.port.module.impl.movement.PearlAssistModule());
        add(new me.horse.port.module.impl.movement.noslowdown.NoSlowdownModule());
        add(new me.horse.port.module.impl.movement.scaffold.ScaffoldModule());
        add(new me.horse.port.module.impl.movement.scaffold.SprintScaffoldModule());
        add(new me.horse.port.module.impl.movement.flight.FlightModule());
        add(new me.horse.port.module.impl.movement.speed.SpeedModule());
        add(new me.horse.port.module.impl.movement.sprint.SprintModule());
        add(new me.horse.port.module.impl.movement.step.StepModule());
        add(new me.horse.port.module.impl.movement.TerrainModule());
        add(new me.horse.port.module.impl.movement.longjump.LongJumpModule());
        add(new me.horse.port.module.impl.movement.jesus.JesusModule());
        add(new me.horse.port.module.impl.movement.SafeWalkModule());
        add(new me.horse.port.module.impl.player.AntiAFKModule());
        add(new me.horse.port.module.impl.movement.MovementFixModule());
        add(new me.horse.port.module.impl.movement.highjump.HighJumpModule());
        add(new me.horse.port.module.impl.movement.DoubleJumpModule());
        add(new me.horse.port.module.impl.movement.StasisModule());
        add(new me.horse.port.module.impl.exploit.ChatFilterModule());
        add(new me.horse.port.module.impl.exploit.phase.PhaseModule());
        add(new me.horse.port.module.impl.exploit.disabler.DisablerModule());
        add(new me.horse.port.module.impl.exploit.AntiSpleefModule());
        add(new me.horse.port.module.impl.exploit.ClientSpooferModule());
        add(new me.horse.port.module.impl.exploit.PluginScannerModule());
        add(new me.horse.port.module.impl.player.NoChatCloseModule());
        add(new me.horse.port.module.impl.movement.NoJumpDelayModule());
        add(new me.horse.port.module.impl.player.autorewound.AutoRewoundModule());
        add(new me.horse.port.module.impl.exploit.IncognitoModule());
        add(new me.horse.port.module.impl.combat.KnockbackDelayModule());
        add(new me.horse.port.module.impl.combat.AutoClickerModule());
        add(new me.horse.port.module.impl.combat.targetstrafe.TargetStrafeModule());
        add(new me.horse.port.module.impl.movement.antivoid.AntiVoidModule());
        add(new me.horse.port.module.impl.combat.TPAuraModule());
        add(new me.horse.port.module.impl.player.InboundBlinkModule());
        for (Module module : view) byClass.put(module.getClass(), module);
        Arrays.stream(Category.values()).forEach(category -> {
            populateCategory(category);
        });
    }

    public void populateCategory(Category category) {
        List<Module> modules = view.stream().filter(module -> {
            return module.category.equals(category);
        }).collect(Collectors.toList());
        if (category.modules == null) category.modules = modules;
    }

    @Override
    public boolean matches(Module module, Object key) {
        if (key instanceof String) {
            return ((String) key).equalsIgnoreCase(module.name)
                || ((String) key).equalsIgnoreCase(module.name.replaceAll(" ", ""));
        }
        if (key instanceof Class<?>) return module.getClass() == key;
        return key instanceof Number && ((Number) key).intValue() == HashUtil.hash(module.name);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> type) {
        return (T) byClass.get(type);
    }
}
