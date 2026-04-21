package com.visualtoggle2.client.mixin;

import com.visualtoggle2.client.VisualToggleMod;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public abstract class ClientWorldBrightnessMixin {

    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private void forceFullbright(Direction direction, boolean shaded, CallbackInfoReturnable<Float> cir) {
        if (VisualToggleMod.isGammaActive()) {
            cir.setReturnValue(1.0f);
        }
    }
}
