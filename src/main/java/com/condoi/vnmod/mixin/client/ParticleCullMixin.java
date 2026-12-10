package com.condoi.vnmod.mixin.client;

import com.condoi.vnmod.client.perf.VnClientPerfHelper;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Skips allocating & simulating distant particles before they even hit the heap or GPU buffer.
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleCullMixin {
	@Inject(method = "createParticle", at = @At("HEAD"), cancellable = true, require = 0)
	private void vnmod$cullDistantParticles(
			ParticleOptions particleData, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed,
			CallbackInfoReturnable<Particle> cir
	) {
		if (VnClientPerfHelper.shouldCullParticle(x, y, z)) {
			cir.setReturnValue(null);
		}
	}
}
