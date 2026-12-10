package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CoconutGraterBlock;
import com.condoi.vnmod.feature.spice.block.CoconutGraterBlock.GraterStage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class CoconutGraterBlockEntity extends BlockEntity {
	public static final int REQUIRED_STROKES = 3;
	private int progress = 0;

	public CoconutGraterBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.COCONUT_GRATER_BE, pos, state);
	}

	public int getProgress() {
		return progress;
	}

	public boolean advanceGrate() {
		progress++;
		if (progress >= REQUIRED_STROKES) {
			progress = REQUIRED_STROKES;
			updateStage(GraterStage.READY);
			return true;
		}
		updateStage(GraterStage.GRATING);
		return false;
	}

	public ItemStack takeGratedCoconut() {
		BlockState st = getBlockState();
		if (!st.hasProperty(CoconutGraterBlock.STAGE) || st.getValue(CoconutGraterBlock.STAGE) != GraterStage.READY) {
			return ItemStack.EMPTY;
		}
		progress = 0;
		updateStage(GraterStage.EMPTY);
		return new ItemStack(SpiceFeature.GRATED_COCONUT, 1);
	}

	private void updateStage(GraterStage next) {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(CoconutGraterBlock.STAGE) && st.getValue(CoconutGraterBlock.STAGE) != next) {
				level.setBlock(worldPosition, st.setValue(CoconutGraterBlock.STAGE, next), Block.UPDATE_ALL);
			}
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		progress = input.getIntOr("GrateProgress", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("GrateProgress", progress);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		progress = ModRegistry.getInt(tag, "GrateProgress", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("GrateProgress", progress);
	}
	*///?}
}
