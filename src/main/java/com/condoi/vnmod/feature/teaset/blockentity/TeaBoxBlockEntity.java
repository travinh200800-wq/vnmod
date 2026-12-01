package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.core.util.ItemContainerHelper;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shulker-like BlockEntity for the tin tea box (hộp trà) storing up to 10 stacks of dried tea leaves (640 max)
 * without a GUI. Preserves contents in {@link DataComponents#CONTAINER} when broken and picked up.
 */
public class TeaBoxBlockEntity extends BlockEntity {
	public static final int MAX_STACKS = 10;
	public static final int MAX_CAPACITY = MAX_STACKS * 64;

	private final NonNullList<ItemStack> items = NonNullList.withSize(MAX_STACKS, ItemStack.EMPTY);

	public TeaBoxBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.TEA_BOX_BE, pos, state);
	}

	public boolean isEmpty() {
		return getTotalCount() == 0;
	}

	public int getTotalCount() {
		return countLeaves(items);
	}

	public int tryInsert(ItemStack source, boolean consume) {
		int inserted = insertLeaves(items, source, consume);
		if (inserted > 0) {
			setChanged();
		}
		return inserted;
	}

	public ItemStack tryTakeStack() {
		ItemStack taken = takeLeafStack(items);
		if (!taken.isEmpty()) {
			setChanged();
		}
		return taken;
	}

	public static int countLeaves(NonNullList<ItemStack> stacks) {
		return ItemContainerHelper.countItems(stacks);
	}

	public static int insertLeaves(NonNullList<ItemStack> stacks, ItemStack source, boolean consume) {
		if (!source.is(TeaSetFeature.DRIED_TEA_LEAVES)) {
			return 0;
		}
		return ItemContainerHelper.insertItem(
				stacks, TeaSetFeature.DRIED_TEA_LEAVES, source.getCount(), consume, source);
	}

	public static ItemStack takeLeafStack(NonNullList<ItemStack> stacks) {
		return ItemContainerHelper.takeStack(stacks);
	}

	public ItemStack toItemStack() {
		ItemStack stack = new ItemStack(TeaSetFeature.TEA_BOX);
		if (!isEmpty()) {
			stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
		}
		return stack;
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
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		items.clear();
		components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
	}
	//?} else {
	/*@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
		super.applyImplicitComponents(components);
		items.clear();
		components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
	}
	*///?}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		if (!isEmpty()) {
			builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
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
