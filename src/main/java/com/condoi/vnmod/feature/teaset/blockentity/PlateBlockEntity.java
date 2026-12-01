package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.MixOutcome;
import com.condoi.vnmod.feature.teaset.block.PlateBlock;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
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
 * BlockEntity for the ceramic snack plate holding either up to 16 roasted sunflower seeds
 * or a single glass cup (trà đá / trà đường / nước lọc).
 */
public class PlateBlockEntity extends BlockEntity {
	public static final int MAX_SEEDS = 16;
	private static final int SEED_SLOT = 0;
	private static final int CUP_SLOT = 1;

	private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);

	public PlateBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.PLATE_BE, pos, state);
	}

	public int getSeedCount() {
		return items.get(SEED_SLOT).getCount();
	}

	public boolean isEmpty() {
		return items.get(SEED_SLOT).isEmpty();
	}

	public boolean hasGlassCup() {
		return !items.get(CUP_SLOT).isEmpty();
	}

	public ItemStack getGlassCup() {
		return items.get(CUP_SLOT);
	}

	public boolean hasAnyContent() {
		return !isEmpty() || hasGlassCup();
	}

	public int tryAddSeeds(ItemStack source, boolean consume) {
		if (hasGlassCup() || !source.is(TeaSetFeature.SUNFLOWER_SEEDS) || source.isEmpty()) {
			return 0;
		}
		ItemStack current = items.get(SEED_SLOT);
		int space = MAX_SEEDS - current.getCount();
		if (space <= 0) {
			return 0;
		}
		int move = Math.min(space, source.getCount());
		if (current.isEmpty()) {
			items.set(SEED_SLOT, new ItemStack(TeaSetFeature.SUNFLOWER_SEEDS, move));
		} else {
			current.grow(move);
		}
		if (consume) {
			source.shrink(move);
		}
		syncState();
		return move;
	}

	public boolean tryPlaceGlassCup(ItemStack source, boolean consume) {
		if (hasAnyContent() || !source.is(TeaSetFeature.GLASS_CUP.asItem())) {
			return false;
		}
		items.set(CUP_SLOT, GlassCupItem.createStack(GlassCupItem.getIceUses(source), GlassCupItem.getLiquid(source)));
		if (consume) {
			source.shrink(1);
		}
		syncState();
		return true;
	}

	public boolean tryMixGlassCup(
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			ItemStack ingredient
	) {
		if (!hasGlassCup()) {
			return false;
		}
		ItemStack cup = items.get(CUP_SLOT);
		MixOutcome outcome = GlassCupBlock.tryMixIngredient(
				level, pos, player, hand, ingredient,
				GlassCupItem.getIceUses(cup), GlassCupItem.getLiquid(cup));
		if (outcome == null) {
			return false;
		}
		if (outcome.changed()) {
			items.set(CUP_SLOT, GlassCupItem.createStack(outcome.iceUses(), outcome.liquid()));
			syncState();
		}
		if (!level.isClientSide() && outcome.message() != null && player instanceof ServerPlayer sp) {
			sp.sendSystemMessage(outcome.message(), true);
		}
		return true;
	}

	public boolean tryDrinkGlassCup(Level level, Player player) {
		if (!hasGlassCup()) {
			return false;
		}
		ItemStack cup = items.get(CUP_SLOT);
		if (!GlassCupItem.isDrinkable(cup)) {
			return false;
		}
		GlassCupItem.drinkEffects(level, player, GlassCupItem.hasIce(cup), GlassCupItem.getLiquid(cup));
		items.set(CUP_SLOT, GlassCupItem.createAfterDrink(cup));
		syncState();
		return true;
	}

	public ItemStack tryTakeDrinkableGlass() {
		ItemStack cup = items.get(CUP_SLOT);
		if (cup.isEmpty() || !GlassCupItem.isDrinkable(cup)) {
			return ItemStack.EMPTY;
		}
		items.set(CUP_SLOT, ItemStack.EMPTY);
		syncState();
		return cup;
	}

	public ItemStack tryTakeGlassCup() {
		ItemStack cup = items.get(CUP_SLOT);
		if (cup.isEmpty()) {
			return ItemStack.EMPTY;
		}
		items.set(CUP_SLOT, ItemStack.EMPTY);
		syncState();
		return cup;
	}

	public boolean tryEatOne() {
		ItemStack current = items.get(SEED_SLOT);
		if (current.isEmpty()) {
			return false;
		}
		current.shrink(1);
		if (current.isEmpty()) {
			items.set(SEED_SLOT, ItemStack.EMPTY);
		}
		syncState();
		return true;
	}

	public ItemStack tryTakeAll() {
		ItemStack current = items.get(SEED_SLOT);
		if (current.isEmpty()) {
			return ItemStack.EMPTY;
		}
		items.set(SEED_SLOT, ItemStack.EMPTY);
		syncState();
		return current;
	}

	private void syncState() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState current = getBlockState();
			if (current.getBlock() instanceof PlateBlock) {
				BlockState updated = current.setValue(PlateBlock.FILLED, !isEmpty());
				level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
				level.sendBlockUpdated(worldPosition, updated, updated, Block.UPDATE_ALL);
			}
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
