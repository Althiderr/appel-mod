package de.althiderfps.mixin;

import de.althiderfps.AlthiderFps;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void althiderfps$noParticles(CallbackInfoReturnable<Particle> cir) {
        if (AlthiderFps.config.noParticles) {
            cir.setReturnValue(null);
        }
    }
}
