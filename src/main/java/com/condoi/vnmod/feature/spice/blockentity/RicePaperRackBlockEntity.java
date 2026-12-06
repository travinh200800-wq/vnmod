package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.RicePaperRackBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class RicePaperRackBlockEntity extends BlockEntity {
	public static final int DRY_TICKS = 300; // 15 seconds in sunlight!
	private int dryTicks = 0;

	public RicePaperRackBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.RICE_PAPER_RACK_BE, pos, state);
	}

	public void resetDryTicks() {
		this.dryTicks = 0;
		setChanged();
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, RicePaperRackBlockEntity be) {
		int sheets = state.getValue(RicePaperRackBlock.SHEETS);
		if (sheets <= 0 || state.getValue(RicePaperRackBlock.DRIED)) {
			return;
		}
		boolean sunny = level.canSeeSky(pos.above()) && !level.isRaining() && level.getSkyDarken() < 4;
		if (!sunny) {
			return; // Bánh tráng bắt buộc phải phơi ngoài trời nắng!
		}
		be.dryTicks++;
		if (be.dryTicks >= DRY_TICKS) {
			be.dryTicks = 0;
			level.setBlock(pos, state.setValue(RicePaperRackBlock.DRIED, true), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.BLOCKS, 0.7f, 1.3f);
			be.setChanged();
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		dryTicks = input.getIntOr("DryTicks", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("DryTicks", dryTicks);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		dryTicks = ModRegistry.getInt(tag, "DryTicks", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("DryTicks", dryTicks);
	}
	*///?}
}
