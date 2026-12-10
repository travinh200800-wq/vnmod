package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.VillagerMangoHandler;
import com.condoi.vnmod.feature.spice.block.MangoFruitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * Mischievous Baby Villager Mango Poking AI:
 * - Delegates player-spotting flee, raid cooldowns, and 100% mango pickup to {@link VillagerMangoHandler}
 *   so baby villagers flee when caught by a player and ALWAYS pick up every mango they knock down!
 */
public class MangoFruitBlockEntity extends BlockEntity {
	private static final int POKES_TO_DROP = 5;
	private int pokeProgress = 0;
	private int jumpCooldown = 0;

	public MangoFruitBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.MANGO_FRUIT_BE, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, MangoFruitBlockEntity be) {
		if (!(level instanceof ServerLevel sl)) return;
		int age = state.getValue(MangoFruitBlock.AGE);
		if (age <= 0) {
			be.pokeProgress = 0;
			return;
		}
		// Zero-cost time-of-day check FIRST: outside noon/afternoon (4500..12800), wild mango trees do 0 entity scans!
		//? if >=26.1 {
		long tod = Math.floorMod(sl.getOverworldClockTime(), 24000L);
		//?} else {
		/*long tod = Math.floorMod(sl.getDayTime(), 24000L);
		*///?}
		if (tod < 4500L || tod > 12800L) {
			be.pokeProgress = 0;
			return;
		}
		// Idle mangoes scan every 40 ticks (2s) and skip completely if no player is within 48 blocks
		int step = be.pokeProgress > 0 ? 4 : 40;
		if (((sl.getGameTime() + (pos.hashCode() & 63)) % step) != 0L) return;
		if (be.pokeProgress == 0 && !sl.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 48.0)) return;

		AABB searchBox = new AABB(pos).inflate(14.0, 9.0, 14.0);
		List<Villager> kids = sl.getEntitiesOfClass(Villager.class, searchBox, v -> v.isAlive() && v.isBaby());
		if (kids.isEmpty()) return;

		Villager chibi = null;
		for (Villager candidate : kids) {
			if (VillagerMangoHandler.canStartOrContinuePoking(candidate, sl, pos)) {
				chibi = candidate;
				break;
			}
		}
		if (chibi == null) {
			be.pokeProgress = 0;
			return;
		}

		// Equip the long Bamboo Mango Picker Pole
		if (!chibi.getMainHandItem().is(SpiceFeature.MANGO_PICKER)) {
			chibi.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SpiceFeature.MANGO_PICKER));
		}

		double tx = pos.getX() + 0.5;
		double ty = pos.getY() + 0.45;
		double tz = pos.getZ() + 0.5;
		double dx = tx - chibi.getX();
		double dz = tz - chibi.getZ();
		double horizDistSq = dx * dx + dz * dz;

		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		chibi.setYHeadRot(yaw);
		chibi.yBodyRot = yaw;
		chibi.getLookControl().setLookAt(tx, ty, tz, 60.0f, 85.0f);

		if (horizDistSq > 7.5) {
			chibi.getNavigation().moveTo(tx, chibi.getY(), tz, 0.72);
			return;
		}

		chibi.getNavigation().stop();
		chibi.setXRot(-65.0f);

		if (be.jumpCooldown > 0) {
			be.jumpCooldown -= 4;
			return;
		}

		be.jumpCooldown = 24;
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
				ItemEntity itemEntity = new ItemEntity(sl, tx, pos.getY() + 0.1, tz, dropped);
				itemEntity.setDeltaMovement(0.0, -0.05, 0.0);
				itemEntity.setPickUpDelay(10);
				sl.addFreshEntity(itemEntity);
				VillagerMangoHandler.onMangoDropped(chibi, sl, pos, itemEntity);
				sl.playSound(null, chibi.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.85f, 1.45f);
			}
		}
	}
}
