package me.horse.mixin;

import me.horse.core.Core;
import me.horse.core.module.modules.NickHider;
import me.horse.core.module.modules.Scaffold;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import me.horse.hook.Hooks;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiIngame.class)
public abstract class MixinGuiIngame {
    @Inject(method = "renderGameOverlay", at = @At("RETURN"))
    private void onRenderGameOverlay(float partialTicks, CallbackInfo ci) {
        Hooks.overlay("GuiIngame", partialTicks);
    }

    @Redirect(
        method = "updateTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;getCurrentItem()Lnet/minecraft/item/ItemStack;")
    )
    private ItemStack redirectHighlightedCurrentItem(InventoryPlayer inventory) {
        Scaffold scaffold = (Scaffold) Core.moduleManager.modules.get(Scaffold.class);
        int slot;
        if (scaffold.isEnabled() && scaffold.autoSwapSpoofItem.getValue() && (slot = scaffold.getSpoofSlot()) >= 0) {
            return inventory.getStackInSlot(slot);
        }
        return inventory.getCurrentItem();
    }

    @Redirect(method = "renderExpBar", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;experience:F"))
    private float redirectExperienceProgress(EntityPlayerSP player) {
        return hideLevel() ? 0.0f : player.experience;
    }

    @Redirect(method = "renderExpBar", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;experienceLevel:I"))
    private int redirectExperienceLevel(EntityPlayerSP player) {
        return hideLevel() ? 0 : player.experienceLevel;
    }

    private static boolean hideLevel() {
        if (Core.moduleManager == null) return false;
        NickHider nickHider = (NickHider) Core.moduleManager.modules.get(NickHider.class);
        return nickHider.isEnabled() && nickHider.level.getValue();
    }
}
