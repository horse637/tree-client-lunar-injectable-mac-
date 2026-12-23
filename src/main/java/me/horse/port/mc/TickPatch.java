package me.horse.port.mc;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.settings.GameSettings;
import me.horse.port.module.impl.combat.displacement.DisplacementModule;
import java.util.Map;
import java.util.LinkedHashMap;
import me.horse.port.Engine;
import me.horse.port.event.CancellableInputActionStageEvent;
import me.horse.port.event.EventBus;
import me.horse.port.event.HudTickStageEvent;
import me.horse.port.event.IngameActionEvent;
import me.horse.port.event.InputActionStageEvent;
import me.horse.port.event.InventoryInputResetEvent;
import me.horse.port.event.PostInputEvent;
import me.horse.port.event.PreClientTickEvent;
import me.horse.port.event.UserInputVerificationEvent;
import me.horse.port.game.player.InventoryStateTracker;
import me.horse.port.module.impl.combat.killaura.KillAuraModule;
import me.horse.port.module.impl.player.BlockSwapModule;
import me.horse.port.module.impl.player.fastuse.feature.AutomationFeature;
import me.horse.port.module.impl.player.fastuse.feature.BlockBreakingFeature;
import me.horse.port.module.util.MouseClick;
import me.horse.port.module.util.MouseClickHelper;
import me.horse.port.rotation.handler.RenderRotationTracker;
import me.horse.port.rotation.handler.RotationHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;

// the engine's runTick pieces; the vanilla click calls are skipped while handled is set
public final class TickPatch {
    private TickPatch() {}

    public static boolean handled;
    private static boolean preScreenOpen;
    private static boolean postInputDone;
    private static UserInputVerificationEvent userInput;

    public static void head(Minecraft mc) {
        handled = false;
        postInputDone = false;
        userInput = null;
        Mc.setTimerSpeed(mc.timer, 1.0F);
        RenderRotationTracker.INSTANCE.disabled = false;
        RotationHandler.beginTick();
        EventBus.post(new PreClientTickEvent());
    }

    public static void hudTick() {
        EventBus.post(new HudTickStageEvent());
        if (Engine.inventoryStateTracker != null) {
            Engine.inventoryStateTracker.field21 = Engine.inventoryStateTracker.open;
        }
    }

    public static void afterHudSection() {
        if (Engine.chatMessageSender != null) Engine.chatMessageSender.update();
    }

    // after textures tick, before screens
    public static void screenState(Minecraft mc) {
        preScreenOpen = Engine.inventoryStateTracker != null && Engine.inventoryStateTracker.open;
        if (Engine.inventoryStateTracker != null) {
            boolean open = Engine.inventoryStateTracker.open;
            InventoryStateTracker.inServerInventory = open;
            InventoryStateTracker.inServerGui = mc.currentScreen instanceof InventoryEffectRenderer ? open : mc.currentScreen instanceof GuiContainer;
        }
    }

    public static boolean suppressLeftClick() {
        KillAuraModule ka = KillAuraModule.INSTANCE;
        return ka == null || !ka.isEnabled() || !ka.canAttack(false);
    }

    public static UserInputVerificationEvent userInput(Minecraft mc) {
        if (userInput == null) {
            userInput = EventBus.post(new UserInputVerificationEvent(mc.currentScreen == null || mc.currentScreen.allowUserInput));
        }
        return userInput;
    }

    private static boolean serverInventoryOpen(Minecraft mc) {
        UserInputVerificationEvent ui = userInput(mc);
        return ui.serverInventoryOpen != null ? ui.serverInventoryOpen
                : preScreenOpen || (Engine.inventoryStateTracker != null && Engine.inventoryStateTracker.open);
    }

    private static final Map<KeyBinding, Integer> heldKeys = new LinkedHashMap<>();
    private static boolean keysChecked;

    // while the server thinks an inventory is open, hotbar and gui key presses wait in the queue
    public static void holdKeys(Minecraft mc) {
        if (keysChecked) return;
        keysChecked = true;
        GameSettings gs = mc.gameSettings;
        if (serverInventoryOpen(mc)) for (KeyBinding key : gs.keyBindsHotbar) hold(key);
        boolean noGui = Engine.inventoryStateTracker != null && Engine.inventoryStateTracker.open
                || mc.currentScreen != null && !mc.currentScreen.allowUserInput;
        if (noGui) {
            hold(gs.keyBindInventory);
            hold(gs.keyBindDrop);
            hold(gs.keyBindChat);
            hold(gs.keyBindCommand);
        }
    }

    private static void hold(KeyBinding key) {
        if (key.pressTime > 0) heldKeys.put(key, key.pressTime);
        key.pressTime = 0;
    }

    private static void releaseKeys() {
        keysChecked = false;
        heldKeys.forEach((key, presses) -> key.pressTime += presses);
        heldKeys.clear();
    }

    public static void end(Minecraft mc) {
        postInput();
        releaseKeys();
        DisplacementModule displacement = DisplacementModule.INSTANCE;
        if (displacement != null && displacement.isEnabled() && --displacement.holdTicks <= 0) displacement.releaseRotations();
    }

    // runs where vanilla starts its click handling
    public static void input(Minecraft mc) {
        if (handled || mc.thePlayer == null) return;
        handled = true;
        releaseKeys();
        UserInputVerificationEvent ui = userInput(mc);
        if (!serverInventoryOpen(mc)) {
            if (BlockBreakingFeature.INSTANCE != null && BlockBreakingFeature.INSTANCE.isActive()) BlockBreakingFeature.INSTANCE.resetHitDelay();
            if (BlockSwapModule.INSTANCE != null && BlockSwapModule.INSTANCE.isEnabled()) BlockSwapModule.INSTANCE.onTick();
            if (AutomationFeature.INSTANCE != null && AutomationFeature.INSTANCE.isActive()) AutomationFeature.INSTANCE.onTick();
            clicks(mc, ui);
        }

        EventBus.post(new InventoryInputResetEvent());
        if (Engine.inventoryStateTracker != null && Engine.inventoryStateTracker.suppressedKeys != null) {
            Engine.inventoryStateTracker.suppressedKeys.clear();
        }
        postInput();
    }

    public static void postInput() {
        if (postInputDone) return;
        postInputDone = true;
        EventBus.post(new PostInputEvent());
    }

    private static void clicks(Minecraft mc, UserInputVerificationEvent ui) {
        IngameActionEvent ingame = new IngameActionEvent(true);
        EventBus.post(ingame);
        EventBus.post(new InputActionStageEvent());
        RotationHandler.reset();
        EventBus.post(new CancellableInputActionStageEvent());

        MouseClickHelper helper = Engine.mouseClickHelper;
        if (helper != null) {
            if (ingame.suppressActions) {
                if (mc.thePlayer.isUsingItem()) mc.playerController.onStoppedUsingItem(mc.thePlayer);
                for (MouseClick click : helper.buttons.values()) {
                    click.clicks = null;
                    click.down = Boolean.FALSE;
                    click.holdTicks = 0;
                    if (click.key != null) {
                        click.key.pressTime = 0;
                        click.key.pressed = false;
                    }
                }
                MinecraftPatch.sendClickBlockToControllerAt(mc, false, null);
            } else {
                if (mc.thePlayer.isUsingItem()) {
                    if (!helper.right.isClicked(false)) mc.playerController.onStoppedUsingItem(mc.thePlayer);
                    while (helper.left.isPressed(true)) ;
                    while (helper.right.isPressed(true)) ;
                    while (helper.middle.isPressed(true)) ;
                } else {
                    MinecraftPatch.processMouseClickHelper(mc, helper, ingame.actionStage, true);
                }
                if (helper.right.isClicked(false) && mc.rightClickDelayTimer == 0 && !mc.thePlayer.isUsingItem()) {
                    MinecraftPatch.rightClickMouse(mc, ingame.actionStage);
                }
                if (ingame.actionStage) {
                    boolean allow = (mc.currentScreen == null || ui.inputHandled)
                            && helper.left.isClicked(false)
                            && mc.tree$cameraOverride == null
                            && (mc.inGameHasFocus || ui.inputHandled);
                    MinecraftPatch.sendClickBlockToControllerAt(mc, allow, null);
                }
            }
            for (MouseClick click : helper.buttons.values()) click.endTick();
        } else if (!ingame.suppressActions) {
            if (mc.thePlayer.isUsingItem()) {
                if (!mc.gameSettings.keyBindUseItem.isKeyDown()) mc.playerController.onStoppedUsingItem(mc.thePlayer);
                while (mc.gameSettings.keyBindAttack.isPressed()) ;
                while (mc.gameSettings.keyBindUseItem.isPressed()) ;
                while (mc.gameSettings.keyBindPickBlock.isPressed()) ;
            } else {
                while (mc.gameSettings.keyBindAttack.isPressed()) MinecraftPatch.clickMouse(mc, ingame.actionStage);
                while (mc.gameSettings.keyBindUseItem.isPressed()) MinecraftPatch.rightClickMouse(mc, ingame.actionStage);
                while (mc.gameSettings.keyBindPickBlock.isPressed()) MinecraftPatch.middleClickMouse(mc);
            }
            if (mc.gameSettings.keyBindUseItem.isKeyDown() && mc.rightClickDelayTimer == 0 && !mc.thePlayer.isUsingItem()) {
                MinecraftPatch.rightClickMouse(mc, ingame.actionStage);
            }
            if (ingame.actionStage) {
                boolean allow = (mc.currentScreen == null || ui.inputHandled)
                        && mc.gameSettings.keyBindAttack.isKeyDown()
                        && mc.tree$cameraOverride == null
                        && (mc.inGameHasFocus || ui.inputHandled);
                MinecraftPatch.sendClickBlockToControllerAt(mc, allow, null);
            }
        }
    }

    public static void worldReset() {
        EventBus.post(new me.horse.port.event.WorldResetEvent());
        resetInventory();
    }

    public static void resetInventory() {
        InventoryStateTracker.inServerGui = false;
        InventoryStateTracker.inServerInventory = false;
        if (Engine.inventoryStateTracker != null) {
            Engine.inventoryStateTracker.open = false;
            Engine.inventoryStateTracker.suppressedKeys.clear();
        }
        InventoryStateTracker.updateKeys();
    }

    public static void resetClicks() {
        MouseClickHelper h = Engine.mouseClickHelper;
        for (MouseClick c : new MouseClick[] {h.left, h.right, h.middle, h.field4ClickOverride}) {
            if (c == null) continue;
            c.clicks = null;
            c.down = Boolean.FALSE;
            c.holdTicks = 0;
            if (c.key != null) c.key.unpressKey();
        }
    }
}
