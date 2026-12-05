package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.TofuPressBlock;
import com.condoi.vnmod.feature.spice.block.TofuPressBlock.PressStage;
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

/**
 * Khuôn Ép Đậu Hũ (Traditional Vietnamese Wooden Tofu Press):
 * 1) Pour Soy Milk from Glass Jar (soy_milk) -> stage=MILK
 * 2) Add coagulant (Lime or Coarse Salt) -> wooden lid + pressing stone closes -> stage=PRESSING (15s)
 * 3) Collect 4x 3D Tofu (Tàu Hủ)!
 */
public class TofuPressBlockEntity extends BlockEntity {
	public static final int PRESS_TICKS = 300; // 15 seconds
	public static final int TOFU_YIELD = 4;

	private int pressTicks = 0;

	public TofuPressBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.TOFU_PRESS_BE, pos, state);
	}

	public int getPressPercent() {
		return Math.min(100, Math.round(pressTicks * 100.0f / PRESS_TICKS));
	}

	public PressStage getStage() {
		BlockState st = getBlockState();
		return st.hasProperty(TofuPressBlock.STAGE) ? st.getValue(TofuPressBlock.STAGE) : PressStage.EMPTY;
	}

	public boolean tryPourSoyMilk() {
		if (getStage() != PressStage.EMPTY) return false;
		pressTicks = 0;
		updateStage(PressStage.MILK);
		return true;
	}

	public boolean tryStartPressing() {
		if (getStage() != PressStage.MILK) return false;
		pressTicks = 0;
		updateStage(PressStage.PRESSING);
		return true;
	}

	public ItemStack tryTakeTofu() {
		if (getStage() != PressStage.READY) return ItemStack.EMPTY;
		pressTicks = 0;
		updateStage(PressStage.EMPTY);
		return new ItemStack(SpiceFeature.TOFU, TOFU_YIELD);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, TofuPressBlockEntity be) {
		if (!(level instanceof ServerLevel sl)) return;
		if (!state.hasProperty(TofuPressBlock.STAGE) || state.getValue(TofuPressBlock.STAGE) != PressStage.PRESSING) {
			return;
		}
		be.pressTicks++;
		if (sl.getGameTime() % 18L == 0L) {
			sl.sendParticles(ParticleTypes.FALLING_WATER,
					pos.getX() + 0.5, pos.getY() + 0.28, pos.getZ() + 0.5, 2, 0.22, 0.04, 0.22, 0.01);
		}
		if (be.pressTicks >= PRESS_TICKS) {
			be.pressTicks = PRESS_TICKS;
			be.updateStage(PressStage.READY);
			sl.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.3f);
		} else if (sl.getGameTime() % 20L == 0L) {
			be.setChanged();
		}
	}

	private void updateStage(PressStage next) {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(TofuPressBlock.STAGE) && st.getValue(TofuPressBlock.STAGE) != next) {
				level.setBlock(worldPosition, st.setValue(TofuPressBlock.STAGE, next), Block.UPDATE_ALL);
			}
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		pressTicks = input.getIntOr("PressTicks", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("PressTicks", pressTicks);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		pressTicks = ModRegistry.getInt(tag, "PressTicks", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("PressTicks", pressTicks);
	}
	*///?}
}
