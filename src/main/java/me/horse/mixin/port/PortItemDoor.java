package me.horse.mixin.port;

import me.horse.port.event.BlockPlacedEvent;
import me.horse.port.event.EventBus;
import me.horse.port.mc.PlayerPatch;
import net.minecraft.block.Block;
import net.minecraft.item.ItemDoor;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemDoor.class, priority = 1010)
public abstract class PortItemDoor {
    @Inject(method = "placeDoor", at = @At("RETURN"))
    private static void tree$placed(World world, BlockPos pos, EnumFacing facing, Block door, CallbackInfo ci) {
        if (PlayerPatch.on() && world.isRemote) EventBus.post(new BlockPlacedEvent(pos, door, EnumFacing.DOWN));
    }
}
