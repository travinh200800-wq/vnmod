package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CoconutMilkPressBlock;
import com.condoi.vnmod.feature.spice.block.CoconutMilkPressBlock.MilkPressStage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class CoconutMilkPressBlockEntity extends BlockEntity {
	public static final int REQUIRED_SQUEEZES = 3;
	private int squeezeCount = 0;

	public CoconutMilkPressBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.COCONUT_MILK_PRESS_BE, pos, state);
	}

	public int getSqueezeCount() {
		return squeezeCount;
	}

	public MilkPressStage getStage() {
		BlockState st = getBlockState();
		return st.hasProperty(CoconutMilkPressBlock.STAGE) ? st.getValue(CoconutMilkPressBlock.STAGE) : MilkPressStage.EMPTY;
	}

	public boolean tryAddGratedCoconut() {
		if (getStage() != MilkPressStage.EMPTY) return false;
		squeezeCount = 0;
		updateStage(MilkPressStage.FILLED);
		return true;
	}

	public boolean tryAddWater() {
		if (getStage() != MilkPressStage.FILLED) return false;
		squeezeCount = 0;
		updateStage(MilkPressStage.SOAKED);
		return true;
	}

	public boolean advanceSqueeze() {
		if (getStage() != MilkPressStage.SOAKED) return false;
		squeezeCount++;
		if (squeezeCount >= REQUIRED_SQUEEZES) {
			squeezeCount = REQUIRED_SQUEEZES;
			updateStage(MilkPressStage.SQUEEZED);
			return true;
		}
		setChanged();
		return false;
	}

	public boolean tryScoopCoconutMilk() {
		if (getStage() != MilkPressStage.SQUEEZED) return false;
		squeezeCount = 0;
		updateStage(MilkPressStage.EMPTY);
		return true;
	}

	private void updateStage(MilkPressStage next) {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(CoconutMilkPressBlock.STAGE) && st.getValue(CoconutMilkPressBlock.STAGE) != next) {
				level.setBlock(worldPosition, st.setValue(CoconutMilkPressBlock.STAGE, next), Block.UPDATE_ALL);
			}
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		squeezeCount = input.getIntOr("SqueezeCount", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("SqueezeCount", squeezeCount);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		squeezeCount = ModRegistry.getInt(tag, "SqueezeCount", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("SqueezeCount", squeezeCount);
	}
	*///?}
}
