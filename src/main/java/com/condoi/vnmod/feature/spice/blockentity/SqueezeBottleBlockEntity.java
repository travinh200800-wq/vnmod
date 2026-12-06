package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.SqueezeBottleBlock;
import com.condoi.vnmod.feature.spice.block.SqueezeBottleBlock.BottleContents;
import com.condoi.vnmod.feature.spice.item.SqueezeBottleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class SqueezeBottleBlockEntity extends BlockEntity {
	private int uses = 0;
	private boolean pickedUp = false;

	public SqueezeBottleBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.SQUEEZE_BOTTLE_BE, pos, state);
	}

	public int getUses() {
		return uses;
	}

	public boolean isPickedUp() {
		return pickedUp;
	}

	public void markPickedUp() {
		this.pickedUp = true;
	}

	public void setUses(int uses) {
		this.uses = Math.max(0, uses);
		setChanged();
	}

	public ItemStack toBottleItem(BlockState state) {
		BottleContents contents = state.hasProperty(SqueezeBottleBlock.CONTENTS)
				? state.getValue(SqueezeBottleBlock.CONTENTS)
				: BottleContents.EMPTY;
		if (contents == BottleContents.CHILI_SAUCE) {
			int u = uses > 0 ? uses : SqueezeBottleItem.CHILI_SAUCE_MAX_USES;
			return SqueezeBottleItem.createChiliSauceBottle(u);
		}
		return new ItemStack(SpiceFeature.SQUEEZE_BOTTLE_ITEM, 1);
	}

	//? if >=1.21.5 {
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null && !level.isClientSide() && !pickedUp) {
			pickedUp = true;
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, toBottleItem(state));
		}
		super.preRemoveSideEffects(pos, state);
	}
	//?}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		uses = input.getIntOr(SqueezeBottleItem.TAG_USES, 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt(SqueezeBottleItem.TAG_USES, uses);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		uses = ModRegistry.getInt(tag, SqueezeBottleItem.TAG_USES, 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt(SqueezeBottleItem.TAG_USES, uses);
	}
	*///?}
}
