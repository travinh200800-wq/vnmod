package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
//? if >=1.21.5 {
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
//?} else {
/*import net.minecraft.world.level.block.LeavesBlock;
*///?}
import net.minecraft.world.level.block.state.BlockState;

/**
 * True Minecraft leaf block for Vietnamese Mango Trees:
 * - Decays naturally when mango logs are chopped down (player-placed leaves stay persistent)
 * - Supports waterlogging, shears/hoe breaking, and Spectator (gm3) transparency
 * - Slowly grows hanging 3D mangoes underneath natural canopy leaves
 */
//? if >=1.21.5 {
public class MangoLeavesBlock extends TintedParticleLeavesBlock {
	public MangoLeavesBlock(Properties properties) {
		super(0.01f, properties);
	}
//?} else {
/*public class MangoLeavesBlock extends LeavesBlock {
	public MangoLeavesBlock(Properties properties) {
		super(properties);
	}
*///?}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return super.isRandomlyTicking(state) || !state.getValue(PERSISTENT);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		// 1. Run vanilla leaf decay first (decays when DISTANCE == 7 && !PERSISTENT)
		super.randomTick(state, level, pos, random);
		if (!level.getBlockState(pos).is(this)) {
			return;
		}
		// 2. Slow, natural mango fruiting only on natural tree canopies
		if (state.getValue(PERSISTENT) || random.nextInt(110) != 0) {
			return;
		}
		BlockPos hangPos = pos.below();
		if (!level.getBlockState(hangPos).isAir() || !level.getBlockState(hangPos.below()).isAir()) {
			return;
		}
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
					if (level.getBlockState(hangPos.offset(dx, dy, dz)).is(SpiceFeature.MANGO_FRUIT)) {
						return;
					}
				}
			}
		}
		level.setBlock(hangPos, SpiceFeature.MANGO_FRUIT.defaultBlockState().setValue(MangoFruitBlock.AGE, 0), Block.UPDATE_ALL);
	}
}
