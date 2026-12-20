package me.horse.mixin;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.util.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PlayerControllerMP.class)
public interface AccessorPlayerController {
    @Accessor
    float getCurBlockDamageMP();

    @Accessor
    void setCurBlockDamageMP(float value);

    @Accessor
    int getBlockHitDelay();

    @Accessor
    void setBlockHitDelay(int value);

    @Accessor
    boolean getIsHittingBlock();

    @Accessor
    BlockPos getCurrentBlock();

    @Invoker
    void callSyncCurrentPlayItem();
}
