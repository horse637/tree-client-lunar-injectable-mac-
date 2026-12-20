package me.horse.mixin;

import net.minecraft.network.play.client.C03PacketPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(C03PacketPlayer.class)
public interface IAccessorC03PacketPlayer {
    @Accessor("onGround")
    void tree$setOnGround(boolean onGround);
}
