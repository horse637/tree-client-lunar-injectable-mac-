package me.horse.mixin.port;

import me.horse.port.event.BlockPlacedEvent;
import me.horse.port.event.EventBus;
import me.horse.port.mc.PlayerPatch;
import me.horse.port.util.anticheat.ServerTracker;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemBlock.class, priority = 1010)
public abstract class PortItemBlock {
    @Inject(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"))
    private void tree$placed(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float x, float y, float z, CallbackInfoReturnable<Boolean> cir) {
        // the integrated server runs this too
        if (!PlayerPatch.on() || !world.isRemote) return;
        Block block = ((ItemBlock) (Object) this).block;
        if (ServerTracker.INSTANCE != null) ServerTracker.INSTANCE.recordPlacement(player, pos, side, block, x, y, z);
        EventBus.post(new BlockPlacedEvent(pos, block, side));
    }
}
