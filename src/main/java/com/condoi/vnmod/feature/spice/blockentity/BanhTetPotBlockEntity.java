package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.BanhTetPotBlock;
import com.condoi.vnmod.feature.spice.block.BanhTetPotBlock.PotStage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class BanhTetPotBlockEntity extends BlockEntity {
	public static final int MAX_ROLLS = 6;
	public static final int COOK_TICKS = 400; // 20 seconds for a full Tết cauldron batch

	private int rollCount = 0;
	private boolean water = false;
	private int cookTicks = 0;
	private boolean banhChung = false;

	public BanhTetPotBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.BANH_TET_POT_BE, pos, state);
	}

	public int getCount() {
		return rollCount;
	}

	public boolean hasWater() {
		return water;
	}

	public int getCookPercent() {
		return Math.min(100, Math.round(cookTicks * 100.0f / COOK_TICKS));
	}

	public boolean isBanhChung() {
		return banhChung;
	}

	public boolean tryAddRawBanh(boolean chung) {
		if (rollCount >= MAX_ROLLS) return false;
		if (rollCount > 0 && banhChung != chung) return false;
		if (rollCount == 0) banhChung = chung;
		rollCount++;
		updateStage(water ? PotStage.WATER : PotStage.LOADED);
		return true;
	}

	public boolean tryAddRawBanhTet() {
		return tryAddRawBanh(false);
	}

	public boolean tryAddWater() {
		if (water) return false;
		water = true;
		updateStage(PotStage.WATER);
		return true;
	}

	public ItemStack takeCookedBanhTet() {
		if (rollCount <= 0) return ItemStack.EMPTY;
		int out = rollCount;
		boolean wasChung = banhChung;
		rollCount = 0;
		water = false;
		cookTicks = 0;
		banhChung = false;
		updateStage(PotStage.EMPTY);
		return new ItemStack(wasChung ? SpiceFeature.BANH_CHUNG : SpiceFeature.BANH_TET, out);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, BanhTetPotBlockEntity be) {
		if (!(level instanceof ServerLevel sl)) return;
		PotStage stage = state.getValue(BanhTetPotBlock.STAGE);
		boolean hasLid = state.getValue(BanhTetPotBlock.LID);

		if (stage == PotStage.DONE) return;

		boolean heated = CookingPotBlockEntity.isHeated(sl, pos);
		if (be.rollCount > 0 && be.water && hasLid && heated) {
			if (stage != PotStage.BOILING) {
				be.updateStage(PotStage.BOILING);
			}
			be.cookTicks++;
			if (sl.getGameTime() % 14L == 0L) {
				sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						pos.getX() + 0.5, pos.getY() + 0.96, pos.getZ() + 0.5,
						2, 0.22, 0.05, 0.22, 0.015);
			}
			if (sl.getGameTime() % 45L == 0L) {
				sl.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.45f, 0.85f);
			}
			if (be.cookTicks >= COOK_TICKS) {
				be.cookTicks = COOK_TICKS;
				be.updateStage(PotStage.DONE);
				sl.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.85f, 1.15f);
				sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
						10, 0.25, 0.1, 0.25, 0.02);
			} else if (sl.getGameTime() % 20L == 0L) {
				be.setChanged();
			}
		} else if (stage == PotStage.BOILING) {
			be.updateStage(PotStage.WATER);
		}
	}

	private void updateStage(PotStage next) {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(BanhTetPotBlock.STAGE) && st.getValue(BanhTetPotBlock.STAGE) != next) {
				level.setBlock(worldPosition, st.setValue(BanhTetPotBlock.STAGE, next), Block.UPDATE_ALL);
			}
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		rollCount = input.getIntOr("RollCount", 0);
		water = input.getBooleanOr("HasWater", false);
		cookTicks = input.getIntOr("CookTicks", 0);
		banhChung = input.getBooleanOr("IsBanhChung", false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("RollCount", rollCount);
		output.putBoolean("HasWater", water);
		output.putInt("CookTicks", cookTicks);
		output.putBoolean("IsBanhChung", banhChung);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		rollCount = ModRegistry.getInt(tag, "RollCount", 0);
		water = ModRegistry.getBool(tag, "HasWater", false);
		cookTicks = ModRegistry.getInt(tag, "CookTicks", 0);
		banhChung = ModRegistry.getBool(tag, "IsBanhChung", false);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("RollCount", rollCount);
		tag.putBoolean("HasWater", water);
		tag.putInt("CookTicks", cookTicks);
		tag.putBoolean("IsBanhChung", banhChung);
	}
	*///?}
}
