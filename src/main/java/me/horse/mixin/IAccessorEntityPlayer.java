package me.horse.mixin;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityPlayer.class)
public interface IAccessorEntityPlayer {
    @Accessor("itemInUse")
    ItemStack tree$getItemInUse();

    @Accessor("itemInUse")
    void tree$setItemInUse(ItemStack stack);

    @Accessor("itemInUseCount")
    int tree$getItemInUseCount();

    @Accessor("itemInUseCount")
    void tree$setItemInUseCount(int count);
}
