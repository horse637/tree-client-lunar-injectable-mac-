package me.horse.core;

import java.lang.reflect.Field;
import java.util.ArrayList;
import me.horse.core.event.EventManager;
import me.horse.core.management.BlinkManager;
import me.horse.core.management.EnemyManager;
import me.horse.core.management.FloatManager;
import me.horse.core.management.FriendManager;
import me.horse.core.management.HurtTimeTracker;
import me.horse.core.management.LagManager;
import me.horse.core.management.LagRangeManager;
import me.horse.core.management.PacketStateTracker;
import me.horse.core.management.RotationManager;
import me.horse.core.module.Module;
import me.horse.core.module.ModuleManager;
import me.horse.core.module.modules.AimAssist;
import me.horse.core.module.modules.AntiDebuff;
import me.horse.core.module.modules.AntiFireball;
import me.horse.core.module.modules.AntiObbyTrap;
import me.horse.core.module.modules.AntiObfuscate;
import me.horse.core.module.modules.AntiVoid;
import me.horse.core.module.modules.AutoClicker;
import me.horse.core.module.modules.AutoHeal;
import me.horse.core.module.modules.AutoTool;
import me.horse.core.module.modules.BedESP;
import me.horse.core.module.modules.BedNuker;
import me.horse.core.module.modules.BedTracker;
import me.horse.core.module.modules.Blink;
import me.horse.core.module.modules.Chams;
import me.horse.core.module.modules.ChestESP;
import me.horse.core.module.modules.ChestStealer;
import me.horse.core.module.modules.ESP;
import me.horse.core.module.modules.BridgeAssist;
import me.horse.core.module.modules.FastPlace;
import me.horse.core.module.modules.Fly;
import me.horse.core.module.modules.Fullbright;
import me.horse.core.module.modules.GhostHand;
import me.horse.core.module.modules.HUD;
import me.horse.core.module.modules.HitSelect;
import me.horse.core.module.modules.Indicators;
import me.horse.core.module.modules.InvManager;
import me.horse.core.module.modules.InvWalk;
import me.horse.core.module.modules.ItemESP;
import me.horse.core.module.modules.Jesus;
import me.horse.core.module.modules.KeepSprint;
import me.horse.core.module.modules.KillAura;
import me.horse.core.module.modules.LagRange;
import me.horse.core.module.modules.LightningTracker;
import me.horse.core.module.modules.LongJump;
import me.horse.core.module.modules.MCF;
import me.horse.core.module.modules.NameTags;
import me.horse.core.module.modules.NickHider;
import me.horse.core.module.modules.NoFall;
import me.horse.core.module.modules.NoHitDelay;
import me.horse.core.module.modules.NoHurtCam;
import me.horse.core.module.modules.NoJumpDelay;
import me.horse.core.module.modules.NoRotate;
import me.horse.core.module.modules.NoSlow;
import me.horse.core.module.modules.Reach;
import me.horse.core.module.modules.SafeWalk;
import me.horse.core.module.modules.Scaffold;
import me.horse.core.module.modules.Spammer;
import me.horse.core.module.modules.Speed;
import me.horse.core.module.modules.SpeedMine;
import me.horse.core.module.modules.Sprint;
import me.horse.core.module.modules.TargetHUD;
import me.horse.core.module.modules.TargetStrafe;
import me.horse.core.module.modules.Timer;
import me.horse.core.module.modules.Tracers;
import me.horse.core.module.modules.Trajectories;
import me.horse.core.module.modules.Velocity;
import me.horse.core.module.modules.ViewClip;
import me.horse.core.module.modules.WTap;
import me.horse.core.module.modules.Xray;
import me.horse.core.property.Property;
import me.horse.core.property.PropertyManager;

public class Core {
    public static String clientName;
    public static EventManager eventManager;
    public static RotationManager rotationManager;
    public static FloatManager floatManager;
    public static HurtTimeTracker hurtTimeTracker;
    public static BlinkManager blinkManager;
    public static LagManager lagManager;
    public static LagRangeManager lagRangeManager;
    public static PacketStateTracker packetStateTracker;
    public static FriendManager friendManager;
    public static EnemyManager enemyManager;
    public static PropertyManager propertyManager;
    public static ModuleManager moduleManager;

    public static void init() {
        if (eventManager != null) {
            return;
        }
        clientName = "&7[&aTree&7]&r ";
        eventManager = new EventManager();
        rotationManager = new RotationManager();
        floatManager = new FloatManager();
        hurtTimeTracker = new HurtTimeTracker();
        blinkManager = new BlinkManager();
        lagManager = new LagManager();
        lagRangeManager = new LagRangeManager();
        packetStateTracker = new PacketStateTracker();
        friendManager = new FriendManager();
        enemyManager = new EnemyManager();
        propertyManager = new PropertyManager();
        moduleManager = new ModuleManager();

        eventManager.register(rotationManager);
        eventManager.register(floatManager);
        eventManager.register(hurtTimeTracker);
        eventManager.register(blinkManager);
        eventManager.register(lagManager);
        eventManager.register(lagRangeManager);
        eventManager.register(packetStateTracker);
        eventManager.register(friendManager);
        eventManager.register(enemyManager);
        eventManager.register(propertyManager);

        Module[] modules = new Module[]{
            new AimAssist(), new AntiDebuff(), new AntiFireball(), new AntiObbyTrap(), new AntiObfuscate(),
            new AntiVoid(), new AutoClicker(), new AutoHeal(), new AutoTool(), new BedESP(),
            new BedNuker(), new BedTracker(), new Blink(), new Chams(), new ChestESP(),
            new ChestStealer(), new BridgeAssist(), new me.horse.core.module.modules.Clutch(), new ESP(), new FastPlace(), new Fly(),
            new Fullbright(), new GhostHand(), new HitSelect(), new HUD(), new Indicators(),
            new InvManager(), new InvWalk(), new ItemESP(), new Jesus(), new KeepSprint(),
            new KillAura(), new LagRange(), new LightningTracker(), new LongJump(), new MCF(),
            new NameTags(), new NickHider(), new NoFall(), new NoHitDelay(), new NoHurtCam(),
            new NoJumpDelay(), new NoRotate(), new NoSlow(), new Reach(), new SafeWalk(),
            new Scaffold(), new Spammer(), new Speed(), new SpeedMine(), new Sprint(),
            new TargetHUD(), new TargetStrafe(), new Timer(), new Tracers(), new Trajectories(),
            new Velocity(), new ViewClip(), new WTap(), new Xray()
        };

        for (Module module : modules) {
            moduleManager.modules.put(module.getClass(), module);
            ArrayList<Property<?>> moduleProperties = new ArrayList<>();
            for (Field field : module.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                try {
                    Object value = field.get(module);
                    if (value instanceof Property) {
                        Property<?> property = (Property<?>) value;
                        moduleProperties.add(property);
                        property.registerTo(module);
                        module.adopt((me.horse.setting.Setting<?>) property);
                    }
                } catch (IllegalAccessException ignored) {
                }
            }
            propertyManager.properties.put(module.getClass(), moduleProperties);
            eventManager.register(module);
        }

        friendManager.load();
        enemyManager.load();
    }
}
