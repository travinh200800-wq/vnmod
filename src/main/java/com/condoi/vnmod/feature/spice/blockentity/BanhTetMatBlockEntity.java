package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.BanhTetMatBlock;
import com.condoi.vnmod.feature.spice.block.BanhTetMatBlock.MatStage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BanhTetMatBlockEntity extends BlockEntity {
	public BanhTetMatBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.BANH_TET_MAT_BE, pos, state);
	}

	public boolean advanceTo(MatStage next) {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(BanhTetMatBlock.STAGE)) {
				level.setBlock(worldPosition, st.setValue(BanhTetMatBlock.STAGE, next), Block.UPDATE_ALL);
				return true;
			}
		}
		return false;
	}
}
