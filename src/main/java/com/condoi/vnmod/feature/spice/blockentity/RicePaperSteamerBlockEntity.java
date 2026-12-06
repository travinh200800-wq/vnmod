package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.RicePaperSteamerBlock;
import com.condoi.vnmod.feature.spice.block.RicePaperSteamerBlock.SteamerStage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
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

public class RicePaperSteamerBlockEntity extends BlockEntity {
	public static final int STEAM_TICKS = 80; // 4 seconds per steamed sheet!

	private int waterCharges = 0;
	private int cookTicks = 0;

	public RicePaperSteamerBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.RICE_PAPER_STEAMER_BE, pos, state);
	}

	public void fillWater(int charges) {
		this.waterCharges = Math.min(16, this.waterCharges + charges);
		this.cookTicks = 0;
		setChanged();
	}

	public void startSteaming() {
		this.cookTicks = 0;
		setChanged();
	}

	public boolean consumeWaterCharge() {
		this.waterCharges = Math.max(0, this.waterCharges - 1);
		this.cookTicks = 0;
		setChanged();
		return this.waterCharges > 0;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, RicePaperSteamerBlockEntity be) {
		if (state.getValue(RicePaperSteamerBlock.STAGE) != SteamerStage.BATTER) {
			return;
		}
		if (!CookingPotBlockEntity.isHeated(level, pos)) {
			return;
		}
		be.cookTicks++;
		if (be.cookTicks >= STEAM_TICKS) {
			be.cookTicks = 0;
			level.setBlock(pos, state.setValue(RicePaperSteamerBlock.STAGE, SteamerStage.READY), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.45f, 1.4f);
			if (level instanceof ServerLevel sl) {
				sl.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 5, 0.2, 0.08, 0.2, 0.02);
			}
			be.setChanged();
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		waterCharges = input.getIntOr("WaterCharges", 0);
		cookTicks = input.getIntOr("CookTicks", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("WaterCharges", waterCharges);
		output.putInt("CookTicks", cookTicks);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		waterCharges = ModRegistry.getInt(tag, "WaterCharges", 0);
		cookTicks = ModRegistry.getInt(tag, "CookTicks", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("WaterCharges", waterCharges);
		tag.putInt("CookTicks", cookTicks);
	}
	*///?}
}
