package com.visualtoggle2.client.mixin;

import com.visualtoggle2.client.VisualToggleMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "squeek.appleskin.client.HUDOverlayHandler", remap = false)
public abstract class AppleSkinHudOverlayMixin {

    @Inject(method = "onPreRenderFood", at = @At("HEAD"), cancellable = true, remap = false)
    private void cancelPreRenderFood(CallbackInfo ci) {
        if (VisualToggleMod.effectsActive) {
            ci.cancel();
        }
    }

    @Inject(method = "onRenderFood", at = @At("HEAD"), cancellable = true, remap = false)
    private void cancelRenderFood(CallbackInfo ci) {
        if (VisualToggleMod.effectsActive) {
            ci.cancel();
        }
    }

    @Inject(method = "onRenderHealth", at = @At("HEAD"), cancellable = true, remap = false)
    private void cancelRenderHealth(CallbackInfo ci) {
        if (VisualToggleMod.effectsActive) {
            ci.cancel();
        }
    }
}
