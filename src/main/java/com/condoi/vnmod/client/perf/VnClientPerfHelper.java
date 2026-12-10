package com.condoi.vnmod.client.perf;

import com.condoi.vnmod.client.VnModClient;
import com.condoi.vnmod.perf.VnPerfConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Zero-allocation client-side entity & wall occlusion culling + F9 live preset switcher.
 */
public final class VnClientPerfHelper {
	private static final BlockPos.MutableBlockPos RAY_POS = new BlockPos.MutableBlockPos();
	private static boolean f9WasDown = false;
	private static int particleCounter = 0;

	private VnClientPerfHelper() {
	}

	public static void onClientTick(Minecraft mc) {
		if (mc.player == null || mc.level == null || mc.isPaused()) {
			f9WasDown = false;
			return;
		}
		boolean f9Down = VnModClient.isKeyDown(InputConstants.KEY_F9);
		if (f9Down && !f9WasDown) {
			VnPerfConfig.Preset next = VnPerfConfig.cyclePreset();
			Component msg = Component.literal("\u00a7a[VNMod T\u1ed1i \u01afu] \u00a7fCh\u1ebf \u0111\u1ed9: \u00a7e" + next.label + " \u00a77(F9 \u0111\u1ec3 \u0111\u1ed5i)");
			//? if >=26.2 {
			mc.gui.hud.setOverlayMessage(msg, false);
			//?} else {
			/*if (mc.levelRenderer != null) {
				mc.levelRenderer.allChanged();
			}
			mc.gui.setOverlayMessage(msg, false);
			*///?}
		}
		f9WasDown = f9Down;
	}

	public static boolean shouldCullEntity(Entity entity, double camX, double camY, double camZ) {
		if (!VnPerfConfig.entityCulling || entity == null) {
			return false;
		}
		// Never cull players, glowing mobs, ridden mounts, or huge bosses
		if (entity instanceof Player
				|| entity.isCurrentlyGlowing()
				|| entity.isVehicle()
				|| entity.getBbHeight() >= 2.8f) {
			return false;
		}

		double ex = entity.getX();
		double ey = entity.getY() + entity.getBbHeight() * 0.55;
		double ez = entity.getZ();
		double dx = ex - camX;
		double dy = ey - camY;
		double dz = ez - camZ;
		double distSq = dx * dx + dy * dy + dz * dz;

		if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
			return distSq > VnPerfConfig.itemMaxDistSq;
		}
		if (distSq > VnPerfConfig.entityMaxDistSq) {
			return true;
		}

		// Fast zero-allocation wall/cave occlusion check for entities > 14 blocks away
		if (VnPerfConfig.entityWallOcclusion && distSq > 196.0) {
			Level level = entity.level();
			if (level != null) {
				int blocked = 0;
				if (isOpaqueBlock(level, camX + dx * 0.30, camY + dy * 0.30, camZ + dz * 0.30)) blocked++;
				if (isOpaqueBlock(level, camX + dx * 0.55, camY + dy * 0.55, camZ + dz * 0.55)) blocked++;
				if (isOpaqueBlock(level, camX + dx * 0.78, camY + dy * 0.78, camZ + dz * 0.78)) blocked++;
				if (blocked >= 2) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean shouldCullParticle(double x, double y, double z) {
		if (!VnPerfConfig.particleCulling) {
			return false;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return false;
		}
		double dx = x - mc.player.getX();
		double dy = y - mc.player.getEyeY();
		double dz = z - mc.player.getZ();
		double distSq = dx * dx + dy * dy + dz * dz;
		double maxSq = VnPerfConfig.particleMaxDistSq;
		if (distSq > maxSq) {
			return true;
		}
		if (distSq > maxSq * 0.45 && VnPerfConfig.particleSkipMod > 1) {
			return (++particleCounter % VnPerfConfig.particleSkipMod) != 0;
		}
		return false;
	}

	private static boolean isOpaqueBlock(Level level, double x, double y, double z) {
		RAY_POS.set((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
		BlockState state = level.getBlockState(RAY_POS);
		return state.canOcclude() && state.isRedstoneConductor(level, RAY_POS);
	}
}