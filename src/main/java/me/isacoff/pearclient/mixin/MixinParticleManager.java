package me.isacoff.pearclient.mixin;

import me.isacoff.pearclient.features.modules.render.NoRender;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class MixinParticleManager {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void onAddParticle(ParticleEffect parameters, double x, double y, double z, double velocityX,
            double velocityY, double velocityZ, CallbackInfoReturnable<Particle> info) {
        if (NoRender.INSTANCE != null && NoRender.INSTANCE.isEnabled()) {
            if (NoRender.INSTANCE.explosions.getValue() && (parameters.getType() == ParticleTypes.EXPLOSION
                    || parameters.getType() == ParticleTypes.EXPLOSION_EMITTER)) {
                info.cancel();
                return;
            }
            if (NoRender.INSTANCE.particles.getValue()) {
                info.cancel();
            }
        }
    }
}
