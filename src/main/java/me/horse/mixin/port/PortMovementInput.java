package me.horse.mixin.port;

import me.horse.port.mc.PlayerPatch;
import net.minecraft.util.MovementInputFromOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MovementInputFromOptions.class, priority = 1010)
public abstract class PortMovementInput {
    @Inject(method = "updatePlayerMoveState", at = @At("RETURN"))
    private void tree$input(CallbackInfo ci) {
        if (PlayerPatch.on()) PlayerPatch.movementInput((MovementInputFromOptions) (Object) this);
    }
}
