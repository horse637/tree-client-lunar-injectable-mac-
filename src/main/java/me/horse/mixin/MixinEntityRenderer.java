package me.horse.mixin;

import me.horse.Tree;
import me.horse.hook.Hooks;
import me.horse.event.impl.ReachEvent;
import java.util.List;
import me.horse.core.Core;
import me.horse.core.data.Box;
import me.horse.core.event.events.PickEvent;
import me.horse.core.event.events.RaytraceEvent;
import me.horse.core.module.modules.AntiDebuff;
import me.horse.core.module.modules.GhostHand;
import me.horse.core.module.modules.KillAura;
import me.horse.core.module.modules.NoHurtCam;
import me.horse.core.module.modules.Scaffold;
import me.horse.core.module.modules.ViewClip;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {
    @Unique
    private Box<Integer> spoofedSlot = null;
    @Unique
    private Box<ItemStack> savedItemInUse = null;
    @Unique
    private Box<Integer> savedItemInUseCount = null;

    @Shadow
    private Minecraft mc;
    @Shadow
    private float thirdPersonDistance;

    @Inject(method = "updateCameraAndRender", at = @At("HEAD"))
    private void onPreUpdateCameraAndRender(float partialTicks, long nanoTime, CallbackInfo ci) {
        Hooks.frame();
        if (this.mc.thePlayer == null) {
            return;
        }
        Scaffold scaffold = (Scaffold) Core.moduleManager.modules.get(Scaffold.class);
        int slot;
        if (scaffold.isEnabled() && scaffold.itemSpoof.getValue() && (slot = scaffold.getSpoofSlot()) >= 0) {
            this.spoofedSlot = new Box<>(this.mc.thePlayer.inventory.currentItem);
            this.mc.thePlayer.inventory.currentItem = slot;
        }
        KillAura killAura = (KillAura) Core.moduleManager.modules.get(KillAura.class);
        if (killAura.isEnabled() && killAura.shouldFakeBlock()) {
            IAccessorEntityPlayer playerAccessor = (IAccessorEntityPlayer) this.mc.thePlayer;
            this.savedItemInUse = new Box<>(playerAccessor.tree$getItemInUse());
            playerAccessor.tree$setItemInUse(this.mc.thePlayer.inventory.getCurrentItem());
            this.savedItemInUseCount = new Box<>(playerAccessor.tree$getItemInUseCount());
            playerAccessor.tree$setItemInUseCount(69000);
        }
    }

    @Inject(
        method = "updateCameraAndRender",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiIngame;renderGameOverlay(F)V", shift = At.Shift.AFTER)
    )
    private void onRenderOverlay(float partialTicks, long nanoTime, CallbackInfo ci) {
        Hooks.overlay("EntityRenderer", partialTicks);
    }

    @Inject(method = "renderWorldPass", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V", args = "ldc=hand"))
    private void onRenderWorldLast(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
        Hooks.render3D(partialTicks);
    }

    @Inject(method = "updateCameraAndRender", at = @At("RETURN"))
    private void onPostUpdateCameraAndRender(float partialTicks, long nanoTime, CallbackInfo ci) {
        Hooks.frameEnd(partialTicks);
        if (this.spoofedSlot != null) {
            this.mc.thePlayer.inventory.currentItem = this.spoofedSlot.value;
            this.spoofedSlot = null;
        }
        if (this.savedItemInUse != null) {
            ((IAccessorEntityPlayer) this.mc.thePlayer).tree$setItemInUse(this.savedItemInUse.value);
            this.savedItemInUse = null;
        }
        if (this.savedItemInUseCount != null) {
            ((IAccessorEntityPlayer) this.mc.thePlayer).tree$setItemInUseCount(this.savedItemInUseCount.value);
            this.savedItemInUseCount = null;
        }
    }

    @Inject(method = "updateRenderer", at = @At("HEAD"))
    private void onPreUpdateRenderer(CallbackInfo ci) {
        Scaffold scaffold = (Scaffold) Core.moduleManager.modules.get(Scaffold.class);
        int slot;
        if (scaffold.isEnabled() && scaffold.itemSpoof.getValue() && (slot = scaffold.getSpoofSlot()) >= 0) {
            this.spoofedSlot = new Box<>(this.mc.thePlayer.inventory.currentItem);
            this.mc.thePlayer.inventory.currentItem = slot;
        }
    }

    @Inject(method = "updateRenderer", at = @At("RETURN"))
    private void onPostUpdateRenderer(CallbackInfo ci) {
        if (this.spoofedSlot != null) {
            this.mc.thePlayer.inventory.currentItem = this.spoofedSlot.value;
            this.spoofedSlot = null;
        }
    }

    @ModifyConstant(method = "hurtCameraEffect", constant = @Constant(floatValue = 14.0f, ordinal = 0))
    private float modifyHurtCameraIntensity(float intensity) {
        if (Core.moduleManager == null) {
            return intensity;
        }
        NoHurtCam noHurtCam = (NoHurtCam) Core.moduleManager.modules.get(NoHurtCam.class);
        if (noHurtCam.isEnabled()) {
            return intensity * (float) noHurtCam.multiplier.getValue() / 100.0f;
        }
        return intensity;
    }

    @ModifyConstant(method = "getMouseOver", constant = @Constant(doubleValue = 3.0, ordinal = 1))
    private double modifyPickRange(double range) {
        if (Core.eventManager != null) {
            PickEvent event = new PickEvent(range);
            Core.eventManager.call(event);
            return event.getRange();
        }
        return range;
    }

    @ModifyVariable(method = "getMouseOver", at = @At("STORE"), name = "d0")
    private double modifyRaytraceRange(double range) {
        if (Core.eventManager != null) {
            RaytraceEvent event = new RaytraceEvent(range);
            Core.eventManager.call(event);
            return event.getRange();
        }
        return range;
    }

    @Inject(
        method = "getMouseOver",
        at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0),
        locals = LocalCapture.CAPTURE_FAILSOFT
    )
    private void filterMouseOverEntities(
        float partialTicks,
        CallbackInfo ci,
        Entity renderViewEntity,
        double blockReach,
        double hitDistance,
        Vec3 eyePos,
        boolean extendedCheck,
        int unusedInt,
        Vec3 lookVec,
        Vec3 reachVec,
        Vec3 hitVec,
        float expandBorder,
        List<Entity> candidateEntities,
        double closestDistance,
        int entityIndex
    ) {
        if (Core.moduleManager == null) {
            return;
        }
        GhostHand ghostHand = (GhostHand) Core.moduleManager.modules.get(GhostHand.class);
        if (ghostHand.isEnabled()) {
            candidateEntities.removeIf(ghostHand::shouldSkipEntity);
        }
    }

    @Redirect(
        method = "orientCamera",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Vec3;distanceTo(Lnet/minecraft/util/Vec3;)D")
    )
    private double redirectCameraClipDistance(Vec3 from, Vec3 to) {
        if (Core.moduleManager == null) {
            return from.distanceTo(to);
        }
        ViewClip viewClip = (ViewClip) Core.moduleManager.modules.get(ViewClip.class);
        return viewClip.isEnabled() ? (double) this.thirdPersonDistance : from.distanceTo(to);
    }

    @Redirect(
        method = "setupFog",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getMaterial()Lnet/minecraft/block/material/Material;")
    )
    private Material redirectFogMaterial(Block block) {
        if (Core.moduleManager == null) {
            return block.getMaterial();
        }
        ViewClip viewClip = (ViewClip) Core.moduleManager.modules.get(ViewClip.class);
        return viewClip.isEnabled() ? Material.air : block.getMaterial();
    }

    @Redirect(
        method = "updateFogColor",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isPotionActive(Lnet/minecraft/potion/Potion;)Z")
    )
    private boolean redirectFogColorBlindness(EntityLivingBase entity, Potion potion) {
        if (potion == Potion.blindness && Core.moduleManager != null) {
            AntiDebuff antiDebuff = (AntiDebuff) Core.moduleManager.modules.get(AntiDebuff.class);
            if (antiDebuff.isEnabled() && antiDebuff.blindness.getValue()) {
                return false;
            }
        }
        return ((IAccessorEntityLivingBase) entity).tree$getActivePotionsMap().containsKey(potion.id);
    }

    @Redirect(
        method = "setupFog",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isPotionActive(Lnet/minecraft/potion/Potion;)Z")
    )
    private boolean redirectSetupFogBlindness(EntityLivingBase entity, Potion potion) {
        if (potion == Potion.blindness && Core.moduleManager != null) {
            AntiDebuff antiDebuff = (AntiDebuff) Core.moduleManager.modules.get(AntiDebuff.class);
            if (antiDebuff.isEnabled() && antiDebuff.blindness.getValue()) {
                return false;
            }
        }
        return ((IAccessorEntityLivingBase) entity).tree$getActivePotionsMap().containsKey(potion.id);
    }

    @Redirect(
        method = "setupCameraTransform",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isPotionActive(Lnet/minecraft/potion/Potion;)Z")
    )
    private boolean redirectCameraTransformNausea(EntityPlayerSP player, Potion potion) {
        if (potion == Potion.confusion && Core.moduleManager != null) {
            AntiDebuff antiDebuff = (AntiDebuff) Core.moduleManager.modules.get(AntiDebuff.class);
            if (antiDebuff.isEnabled() && antiDebuff.nausea.getValue()) {
                return false;
            }
        }
        return ((IAccessorEntityLivingBase) player).tree$getActivePotionsMap().containsKey(potion.id);
    }

    @Unique
    private ReachEvent tree$reach;

    @Inject(method = "getMouseOver", at = @At("HEAD"))
    private void tree$pick(float partialTicks, CallbackInfo ci) {
        tree$reach = Tree.get().getEventBus().post(new ReachEvent());
    }

    @Redirect(method = "getMouseOver", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getCollisionBorderSize()F"))
    private float tree$border(Entity entity) {
        return entity.getCollisionBorderSize() + (tree$reach != null ? (float) tree$reach.expand : 0);
    }
}
