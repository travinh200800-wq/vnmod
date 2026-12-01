package com.condoi.vnmod.feature.tobacco.blockentity;

import com.condoi.vnmod.core.util.ItemContainerHelper;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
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
 * Shulker-like BlockEntity for the traditional Vietnamese ceramic tobacco jar (Hũ Thuốc Lào),
 * holding up to 8 stacks (512) of dried shredded rustic tobacco with no GUI and preserving contents on break.
 */
public class TobaccoJarBlockEntity extends BlockEntity {
	public static final int MAX_STACKS = 8;
	public static final int MAX_CAPACITY = MAX_STACKS * 64;

	private final NonNullList<ItemStack> items = NonNullList.withSize(MAX_STACKS, ItemStack.EMPTY);

	public TobaccoJarBlockEntity(BlockPos pos, BlockState state) {
		super(TobaccoFeature.TOBACCO_JAR_BE, pos, state);
	}

	public boolean isEmpty() {
		return getTotalCount() == 0;
	}

	public int getTotalCount() {
		return ItemContainerHelper.countItems(items);
	}

	public int tryInsert(ItemStack source, boolean consume) {
		if (!source.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED)) {
			return 0;
		}
		int inserted = ItemContainerHelper.insertItem(
				items, TobaccoFeature.RUSTIC_TOBACCO_SHREDDED, source.getCount(), consume, source);
		if (inserted > 0) {
			setChanged();
		}
		return inserted;
	}

	public int tryInsertCount(int count) {
		int inserted = ItemContainerHelper.insertCount(items, TobaccoFeature.RUSTIC_TOBACCO_SHREDDED, count);
		if (inserted > 0) {
			setChanged();
		}
		return inserted;
	}

	public int tryTakeUpTo(int maxTake) {
		int taken = ItemContainerHelper.takeUpTo(items, maxTake);
		if (taken > 0) {
			setChanged();
		}
		return taken;
	}

	public boolean tryConsumeOne() {
		return tryTakeUpTo(1) > 0;
	}

	public ItemStack tryTakeStack() {
		ItemStack taken = ItemContainerHelper.takeStack(items);
		if (!taken.isEmpty()) {
			setChanged();
		}
		return taken;
	}

	public ItemStack toItemStack() {
		ItemStack stack = new ItemStack(TobaccoFeature.TOBACCO_JAR);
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
