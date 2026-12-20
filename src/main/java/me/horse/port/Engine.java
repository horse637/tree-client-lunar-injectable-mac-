package me.horse.port;

import me.horse.port.event.EventBus;
import me.horse.port.event.Listener;
import me.horse.port.logging.LogLevel;
import me.horse.port.logging.Logger;
import me.horse.port.setting.ModeSetting;
import me.horse.port.setting.SettingContainer;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import me.horse.port.game.entity.EntityTrackerService;
import me.horse.port.game.mineplex.MineplexGameTracker;
import me.horse.port.game.rewound.RewoundDisablerTracker;
import me.horse.port.game.rewound.RewoundGame;
import me.horse.port.game.rewound.RewoundGameTracker;
import me.horse.port.game.packet.InboundPacketQueue;
import me.horse.port.game.packet.OutboundPacketQueue;
import me.horse.port.game.player.ChatMessageSender;
import me.horse.port.game.player.ChatTextReplacer;
import me.horse.port.game.player.InventoryStateTracker;
import me.horse.port.game.player.LookTargetHandler;
import me.horse.port.game.player.SlotSpoofer;
import me.horse.port.game.render.FakeTabListManager;
import me.horse.port.game.render.PositionSnapper;
import me.horse.port.hypixel.HypixelGameTracker;
import me.horse.port.hypixel.HypixelPacketBalance;
import me.horse.port.hypixel.HypixelPlacementLimiter;
import me.horse.port.hypixel.TabListTracker;
import me.horse.port.module.util.CpsCounter;
import me.horse.port.property.KeybindManager;
import me.horse.port.property.ModuleManager;
import me.horse.port.util.anticheat.ServerTracker;
import me.horse.port.util.prediction.MotionPredictor;
import java.util.concurrent.atomic.AtomicBoolean;
import me.horse.port.game.mineplex.MineplexGame;
import me.horse.port.module.impl.combat.killaura.KillAuraModule;
import me.horse.port.server.ServerType;

public final class Engine implements Listener {
    public static String NAME = "Tree";
    public static String username;
    public static Engine INSTANCE;
    public static MotionPredictor movementPredictor;
    public static InventoryStateTracker inventoryStateTracker;
    public static LookTargetHandler lookTargetHandler;
    public static CpsCounter cpsCounter;
    public static HypixelPacketBalance packetBalance;
    public static HypixelGameTracker gameStateTracker;
    public static MineplexGameTracker mineplexGameTracker;
    public static RewoundGameTracker rewoundGameTracker;
    public static RewoundDisablerTracker rewoundDisablerTracker;
    public static OutboundPacketQueue outboundPacketQueue;
    public static InboundPacketQueue inboundPacketQueue;
    public static SlotSpoofer slotSpoofer;
    public static ChatMessageSender chatMessageSender;
    public static ChatTextReplacer chatTextReplacer;
    public static FakeTabListManager fakeTabListManager;
    public static PositionSnapper positionSnapper;
    public static EntityTrackerService entityTrackerService;
    public static HypixelPlacementLimiter placementLimiter;
    public static TabListTracker tabListTracker;
    public static me.horse.port.game.render.progress.ProgressBarRenderer progressBarRenderer;
    public static me.horse.port.game.render.FrozenPlayerRenderListener frozenPlayerRenderListener;
    public static me.horse.port.module.util.MouseClickHelper mouseClickHelper;
    public static me.horse.port.util.build.ValueHolder valueHolder;
    public static me.horse.port.util.latency.LatencyTracker latencyTracker;
    public static me.horse.port.util.placement.PlacementVerifier placementVerifier;
    public static byte serviceInitializationStage;
    public ModuleManager moduleManager;
    public me.horse.port.vfs.VirtualFileSystem fileSystem = me.horse.port.vfs.VirtualFileSystem.INSTANCE;
    public me.horse.port.property.TagManager tagManager = new me.horse.port.property.TagManager();
    public KeybindManager bindManager;
    public Object field28;

    public Engine() {
        INSTANCE = this;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        String sessionUsername = mc != null && mc.getSession() != null ? mc.getSession().getUsername() : null;
        username = (sessionUsername != null && !sessionUsername.isEmpty()) ? sessionUsername : "Offline";
        this.bindManager = new KeybindManager();
        initServices();
        this.field28 = new me.horse.port.property.GlobalPropertiesModule();
        this.moduleManager = new ModuleManager();
        ServerTracker.clientInstance = this;
        registerAllEventListeners();
    }

    public void registerAllEventListeners() {
        IdentityHashMap<Object, Boolean> visited = new IdentityHashMap<>();
        visitAndRegisterListener(this, visited);
        visitAndRegisterListener(this.moduleManager, visited);
        visitAndRegisterListener(this.bindManager, visited);
        visitAndRegisterListener(this.field28, visited);
        if (this.moduleManager != null) {
            visitAndRegisterListener(this.moduleManager.view, visited);
        }
        visitAndRegisterListener(movementPredictor, visited);
        visitAndRegisterListener(inventoryStateTracker, visited);
        visitAndRegisterListener(lookTargetHandler, visited);
        visitAndRegisterListener(cpsCounter, visited);
        visitAndRegisterListener(packetBalance, visited);
        visitAndRegisterListener(gameStateTracker, visited);
        visitAndRegisterListener(mineplexGameTracker, visited);
        visitAndRegisterListener(rewoundGameTracker, visited);
        visitAndRegisterListener(rewoundDisablerTracker, visited);
        visitAndRegisterListener(outboundPacketQueue, visited);
        visitAndRegisterListener(inboundPacketQueue, visited);
        visitAndRegisterListener(slotSpoofer, visited);
        visitAndRegisterListener(chatMessageSender, visited);
        visitAndRegisterListener(chatTextReplacer, visited);
        visitAndRegisterListener(fakeTabListManager, visited);
        visitAndRegisterListener(positionSnapper, visited);
        visitAndRegisterListener(entityTrackerService, visited);
        visitAndRegisterListener(placementLimiter, visited);
        visitAndRegisterListener(tabListTracker, visited);
        visitAndRegisterListener(progressBarRenderer, visited);
        visitAndRegisterListener(frozenPlayerRenderListener, visited);
        visitAndRegisterListener(mouseClickHelper, visited);
        visitAndRegisterListener(valueHolder, visited);
        visitAndRegisterListener(latencyTracker, visited);
        visitAndRegisterListener(placementVerifier, visited);
        visitAndRegisterListener(ServerTracker.INSTANCE, visited);
        if (ServerTracker.INSTANCE != null) {
            visitAndRegisterListener(ServerTracker.INSTANCE.field56, visited);
        }
        visitAndRegisterListener(me.horse.port.game.entity.tracker.ServerPositionTracker.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.rotation.handler.RotationHandler.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.rotation.handler.RenderRotationTracker.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.module.impl.player.inventory.quickbuy.QuickBuyListener.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.module.impl.combat.builder.BuilderPlacer.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.module.impl.combat.builder.feature.headhitter.HeadHitterFeature.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.module.impl.combat.builder.feature.beddefense.BedDefenseRecorder.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.module.impl.player.autorewound.feature.AutoGG.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.module.impl.player.autorewound.feature.AutoPlay.INSTANCE, visited);
        visitAndRegisterListener(me.horse.port.module.impl.player.autorewound.feature.PitFeature.INSTANCE, visited);
    }

    private static boolean isExcludedFromEventBus(Class<?> cls) {
        if (cls.isPrimitive() || cls.isEnum() || cls.isAnnotation() || cls.isHidden() || cls.isSynthetic()) {
            return true;
        }
        String name = cls.getName();
        if (name.contains("$$Lambda")) {
            return true;
        }
        if (cls == me.horse.port.module.impl.movement.scaffold.SafeWalkHelper.class) {
            return true;
        }
        return name.startsWith("me.horse.port.service.servertracker.")
                || name.startsWith("me.horse.port.event.");
    }

    private static void visitAndRegisterListener(Object node, IdentityHashMap<Object, Boolean> visited) {
        if (node == null || visited.put(node, Boolean.TRUE) != null) {
            return;
        }
        Class<?> cls = node.getClass();
        if (isExcludedFromEventBus(cls)) {
            return;
        }
        if (cls.isArray()) {
            if (!cls.getComponentType().isPrimitive()) {
                for (Object element : (Object[]) node) {
                    visitAndRegisterListener(element, visited);
                }
            }
            return;
        }
        if (node instanceof Collection<?> collection) {
            for (Object element : collection) {
                visitAndRegisterListener(element, visited);
            }
            return;
        }
        if (node instanceof Map<?, ?> map) {
            for (Object value : map.values()) {
                visitAndRegisterListener(value, visited);
            }
            return;
        }
        String className = cls.getName();
        if (!className.startsWith("me.horse.port.")) {
            return;
        }
        if (node instanceof Listener listener) {
            EventBus.unregister(listener);
            EventBus.register(listener);
        }
        if (node instanceof SettingContainer container) {
            var settings = container.getSettings();
            if (settings != null) {
                for (var setting : settings) {
                    visitAndRegisterListener(setting, visited);
                }
            }
        }
        if (node instanceof ModeSetting<?> modeSetting) {
            var options = modeSetting.getOptions();
            if (options != null) {
                for (var option : options) {
                    visitAndRegisterListener(option, visited);
                }
            }
        }
        for (Class<?> c = cls; c != null && c != Object.class && c.getName().startsWith("me.horse.port."); c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    visitAndRegisterListener(field.get(node), visited);
                } catch (RuntimeException | IllegalAccessException ignored) {
                }
            }
        }
    }

    public void shutdown() {
    }

    public static void initServices() {
        movementPredictor = new MotionPredictor();
        cpsCounter = new CpsCounter();
        packetBalance = new HypixelPacketBalance();
        var hypixelState = me.horse.port.hypixel.HypixelGame.UNKNOWN_GAME.stateFactory.create();
        gameStateTracker = new HypixelGameTracker(me.horse.port.server.ServerType.HYPIXEL, hypixelState);
        var mineplexState = MineplexGame.UNKNOWN_GAME.stateFactory.create();
        mineplexGameTracker = new MineplexGameTracker(ServerType.MINEPLEX, mineplexState);
        var rewoundState = RewoundGame.UNKNOWN_GAME.stateFactory.create();
        rewoundGameTracker = new RewoundGameTracker(ServerType.REWOUND, rewoundState);
        rewoundDisablerTracker = new RewoundDisablerTracker();
        serviceInitializationStage = (byte) 5;
        mouseClickHelper = new me.horse.port.module.util.MouseClickHelper(net.minecraft.client.Minecraft.getMinecraft());
        outboundPacketQueue = new OutboundPacketQueue();
        inboundPacketQueue = new InboundPacketQueue();
        slotSpoofer = new SlotSpoofer();
        lookTargetHandler = new LookTargetHandler();
        chatMessageSender = new ChatMessageSender();
        chatTextReplacer = new ChatTextReplacer();
        inventoryStateTracker = new InventoryStateTracker();
        fakeTabListManager = new FakeTabListManager();
        positionSnapper = new PositionSnapper();
        me.horse.port.game.entity.tracker.ServerPositionTracker.INSTANCE = new me.horse.port.game.entity.tracker.ServerPositionTracker();
        entityTrackerService = new EntityTrackerService(me.horse.port.game.entity.tracker.ServerPositionTracker.INSTANCE);
        valueHolder = new me.horse.port.util.build.ValueHolder();
        placementLimiter = new HypixelPlacementLimiter();
        tabListTracker = new TabListTracker();
        progressBarRenderer = new me.horse.port.game.render.progress.ProgressBarRenderer();
        frozenPlayerRenderListener = new me.horse.port.game.render.FrozenPlayerRenderListener();
        latencyTracker = new me.horse.port.util.latency.LatencyTracker();
        placementVerifier = new me.horse.port.util.placement.PlacementVerifier();
    }
}
