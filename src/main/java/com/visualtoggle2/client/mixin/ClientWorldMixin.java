package com.visualtoggle2.client.mixin;

import com.visualtoggle2.client.VisualToggleMod;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class ClientWorldMixin {

    @Inject(method = "getRainGradient", at = @At("RETURN"), cancellable = true)
    private void forceNoRain(float delta, CallbackInfoReturnable<Float> cir) {
        if (!VisualToggleMod.isVisualActive()) {
            cir.setReturnValue(0.0f);
        }
    }

    @Inject(method = "getThunderGradient", at = @At("RETURN"), cancellable = true)
    private void forceNoThunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (!VisualToggleMod.isVisualActive()) {
            cir.setReturnValue(0.0f);
        }
    }

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void forceNoon(CallbackInfoReturnable<Long> cir) {
        if (!VisualToggleMod.isVisualActive()) {
            cir.setReturnValue(VisualToggleMod.getForcedNoonTime());
        }
    }

    @Inject(method = "isRaining", at = @At("HEAD"), cancellable = true)
    private void forceNoWeatherState(CallbackInfoReturnable<Boolean> cir) {
        if (!VisualToggleMod.isVisualActive()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isThundering", at = @At("HEAD"), cancellable = true)
    private void forceNoThunderState(CallbackInfoReturnable<Boolean> cir) {
        if (!VisualToggleMod.isVisualActive()) {
            cir.setReturnValue(false);
        }
    }
}
