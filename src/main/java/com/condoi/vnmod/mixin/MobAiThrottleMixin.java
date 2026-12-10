package com.condoi.vnmod.mixin;

import com.condoi.vnmod.perf.VnPerfConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Throttles distant Mob.serverAiStep() brain/goal ticking (10Hz at medium distance, 5Hz far away).
 * Physics, movement, damage, despawning, bosses, ridden mounts, and combat mobs run at full 20Hz!
 */
@Mixin(Mob.class)
public abstract class MobAiThrottleMixin {
	@Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true, require = 0)
	private void vnmod$throttleDistantAi(CallbackInfo ci) {
		if (!VnPerfConfig.mobAiThrottle) {
			return;
		}
		Mob self = (Mob) (Object) this;
		if (!(self.level() instanceof ServerLevel sl)) {
			return;
		}
		// Never throttle combat, hurt, mounted, or boss mobs
		if (self.hurtTime > 0
				|| self.isVehicle()
				|| self.getTarget() != null
				|| self.getMaxHealth() >= 80.0f) {
			return;
		}

		List<ServerPlayer> players = sl.players();
		if (players.isEmpty()) {
			return;
		}

		double minDistSq = Double.MAX_VALUE;
		for (int i = 0, n = players.size(); i < n; i++) {
			ServerPlayer p = players.get(i);
			if (p.isSpectator()) continue;
			double d = self.distanceToSqr(p);
			if (d < minDistSq) {
				minDistSq = d;
			}
		}

		if (minDistSq < VnPerfConfig.mobAiNearDistSq) {
			return;
		}

		long phase = sl.getGameTime() + self.getId();
		if (minDistSq < VnPerfConfig.mobAiFarDistSq) {
			if ((phase & 1L) != 0L) {
				ci.cancel();
			}
		} else {
			if ((phase & 3L) != 0L) {
				ci.cancel();
			}
		}
	}
}
