package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModDurabilityUtil;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.item.FishSauceBottleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class FishSauceBottleBlockEntity extends BlockEntity {
	private int remainingUses = FishSauceBottleItem.DEFAULT_MAX_USES;
	private int maxUses = FishSauceBottleItem.DEFAULT_MAX_USES;

	public FishSauceBottleBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.FISH_SAUCE_BOTTLE_BE, pos, state);
	}

	public int getRemainingUses() { return remainingUses; }
	public int getMaxUses() { return maxUses; }

	public void loadFromStack(ItemStack stack) {
		this.maxUses = FishSauceBottleItem.getMaxUses(stack);
		this.remainingUses = FishSauceBottleItem.getRemainingUses(stack);
		setChanged();
	}

	public ItemStack toItemStack() {
		ItemStack stack = new ItemStack(SpiceFeature.FISH_SAUCE_BOTTLE);
		VnModDurabilityUtil.syncDurability(stack, remainingUses, maxUses);
		return stack;
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		maxUses = Math.max(1, input.getIntOr("MaxUses", FishSauceBottleItem.DEFAULT_MAX_USES));
		remainingUses = Math.max(0, Math.min(maxUses, input.getIntOr("RemainingUses", maxUses)));
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("MaxUses", maxUses);
		output.putInt("RemainingUses", remainingUses);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		maxUses = Math.max(1, ModRegistry.getInt(tag, "MaxUses", FishSauceBottleItem.DEFAULT_MAX_USES));
		remainingUses = Math.max(0, Math.min(maxUses, ModRegistry.getInt(tag, "RemainingUses", maxUses)));
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("MaxUses", maxUses);
		tag.putInt("RemainingUses", remainingUses);
	}
	*///?}
}
