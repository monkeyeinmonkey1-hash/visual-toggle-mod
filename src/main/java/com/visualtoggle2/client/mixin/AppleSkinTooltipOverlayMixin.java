package com.visualtoggle2.client.mixin;

import com.visualtoggle2.client.VisualToggleMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "squeek.appleskin.client.TooltipOverlayHandler", remap = false)
public abstract class AppleSkinTooltipOverlayMixin {

    @Inject(method = "onItemTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private void cancelItemTooltip(CallbackInfo ci) {
        if (VisualToggleMod.effectsActive) {
            ci.cancel();
        }
    }

    @Inject(method = "onRenderTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private void cancelRenderTooltip(CallbackInfo ci) {
        if (VisualToggleMod.effectsActive) {
            ci.cancel();
        }
    }
}
