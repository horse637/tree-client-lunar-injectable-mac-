package me.horse.mixin;

import me.horse.Tree;
import me.horse.core.Core;
import me.horse.hook.Hooks;
import me.horse.core.event.events.HitBlockEvent;
import me.horse.core.event.events.KeyEvent;
import me.horse.core.event.events.LeftClickMouseEvent;
import me.horse.core.event.events.LoadWorldEvent;
import me.horse.core.event.events.PostTickEvent;
import me.horse.core.event.events.ResizeEvent;
import me.horse.core.event.events.RightClickMouseEvent;
import me.horse.core.event.events.SwapItemEvent;
import me.horse.core.event.events.TickEvent;
import me.horse.core.module.modules.NoHitDelay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.InventoryPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
    @Shadow
    private int leftClickCounter;
    @Shadow
    public PlayerControllerMP playerController;
    @Shadow
    public WorldClient theWorld;
    @Shadow
    public EntityPlayerSP thePlayer;
    @Shadow
    public GuiScreen currentScreen;

    @Inject(method = "startGame", at = @At("RETURN"))
    private void onPostStartGame(CallbackInfo ci) {
        Tree.start();
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void onPreTick(CallbackInfo ci) {
        Hooks.tick();
        if (this.theWorld != null && this.thePlayer != null && Core.eventManager != null) {
            Core.eventManager.call(new TickEvent());
        }
    }

    @Inject(method = "runTick", at = @At("RETURN"))
    private void onPostTick(CallbackInfo ci) {
        Hooks.endTick();
        if (this.theWorld != null && this.thePlayer != null && Core.eventManager != null) {
            Core.eventManager.call(new PostTickEvent());
        }
    }

    @Inject(method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void onLoadWorld(WorldClient worldClientIn, String loadingMessage, CallbackInfo ci) {
        if (worldClientIn != null) {
            Hooks.worldLoad();
        }
        if (Core.eventManager != null) {
            Core.eventManager.call(new LoadWorldEvent());
        }
    }

    @Inject(method = "updateFramebufferSize", at = @At("RETURN"))
    private void onResizeFramebuffer(CallbackInfo ci) {
        if (Core.eventManager != null) {
            Core.eventManager.call(new ResizeEvent());
        }
    }

    @Inject(method = "clickMouse", at = @At("HEAD"), cancellable = true)
    private void onClickMouse(CallbackInfo ci) {
        if (Core.moduleManager != null && Core.moduleManager.modules.get(NoHitDelay.class).isEnabled()) {
            this.leftClickCounter = 0;
        }
        if (Core.eventManager != null) {
            LeftClickMouseEvent event = new LeftClickMouseEvent();
            Core.eventManager.call(event);
            if (event.isCancelled()) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "rightClickMouse", at = @At("HEAD"), cancellable = true)
    private void onRightClickMouse(CallbackInfo ci) {
        if (Core.eventManager != null) {
            RightClickMouseEvent event = new RightClickMouseEvent();
            Core.eventManager.call(event);
            if (event.isCancelled()) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "sendClickBlockToController", at = @At("HEAD"), cancellable = true)
    private void onSendClickBlockToController(CallbackInfo ci) {
        if (Core.eventManager != null) {
            HitBlockEvent event = new HitBlockEvent();
            Core.eventManager.call(event);
            if (event.isCancelled()) {
                ci.cancel();
                this.playerController.resetBlockRemoving();
            }
        }
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;dispatchKeypresses()V"))
    private void onDispatchKeypresses(CallbackInfo ci) {
        Hooks.key();
    }

    @Redirect(
        method = "runTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/settings/KeyBinding;setKeyBindState(IZ)V")
    )
    private void redirectSetKeyBindState(int keyCode, boolean pressed) {
        KeyBinding.setKeyBindState(keyCode, pressed);
        if (pressed && this.currentScreen == null && Core.eventManager != null) {
            Core.eventManager.call(new KeyEvent(keyCode));
        }
    }

    @Redirect(
        method = "runTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;changeCurrentItem(I)V")
    )
    private void redirectChangeCurrentItem(InventoryPlayer inventory, int direction) {
        if (Core.eventManager != null) {
            SwapItemEvent event = new SwapItemEvent(-1, direction);
            Core.eventManager.call(event);
            if (!event.isCancelled()) {
                inventory.changeCurrentItem(direction);
            }
        }
    }
}
