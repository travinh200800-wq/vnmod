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
 * Realistic Chibi Baby Villager Mango Poking AI:
 * Baby villagers equip the extra-long Bamboo Mango Picker Pole, walk under the mango branch,
 * repeatedly JUMP UP and poke the hanging mango over 5-6 attempts (~7-8 seconds) shaking leaves
 * each time before the mango finally drops!
 */
public class MangoFruitBlockEntity extends BlockEntity {
	private static final int POKES_TO_DROP = 5;
	private int pokeProgress = 0;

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

		// Run every 26 ticks (~1.3 seconds per jump/poke attempt -> realistic ~7-8s total!)
		if (((sl.getGameTime() + (pos.hashCode() & 15)) % 26L) != 0L) return;

		AABB searchBox = new AABB(pos).inflate(14.0, 9.0, 14.0);
		List<Villager> kids = sl.getEntitiesOfClass(Villager.class, searchBox, v -> v.isAlive() && v.isBaby());
		if (kids.isEmpty()) return;

		Villager chibi = kids.get(0);
		if (!chibi.getMainHandItem().is(SpiceFeature.MANGO_PICKER)) {
			chibi.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SpiceFeature.MANGO_PICKER));
		}

		double dx = (pos.getX() + 0.5) - chibi.getX();
		double dz = (pos.getZ() + 0.5) - chibi.getZ();
		double horizDistSq = dx * dx + dz * dz;

		if (horizDistSq > 9.0) {
			chibi.getNavigation().moveTo(pos.getX() + 0.5, chibi.getY(), pos.getZ() + 0.5, 0.68);
		} else {
			// Look straight up at the hanging mango and JUMP to poke it with the long bamboo pole!
			chibi.getNavigation().stop();
			chibi.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5);
			if (chibi.onGround()) {
				chibi.getJumpControl().jump();
				Vec3 vel = chibi.getDeltaMovement();
				chibi.setDeltaMovement(vel.x * 0.2, 0.38, vel.z * 0.2);
			}
			//? if <26.3 {
			/*chibi.swing(InteractionHand.MAIN_HAND);
			*///?}

			be.pokeProgress++;
			sl.sendParticles(ParticleTypes.COMPOSTER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.22, 0.15, 0.22, 0.02);
			sl.playSound(null, pos, SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);

			if (be.pokeProgress >= POKES_TO_DROP) {
				be.pokeProgress = 0;
				ItemStack dropped = MangoFruitBlock.harvestMango(sl, pos, state);
				if (!dropped.isEmpty()) {
					Containers.dropItemStack(sl, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, dropped);
					sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, chibi.getX(), chibi.getY() + 1.1, chibi.getZ(), 6, 0.3, 0.2, 0.3, 0.02);
					sl.playSound(null, chibi.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.85f, 1.45f);
				}
			}
		}
	}
}
