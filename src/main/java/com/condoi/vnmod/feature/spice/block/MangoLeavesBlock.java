package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MangoLeavesBlock extends Block {
	public MangoLeavesBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		// Naturally regrows baby mangoes underneath mango foliage!
		if (random.nextInt(14) == 0 && level.getBlockState(pos.below()).isAir() && level.getBlockState(pos.below(2)).isAir()) {
			level.setBlock(pos.below(), SpiceFeature.MANGO_FRUIT.defaultBlockState().setValue(MangoFruitBlock.AGE, 0), Block.UPDATE_ALL);
		}
	}
}
