package com.supercheat.mixin.client;

import com.supercheat.module.impl.SpeedModule;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs after vanilla has computed movement input for the tick, letting {@link SpeedModule}
 * override the player's forward movement during its sabotage bursts.
 */
@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {

    @Inject(method = "tick(ZF)V", at = @At("TAIL"))
    private void supercheat$tick(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        SpeedModule.applyInputOverride((KeyboardInput) (Object) this);
    }
}
