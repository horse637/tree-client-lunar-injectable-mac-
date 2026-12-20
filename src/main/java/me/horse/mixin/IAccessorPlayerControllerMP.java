package me.horse.mixin;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.util.BlockPos;

@Mixin(PlayerControllerMP.class)
public interface IAccessorPlayerControllerMP {
    @Accessor("curBlockDamageMP")
    float tree$getCurBlockDamageMP();

    @Accessor("curBlockDamageMP")
    void tree$setCurBlockDamageMP(float damage);

    @Accessor("blockHitDelay")
    int tree$getBlockHitDelay();

    @Accessor("blockHitDelay")
    void tree$setBlockHitDelay(int delay);

    @Accessor("isHittingBlock")
    boolean tree$getIsHittingBlock();

    @Accessor("currentPlayerItem")
    int tree$getCurrentPlayerItem();

    @Accessor("currentPlayerItem")
    void tree$setCurrentPlayerItem(int slot);

    @Invoker("syncCurrentPlayItem")
    void tree$callSyncCurrentPlayItem();

    @Accessor("currentBlock")
    BlockPos tree$getCurrentBlock();
}
