package com.visualtoggle2.client.mixin;

import com.visualtoggle2.client.VisualToggleMod;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {

    @Inject(method = "getBrightness(Lnet/minecraft/world/dimension/DimensionType;I)F", at = @At("RETURN"), cancellable = true)
    private static void forceFullbrightDimension(DimensionType type, int lightLevel, CallbackInfoReturnable<Float> cir) {
        if (VisualToggleMod.isGammaActive()) {
            cir.setReturnValue(1.0f);
        }
    }

    @Inject(method = "getBrightness(FI)F", at = @At("RETURN"), cancellable = true)
    private static void forceFullbrightAmbient(float ambientDarkness, int lightLevel, CallbackInfoReturnable<Float> cir) {
        if (VisualToggleMod.isGammaActive()) {
            cir.setReturnValue(1.0f);
        }
    }
}
