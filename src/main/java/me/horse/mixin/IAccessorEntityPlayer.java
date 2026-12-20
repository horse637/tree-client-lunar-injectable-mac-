package me.horse.mixin;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityPlayer.class)
public interface IAccessorEntityPlayer {
    @Accessor
    ItemStack getItemInUse();

    @Accessor
    void setItemInUse(ItemStack stack);

    @Accessor
    int getItemInUseCount();

    @Accessor
    void setItemInUseCount(int count);
}
