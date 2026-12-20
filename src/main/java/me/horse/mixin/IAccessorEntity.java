package me.horse.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface IAccessorEntity {
    @Accessor("isInWeb")
    boolean tree$getIsInWeb();

    @Invoker("getVectorForRotation")
    Vec3 tree$callGetVectorForRotation(float pitch, float yaw);
}
