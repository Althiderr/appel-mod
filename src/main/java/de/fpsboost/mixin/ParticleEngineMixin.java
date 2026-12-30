package de.fpsboost.mixin;

import de.fpsboost.FpsBoost;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void fpsboost$noParticles(CallbackInfoReturnable<Particle> cir) {
        if (FpsBoost.config.noParticles) {
            cir.setReturnValue(null);
        }
    }
}
