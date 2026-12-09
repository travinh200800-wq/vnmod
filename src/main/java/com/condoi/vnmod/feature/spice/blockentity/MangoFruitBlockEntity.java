package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.MangoFruitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
//? if >=1.21.11 {
import net.minecraft.world.entity.npc.villager.Villager;
//?} else {
/*import net.minecraft.world.entity.npc.Villager;
*///?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Unwavering Chibi Baby Villager Mango Poking AI:
 * - Equips the long racket-style Bamboo Mango Picker Pole (Cây Hái Xoài dài).
 * - Stays locked onto the mango (never distracted!), looks straight UP at the fruit,
 *   jumps repeatedly (5 attempts ~6s) shaking leaves until the mango drops,
 *   then runs over and PICKS UP the fallen mango!
 */
public class MangoFruitBlockEntity extends BlockEntity {
	private static final int POKES_TO_DROP = 5;
	private int pokeProgress = 0;
	private int jumpCooldown = 0;
	private int pickupWindowTicks = 0;

	public MangoFruitBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.MANGO_FRUIT_BE, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, MangoFruitBlockEntity be) {
		if (!(level instanceof ServerLevel sl)) return;

		// Run every 4 ticks so the chibi villager stays strictly focused and never wanders off!
		if (((sl.getGameTime() + (pos.hashCode() & 3)) % 4L) != 0L) return;

		AABB searchBox = new AABB(pos).inflate(14.0, 9.0, 14.0);
		List<Villager> kids = sl.getEntitiesOfClass(Villager.class, searchBox, v -> v.isAlive() && v.isBaby());
		if (kids.isEmpty()) return;
		Villager chibi = kids.get(0);

		// Phase B: After mango drops, chibi runs to pick up the fallen mango!
		if (be.pickupWindowTicks > 0) {
			be.pickupWindowTicks -= 4;
			AABB dropBox = new AABB(pos.getX() - 5, pos.getY() - 8, pos.getZ() - 5, pos.getX() + 6, pos.getY() + 2, pos.getZ() + 6);
			List<ItemEntity> mangoes = sl.getEntitiesOfClass(ItemEntity.class, dropBox,
					ie -> ie.isAlive() && (ie.getItem().is(SpiceFeature.GREEN_MANGO) || ie.getItem().is(SpiceFeature.RIPE_MANGO)));
			if (!mangoes.isEmpty()) {
				ItemEntity target = mangoes.get(0);
				if (chibi.distanceToSqr(target) <= 3.2) {
					ItemStack picked = target.getItem().copy();
					picked.setCount(1);
					target.discard();
					chibi.setItemInHand(InteractionHand.OFF_HAND, picked);
					sl.playSound(null, chibi.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.8f, 1.3f);
					sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, chibi.getX(), chibi.getY() + 1.1, chibi.getZ(), 6, 0.3, 0.2, 0.3, 0.02);
					be.pickupWindowTicks = 0;
				} else {
					chibi.getNavigation().moveTo(target.getX(), target.getY(), target.getZ(), 0.78);
					chibi.getLookControl().setLookAt(target.getX(), target.getY() + 0.2, target.getZ(), 45.0f, 60.0f);
				}
			}
			return;
		}

		int age = state.getValue(MangoFruitBlock.AGE);
		if (age <= 0) {
			be.pokeProgress = 0;
			return;
		}

		// Equip the extra-long Mango Picker Pole
		if (!chibi.getMainHandItem().is(SpiceFeature.MANGO_PICKER)) {
			chibi.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SpiceFeature.MANGO_PICKER));
		}

		double tx = pos.getX() + 0.5;
		double ty = pos.getY() + 0.45;
		double tz = pos.getZ() + 0.5;
		double dx = tx - chibi.getX();
		double dz = tz - chibi.getZ();
		double horizDistSq = dx * dx + dz * dz;

		// Continuously lock gaze UP at the mango so the chibi is never distracted!
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		chibi.setYHeadRot(yaw);
		chibi.yBodyRot = yaw;
		chibi.getLookControl().setLookAt(tx, ty, tz, 60.0f, 85.0f);

		if (horizDistSq > 7.5) {
			chibi.getNavigation().moveTo(tx, chibi.getY(), tz, 0.72);
			return;
		}

		// Under the tree: halt wandering, tilt head straight UP at the mango, and jump repeatedly!
		chibi.getNavigation().stop();
		chibi.setXRot(-65.0f);

		if (be.jumpCooldown > 0) {
			be.jumpCooldown -= 4;
			return;
		}

		be.jumpCooldown = 24; // ~1.2s between jumps
		if (chibi.onGround()) {
			chibi.getJumpControl().jump();
			Vec3 vel = chibi.getDeltaMovement();
			chibi.setDeltaMovement(vel.x * 0.15, 0.40, vel.z * 0.15);
		}
		//? if <26.3 {
		/*chibi.swing(InteractionHand.MAIN_HAND);
		*///?}

		be.pokeProgress++;
		sl.sendParticles(ParticleTypes.COMPOSTER, tx, ty, tz, 4, 0.22, 0.15, 0.22, 0.02);
		sl.playSound(null, pos, SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);

		if (be.pokeProgress >= POKES_TO_DROP) {
			be.pokeProgress = 0;
			ItemStack dropped = MangoFruitBlock.harvestMango(sl, pos, state);
			if (!dropped.isEmpty()) {
				Containers.dropItemStack(sl, tx, pos.getY() + 0.1, tz, dropped);
				be.pickupWindowTicks = 100; // 5 seconds to run over and pick up the mango!
				sl.playSound(null, chibi.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.85f, 1.45f);
			}
		}
	}
}
