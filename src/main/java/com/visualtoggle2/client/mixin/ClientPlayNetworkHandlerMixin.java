package com.visualtoggle2.client.mixin;

import com.visualtoggle2.client.VisualToggleMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    @Inject(method = "onExplosion", at = @At("TAIL"))
    private void addCrystalLikeExplosionParticles(ExplosionS2CPacket packet, CallbackInfo ci) {
        if (!VisualToggleMod.effectsActive) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        Vec3d center = packet.center();
        for (int i = 0; i < 28; i++) {
            double vx = (client.world.random.nextDouble() - 0.5) * 0.75;
            double vy = client.world.random.nextDouble() * 0.55 + 0.05;
            double vz = (client.world.random.nextDouble() - 0.5) * 0.75;
            client.world.addImportantParticleClient(ParticleTypes.POOF, center.x, center.y + 0.1, center.z, vx, vy, vz);
        }
        client.world.addImportantParticleClient(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y + 0.1, center.z, 0.0, 0.0, 0.0);
    }
}
