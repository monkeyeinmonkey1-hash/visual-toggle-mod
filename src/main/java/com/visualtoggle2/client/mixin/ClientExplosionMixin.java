package com.visualtoggle2.client.mixin;

import com.visualtoggle2.client.VisualToggleMod;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.BlockParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.collection.Pool;
import net.minecraft.world.World;
import net.minecraft.world.explosion.ExplosionBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public abstract class ClientExplosionMixin {

    @Inject(method = "createExplosion", at = @At("TAIL"))
    private void addExtraCrystalExplosionParticles(
            Entity entity,
            DamageSource damageSource,
            ExplosionBehavior behavior,
            double x,
            double y,
            double z,
            float power,
            boolean createFire,
            World.ExplosionSourceType sourceType,
            ParticleEffect particle,
            ParticleEffect emitterParticle,
            Pool<BlockParticleEffect> affectedBlocks,
            RegistryEntry<SoundEvent> soundEvent,
            CallbackInfo ci
    ) {
        if (!VisualToggleMod.effectsActive) return;

        ClientWorld world = (ClientWorld) (Object) this;
        for (int i = 0; i < 24; i++) {
            double vx = (world.random.nextDouble() - 0.5) * 0.55;
            double vy = world.random.nextDouble() * 0.45 + 0.05;
            double vz = (world.random.nextDouble() - 0.5) * 0.55;
            world.addImportantParticleClient(ParticleTypes.POOF, x, y + 0.15, z, vx, vy, vz);
        }
        for (int i = 0; i < 8; i++) {
            double vx = (world.random.nextDouble() - 0.5) * 0.35;
            double vy = world.random.nextDouble() * 0.25 + 0.02;
            double vz = (world.random.nextDouble() - 0.5) * 0.35;
            world.addImportantParticleClient(ParticleTypes.EXPLOSION, x, y + 0.1, z, vx, vy, vz);
        }
        world.addImportantParticleClient(ParticleTypes.EXPLOSION_EMITTER, x, y + 0.1, z, 0.0, 0.0, 0.0);
    }
}
