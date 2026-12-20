package me.horse.mixin;

import java.util.Map;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLivingBase.class)
public interface IAccessorEntityLivingBase {
    @Accessor("activePotionsMap")
    Map<Integer, PotionEffect> tree$getActivePotionsMap();

    @Accessor("sprintingSpeedBoostModifier")
    AttributeModifier tree$getSprintingSpeedBoostModifier();

    @Accessor("jumpTicks")
    int tree$getJumpTicks();

    @Accessor("jumpTicks")
    void tree$setJumpTicks(int jumpTicks);
}
