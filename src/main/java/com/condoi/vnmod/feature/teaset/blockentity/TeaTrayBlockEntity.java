package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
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
 * BlockEntity for the standalone aluminum tea tray.
 * Stores teapot and individual empty/filled teacups and syncs directly to the client renderer.
 */
public class TeaTrayBlockEntity extends BlockEntity {
	public static final int MAX_CUPS = TeaTrayStorage.MAX_CUPS;
	private static final int TEAPOT_SLOT = 0;
	private static final int FIRST_CUP_SLOT = 1;
	private static final int TOTAL_SLOTS = 1 + MAX_CUPS;

	private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
	private final TeaTrayStorage storage = new TeaTrayStorage(items, TEAPOT_SLOT, FIRST_CUP_SLOT);

	public TeaTrayBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.TEA_TRAY_BE, pos, state);
	}

	public TeaTrayStorage getStorage() {
		return storage;
	}

	public boolean hasTeapot() {
		return storage.hasTeapot();
	}

	public int getCupCount() {
		return storage.getCupCount();
	}

	public boolean hasBrewedTeapot() {
		return storage.hasBrewedTea();
	}

	public boolean hasAnyEmptyCup() {
		return storage.hasAnyEmptyCup();
	}

	public boolean tryPlaceTeapot(ItemStack sourceStack, boolean consumeFromSource) {
		if (storage.tryPlaceTeapot(sourceStack, consumeFromSource)) {
			syncTrayState();
			return true;
		}
		return false;
	}

	public boolean tryMixGlass(
			net.minecraft.world.level.Level level,
			BlockPos pos,
			net.minecraft.world.entity.player.Player player,
			net.minecraft.world.InteractionHand hand,
			ItemStack ingredient
	) {
		if (storage.tryMixGlassIngredient(level, pos, player, hand, ingredient)) {
			syncTrayState();
			return true;
		}
		return false;
	}

	public boolean tryPlaceCup(ItemStack sourceStack, boolean consumeFromSource) {
		if (storage.tryPlaceCup(sourceStack, consumeFromSource)) {
			syncTrayState();
			return true;
		}
		return false;
	}

	public boolean tryPourCups() {
		if (storage.tryPourCups()) {
			syncTrayState();
			return true;
		}
		return false;
	}

	public ItemStack tryTakeFilledCup() {
		ItemStack taken = storage.tryTakeFilledCup();
		if (!taken.isEmpty()) {
			syncTrayState();
		}
		return taken;
	}

	public TeaTrayStorage.ServedCup tryServeCustomerCup() {
		TeaTrayStorage.ServedCup served = storage.tryServeCustomerCup();
		if (served != null) {
			syncTrayState();
		}
		return served;
	}

	public boolean tryReturnEmptyCup(ItemStack emptyCup) {
		if (storage.tryReturnEmptyCup(emptyCup)) {
			syncTrayState();
			return true;
		}
		return false;
	}

	public ItemStack tryTakeTeapot() {
		ItemStack taken = storage.tryTakeTeapot();
		if (!taken.isEmpty()) {
			syncTrayState();
		}
		return taken;
	}

	public ItemStack tryTakeCup() {
		ItemStack taken = storage.tryTakeCup();
		if (!taken.isEmpty()) {
			syncTrayState();
		}
		return taken;
	}

	private void syncTrayState() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState state = getBlockState();
			level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
			level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items.clear();
		ContainerHelper.loadAllItems(input, items);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		items.clear();
		ContainerHelper.loadAllItems(tag, items, registries);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
	}
	*///?}

	//? if >=1.21.5 {
	@Override
	//?}
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			Containers.dropContents(level, pos, items);
		}
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}
}
