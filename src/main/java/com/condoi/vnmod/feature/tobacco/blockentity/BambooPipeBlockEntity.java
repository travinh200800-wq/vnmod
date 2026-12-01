package com.condoi.vnmod.feature.tobacco.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.tobacco.item.BambooPipeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

/**
 * BlockEntity preserving water level and loaded tobacco state when a bamboo pipe is placed in the world.
 */
public class BambooPipeBlockEntity extends BlockEntity {
	private static final String TAG_WATER = "Water";
	private static final String TAG_LOADED = "Loaded";

	private int water = 0;
	private boolean loaded = false;

	public BambooPipeBlockEntity(BlockPos pos, BlockState state) {
		super(TobaccoFeature.BAMBOO_PIPE_BE, pos, state);
	}

	public int getWater() {
		return water;
	}

	public void setWater(int water) {
		this.water = Math.clamp(water, 0, BambooPipeItem.MAX_WATER);
		setChanged();
	}

	public boolean isLoaded() {
		return loaded;
	}

	public void setLoaded(boolean loaded) {
		this.loaded = loaded;
		setChanged();
	}

	public void loadFromStack(ItemStack stack) {
		this.water = BambooPipeItem.getWater(stack);
		this.loaded = BambooPipeItem.isLoaded(stack);
		setChanged();
	}

	public ItemStack toItemStack() {
		ItemStack stack = new ItemStack(TobaccoFeature.BAMBOO_PIPE);
		BambooPipeItem.setWater(stack, water);
		BambooPipeItem.setLoaded(stack, loaded);
		return stack;
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		water = input.getIntOr(TAG_WATER, 0);
		loaded = input.getBooleanOr(TAG_LOADED, false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt(TAG_WATER, water);
		output.putBoolean(TAG_LOADED, loaded);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		water = ModRegistry.getInt(tag, TAG_WATER, 0);
		loaded = ModRegistry.getBool(tag, TAG_LOADED, false);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt(TAG_WATER, water);
		tag.putBoolean(TAG_LOADED, loaded);
	}
	*///?}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}
}
