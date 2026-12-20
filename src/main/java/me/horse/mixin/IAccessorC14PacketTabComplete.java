package me.horse.mixin;

import net.minecraft.network.play.client.C14PacketTabComplete;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(C14PacketTabComplete.class)
public interface IAccessorC14PacketTabComplete {
    @Accessor("message")
    void tree$setMessage(String message);
}
