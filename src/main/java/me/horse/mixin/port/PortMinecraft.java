package me.horse.mixin.port;

import net.minecraft.world.WorldSettings;
import me.horse.port.mc.NetHandlerPatch;
import me.horse.port.event.EventBus;
import me.horse.port.event.GameLoopEvent;
import me.horse.port.event.GuiClosedEvent;
import me.horse.port.event.GuiOpenedEvent;
import me.horse.port.mc.PlayerPatch;
import me.horse.port.mc.TickPatch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, priority = 1010)
public abstract class PortMinecraft {
    @Unique
    private Minecraft tree$self() {
        return (Minecraft) (Object) this;
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void tree$tickHead(CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.head(tree$self());
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiIngame;updateTick()V", shift = At.Shift.AFTER))
    private void tree$hudTick(CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.hudTick();
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;getMouseOver(F)V", ordinal = 0))
    private void tree$services(CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.afterHudSection();
    }

    @Inject(method = "runTick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;currentScreen:Lnet/minecraft/client/gui/GuiScreen;", opcode = 180, ordinal = 0))
    private void tree$screenState(CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.screenState(tree$self());
    }

    @Redirect(method = "runTick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;leftClickCounter:I", opcode = 181, ordinal = 0))
    private void tree$screenClickDelay(Minecraft mc, int value) {
        if (value == 10000 && PlayerPatch.on() && !TickPatch.suppressLeftClick()) return;
        mc.leftClickCounter = value;
    }

    @Redirect(method = "runTick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/GuiScreen;allowUserInput:Z", opcode = 180, ordinal = 0))
    private boolean tree$allowInput(GuiScreen screen) {
        if (!PlayerPatch.on()) return screen.allowUserInput;
        return TickPatch.userInput(tree$self()).inputRequested;
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isUsingItem()Z", ordinal = 0))
    private void tree$input(CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.input(tree$self());
    }

    @Redirect(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;clickMouse()V"))
    private void tree$clickMouse(Minecraft mc) {
        if (!TickPatch.handled) mc.clickMouse();
    }

    @Redirect(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;rightClickMouse()V"))
    private void tree$rightClickMouse(Minecraft mc) {
        if (!TickPatch.handled) mc.rightClickMouse();
    }

    @Redirect(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;middleClickMouse()V"))
    private void tree$middleClickMouse(Minecraft mc) {
        if (!TickPatch.handled) mc.middleClickMouse();
    }

    @Redirect(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;sendClickBlockToController(Z)V"))
    private void tree$clickBlock(Minecraft mc, boolean leftClick) {
        if (!TickPatch.handled) mc.sendClickBlockToController(leftClick);
    }

    @Redirect(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;onStoppedUsingItem(Lnet/minecraft/entity/player/EntityPlayer;)V"))
    private void tree$stopUsing(PlayerControllerMP controller, EntityPlayer player) {
        if (!TickPatch.handled) controller.onStoppedUsingItem(player);
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;updateRenderer()V"))
    private void tree$postInput(CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.postInput();
    }

    @Inject(method = "runTick", at = @At("RETURN"))
    private void tree$tickEnd(CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.end(tree$self());
        TickPatch.handled = false;
    }

    @Inject(method = "runGameLoop", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Timer;updateTimer()V", shift = At.Shift.AFTER))
    private void tree$loopPre(CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new GameLoopEvent(true));
    }

    @Inject(method = "runGameLoop", at = @At(value = "INVOKE", target = "Ljava/lang/System;nanoTime()J", ordinal = 1))
    private void tree$loopPost(CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new GameLoopEvent(false));
    }

    @Inject(method = "displayGuiScreen", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;currentScreen:Lnet/minecraft/client/gui/GuiScreen;", opcode = 181))
    private void tree$guiClosed(GuiScreen screen, CallbackInfo ci) {
        if (PlayerPatch.on()) EventBus.post(new GuiClosedEvent(tree$self().currentScreen));
    }

    @Inject(method = "displayGuiScreen", at = @At("RETURN"))
    private void tree$guiOpened(GuiScreen screen, CallbackInfo ci) {
        if (!PlayerPatch.on()) return;
        Minecraft mc = tree$self();
        EventBus.post(new GuiOpenedEvent(mc.currentScreen));
        if (mc.currentScreen == null) TickPatch.resetInventory();
    }

    @Inject(method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void tree$loadWorld(WorldClient world, String message, CallbackInfo ci) {
        if (PlayerPatch.on() && world != null && tree$self().thePlayer == null) TickPatch.worldReset();
    }

    @Inject(method = "setDimensionAndSpawnPlayer", at = @At("HEAD"))
    private void tree$dimension(int dimension, CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.worldReset();
    }

    @Inject(method = "runTick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/settings/GameSettings;keyBindsHotbar:[Lnet/minecraft/client/settings/KeyBinding;", opcode = 180, ordinal = 0))
    private void tree$holdKeys(CallbackInfo ci) {
        if (PlayerPatch.on()) TickPatch.holdKeys(tree$self());
    }

    @Inject(method = "launchIntegratedServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;)V", ordinal = 0, shift = At.Shift.AFTER))
    private void tree$singleplayer(String folder, String name, WorldSettings settings, CallbackInfo ci) {
        if (PlayerPatch.on()) NetHandlerPatch.local();
    }
}
