package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.RiceSackBlock;
import com.condoi.vnmod.feature.spice.block.RiceSackBlock.SackContent;
import com.condoi.vnmod.feature.spice.item.RiceSackItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

/**
 * Stores up to 128 Brown Rice or White Rice inside a placeable 3D Rice Sack,
 * preserving full NBT when mined or picked up!
 */
public class RiceSackBlockEntity extends BlockEntity {
	private int count = 0;
	private boolean pickedUp = false;

	public RiceSackBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.RICE_SACK_BE, pos, state);
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = Math.max(0, Math.min(RiceSackItem.MAX_CAPACITY, count));
		setChanged();
	}

	public boolean isPickedUp() {
		return pickedUp;
	}

	public void markPickedUp() {
		this.pickedUp = true;
	}

	public SackContent getContent() {
		BlockState st = getBlockState();
		return st.hasProperty(RiceSackBlock.CONTENT) ? st.getValue(RiceSackBlock.CONTENT) : SackContent.EMPTY;
	}

	public int tryDeposit(SackContent incoming, ItemStack source, boolean consume) {
		SackContent cur = getContent();
		if (cur != SackContent.EMPTY && cur != incoming) {
			return 0;
		}
		int room = RiceSackItem.MAX_CAPACITY - count;
		if (room <= 0) {
			return 0;
		}
		int toAdd = Math.min(room, source.getCount());
		if (toAdd <= 0) {
			return 0;
		}
		count += toAdd;
		if (consume) {
			source.shrink(toAdd);
		}
		setChanged();
		if (level != null && !level.isClientSide() && cur != incoming) {
			level.setBlock(worldPosition, getBlockState().setValue(RiceSackBlock.CONTENT, incoming), Block.UPDATE_ALL);
		}
		return toAdd;
	}

	public ItemStack tryWithdraw(int maxAmount) {
		SackContent cur = getContent();
		if (count <= 0 || cur == SackContent.EMPTY) {
			return ItemStack.EMPTY;
		}
		int take = Math.min(maxAmount, count);
		count -= take;
		setChanged();
		ItemStack out = new ItemStack(cur == SackContent.BROWN_RICE ? SpiceFeature.BROWN_RICE : SpiceFeature.WHITE_RICE, take);
		if (count <= 0 && level != null && !level.isClientSide()) {
			level.setBlock(worldPosition, getBlockState().setValue(RiceSackBlock.CONTENT, SackContent.EMPTY), Block.UPDATE_ALL);
		}
		return out;
	}

	public ItemStack toSackItem(BlockState state) {
		SackContent c = state.hasProperty(RiceSackBlock.CONTENT) ? state.getValue(RiceSackBlock.CONTENT) : SackContent.EMPTY;
		if (c == SackContent.EMPTY || count <= 0) {
			return new ItemStack(SpiceFeature.RICE_SACK_ITEM, 1);
		}
		return RiceSackItem.createWithRice(c, count);
	}

	//? if >=1.21.5 {
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null && !level.isClientSide() && !pickedUp) {
			pickedUp = true;
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, toSackItem(state));
		}
		super.preRemoveSideEffects(pos, state);
	}
	//?}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		count = input.getIntOr(RiceSackItem.TAG_COUNT, 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt(RiceSackItem.TAG_COUNT, count);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		count = ModRegistry.getInt(tag, RiceSackItem.TAG_COUNT, 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt(RiceSackItem.TAG_COUNT, count);
	}
	*///?}
}
