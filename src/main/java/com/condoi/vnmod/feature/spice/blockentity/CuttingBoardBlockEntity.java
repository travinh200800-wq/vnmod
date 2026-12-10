package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

import java.util.List;

/**
 * BlockEntity for Vietnamese Cutting Boards:
 * - Scallion -> Chopped Scallion (2x)
 * - Raw Porkchop -> Lean Pork (1x) + Pork Fat (1x) + Pork Skin (1x)
 */
public class CuttingBoardBlockEntity extends BlockEntity {
	public static final int CODE_EMPTY = 0;
	public static final int CODE_SCALLION = 1;
	public static final int CODE_CHOPPED_SCALLION = 2;
	public static final int CODE_PORKCHOP = 3;
	public static final int CODE_ROASTED_CORN = 4;
	public static final int CODE_SCALLION_CORN = 5;
	public static final int CODE_BOILED_PORK_SKIN = 6;
	public static final int CODE_SHREDDED_PORK_SKIN = 7;
	public static final int CODE_WOOD_EAR = 8;
	public static final int CODE_DRIED_WOOD_EAR = 9;
	public static final int CODE_SLICED_WOOD_EAR = 10;
	public static final int CODE_COOKED_GLASS_NOODLES = 11;
	public static final int CODE_DRY_GLASS_NOODLES = 12;
	public static final int CODE_CHOPPED_GLASS_NOODLES = 13;
	public static final int CODE_CUCUMBER = 14;
	public static final int CODE_SLICED_CUCUMBER = 15;
	public static final int CODE_TOMATO = 16;
	public static final int CODE_SLICED_TOMATO = 17;
	public static final int CODE_GARLIC = 18;
	public static final int CODE_MINCED_GARLIC = 19;
	public static final int CODE_LEAN_PORK = 20;
	public static final int CODE_MINCED_PORK = 21;
	public static final int CODE_PEANUT = 22;
	public static final int CODE_PEANUT_KERNEL = 23;
	public static final int CODE_COCONUT = 24;
	public static final int CODE_HALVED_COCONUT = 25;
	public static final int CODE_GREEN_COCONUT = 26;
	public static final int CODE_MEDIUM_COCONUT = 27;
	public static final int CODE_BANH_TET = 28;
	public static final int CODE_BANH_TET_SLICE = 29;
	public static final int CODE_BANH_CHUNG = 30;
	public static final int CODE_BANH_CHUNG_PIECE = 31;

	private int itemCode = CODE_EMPTY;
	private int itemCount = 0;

	public CuttingBoardBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.CUTTING_BOARD_BE, pos, state);
	}

	public boolean isEmpty() {
		return itemCode == CODE_EMPTY || itemCount <= 0;
	}

	public boolean canChop() {
		return (itemCode == CODE_SCALLION || itemCode == CODE_PORKCHOP || itemCode == CODE_BOILED_PORK_SKIN || itemCode == CODE_WOOD_EAR || itemCode == CODE_DRIED_WOOD_EAR || itemCode == CODE_COOKED_GLASS_NOODLES || itemCode == CODE_DRY_GLASS_NOODLES || itemCode == CODE_CUCUMBER || itemCode == CODE_TOMATO || itemCode == CODE_GARLIC || itemCode == CODE_PEANUT || itemCode == CODE_COCONUT || itemCode == CODE_GREEN_COCONUT || itemCode == CODE_MEDIUM_COCONUT || itemCode == CODE_BANH_TET || itemCode == CODE_BANH_CHUNG) && itemCount > 0;
	}

	public boolean canBrushCorn() {
		return itemCode == CODE_ROASTED_CORN && itemCount > 0;
	}

	public static boolean isPlaceable(ItemStack stack) {
		return stack.is(SpiceFeature.SCALLION) || stack.is(Items.PORKCHOP) || stack.is(SpiceFeature.ROASTED_CORN) || stack.is(SpiceFeature.BOILED_PORK_SKIN) || stack.is(SpiceFeature.WOOD_EAR_MUSHROOM) || stack.is(SpiceFeature.DRIED_WOOD_EAR_MUSHROOM) || stack.is(SpiceFeature.COOKED_GLASS_NOODLES) || stack.is(SpiceFeature.GLASS_NOODLES) || stack.is(SpiceFeature.CUCUMBER) || stack.is(SpiceFeature.TOMATO) || stack.is(SpiceFeature.GARLIC) || stack.is(SpiceFeature.PEANUT) || stack.is(SpiceFeature.COCONUT) || stack.is(SpiceFeature.GREEN_COCONUT) || stack.is(SpiceFeature.MEDIUM_COCONUT) || stack.is(SpiceFeature.BANH_TET) || stack.is(SpiceFeature.BANH_CHUNG);
	}

	public boolean tryPlace(ItemStack stack) {
		if (!isEmpty() || !isPlaceable(stack)) {
			return false;
		}
		if (stack.is(SpiceFeature.SCALLION)) {
			itemCode = CODE_SCALLION;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(Items.PORKCHOP)) {
			itemCode = CODE_PORKCHOP;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.ROASTED_CORN)) {
			itemCode = CODE_ROASTED_CORN;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.BOILED_PORK_SKIN)) {
			itemCode = CODE_BOILED_PORK_SKIN;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.WOOD_EAR_MUSHROOM)) {
			itemCode = CODE_WOOD_EAR;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.DRIED_WOOD_EAR_MUSHROOM)) {
			itemCode = CODE_DRIED_WOOD_EAR;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.COOKED_GLASS_NOODLES)) {
			itemCode = CODE_COOKED_GLASS_NOODLES;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.GLASS_NOODLES)) {
			itemCode = CODE_DRY_GLASS_NOODLES;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.CUCUMBER)) {
			itemCode = CODE_CUCUMBER;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.TOMATO)) {
			itemCode = CODE_TOMATO;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.GARLIC)) {
			itemCode = CODE_GARLIC;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.LEAN_PORK)) {
			itemCode = CODE_LEAN_PORK;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.PEANUT)) {
			itemCode = CODE_PEANUT;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.COCONUT)) {
			itemCode = CODE_COCONUT;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.GREEN_COCONUT)) {
			itemCode = CODE_GREEN_COCONUT;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.MEDIUM_COCONUT)) {
			itemCode = CODE_MEDIUM_COCONUT;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.BANH_TET)) {
			itemCode = CODE_BANH_TET;
			itemCount = 1;
			sync();
			return true;
		}
		if (stack.is(SpiceFeature.BANH_CHUNG)) {
			itemCode = CODE_BANH_CHUNG;
			itemCount = 1;
			sync();
			return true;
		}
		return false;
	}

	/**
	 * Chops the ingredient on the board.
	 * Returns extra items to give directly to the player (for multi-output cuts like Porkchop -> Lean Pork + Fat + Skin),
	 * or an empty list if the result stays on the board (like Scallion -> Chopped Scallion).
	 */
	public List<ItemStack> chop() {
		if (itemCode == CODE_SCALLION && itemCount > 0) {
			itemCode = CODE_CHOPPED_SCALLION;
			itemCount = 2;
			sync();
			return List.of();
		}
		if (itemCode == CODE_BOILED_PORK_SKIN && itemCount > 0) {
			itemCode = CODE_SHREDDED_PORK_SKIN;
			itemCount = 2;
			sync();
			return List.of();
		}
		if ((itemCode == CODE_WOOD_EAR || itemCode == CODE_DRIED_WOOD_EAR) && itemCount > 0) {
			itemCode = CODE_SLICED_WOOD_EAR;
			itemCount = 2;
			sync();
			return List.of();
		}
		if ((itemCode == CODE_COOKED_GLASS_NOODLES || itemCode == CODE_DRY_GLASS_NOODLES) && itemCount > 0) {
			itemCode = CODE_CHOPPED_GLASS_NOODLES;
			itemCount = 2;
			sync();
			return List.of();
		}
		if (itemCode == CODE_CUCUMBER && itemCount > 0) {
			itemCode = CODE_SLICED_CUCUMBER;
			itemCount = 3;
			sync();
			return List.of();
		}
		if (itemCode == CODE_TOMATO && itemCount > 0) {
			itemCode = CODE_SLICED_TOMATO;
			itemCount = 3;
			sync();
			return List.of();
		}
		if (itemCode == CODE_GARLIC && itemCount > 0) {
			itemCode = CODE_MINCED_GARLIC;
			itemCount = 2;
			sync();
			return List.of();
		}
		if (itemCode == CODE_LEAN_PORK && itemCount > 0) {
			itemCode = CODE_MINCED_PORK;
			itemCount = 2;
			sync();
			return List.of();
		}
		if (itemCode == CODE_PEANUT && itemCount > 0) {
			itemCode = CODE_PEANUT_KERNEL;
			itemCount = 2;
			sync();
			return List.of();
		}
		if ((itemCode == CODE_COCONUT || itemCode == CODE_MEDIUM_COCONUT) && itemCount > 0) {
			itemCode = CODE_HALVED_COCONUT;
			itemCount = 2;
			sync();
			return List.of();
		}
		if (itemCode == CODE_GREEN_COCONUT && itemCount > 0) {
			itemCode = CODE_HALVED_COCONUT;
			itemCount = 1;
			sync();
			return List.of();
		}
		if (itemCode == CODE_BANH_TET && itemCount > 0) {
			itemCode = CODE_BANH_TET_SLICE;
			itemCount = 10;
			sync();
			return List.of();
		}
		if (itemCode == CODE_BANH_CHUNG && itemCount > 0) {
			itemCode = CODE_BANH_CHUNG_PIECE;
			itemCount = 8;
			sync();
			return List.of();
		}
		if (itemCode == CODE_PORKCHOP && itemCount > 0) {
			itemCode = CODE_EMPTY;
			itemCount = 0;
			sync();
			return List.of(
					new ItemStack(SpiceFeature.LEAN_PORK, 1),
					new ItemStack(SpiceFeature.PORK_FAT, 1),
					new ItemStack(SpiceFeature.PORK_SKIN, 1)
			);
		}
		return List.of();
	}

	public boolean tryBrushCorn() {
		if (itemCode == CODE_ROASTED_CORN && itemCount > 0) {
			itemCode = CODE_SCALLION_CORN;
			itemCount = 1;
			sync();
			return true;
		}
		return false;
	}

	public ItemStack takeItem() {
		ItemStack out = getDisplayStack();
		itemCode = CODE_EMPTY;
		itemCount = 0;
		sync();
		return out;
	}

	public ItemStack getDisplayStack() {
		if (itemCode == CODE_SCALLION && itemCount > 0) {
			return new ItemStack(SpiceFeature.SCALLION, itemCount);
		}
		if (itemCode == CODE_CHOPPED_SCALLION && itemCount > 0) {
			return new ItemStack(SpiceFeature.CHOPPED_SCALLION, itemCount);
		}
		if (itemCode == CODE_PORKCHOP && itemCount > 0) {
			return new ItemStack(Items.PORKCHOP, itemCount);
		}
		if (itemCode == CODE_ROASTED_CORN && itemCount > 0) {
			return new ItemStack(SpiceFeature.ROASTED_CORN, itemCount);
		}
		if (itemCode == CODE_SCALLION_CORN && itemCount > 0) {
			return new ItemStack(SpiceFeature.SCALLION_OIL_ROASTED_CORN, itemCount);
		}
		if (itemCode == CODE_BOILED_PORK_SKIN && itemCount > 0) {
			return new ItemStack(SpiceFeature.BOILED_PORK_SKIN, itemCount);
		}
		if (itemCode == CODE_SHREDDED_PORK_SKIN && itemCount > 0) {
			return new ItemStack(SpiceFeature.SHREDDED_PORK_SKIN, itemCount);
		}
		if (itemCode == CODE_WOOD_EAR && itemCount > 0) {
			return new ItemStack(SpiceFeature.WOOD_EAR_MUSHROOM, itemCount);
		}
		if (itemCode == CODE_DRIED_WOOD_EAR && itemCount > 0) {
			return new ItemStack(SpiceFeature.DRIED_WOOD_EAR_MUSHROOM, itemCount);
		}
		if (itemCode == CODE_SLICED_WOOD_EAR && itemCount > 0) {
			return new ItemStack(SpiceFeature.SLICED_WOOD_EAR_MUSHROOM, itemCount);
		}
		if (itemCode == CODE_COOKED_GLASS_NOODLES && itemCount > 0) {
			return new ItemStack(SpiceFeature.COOKED_GLASS_NOODLES, itemCount);
		}
		if (itemCode == CODE_DRY_GLASS_NOODLES && itemCount > 0) {
			return new ItemStack(SpiceFeature.GLASS_NOODLES, itemCount);
		}
		if (itemCode == CODE_CHOPPED_GLASS_NOODLES && itemCount > 0) {
			return new ItemStack(SpiceFeature.CHOPPED_GLASS_NOODLES, itemCount);
		}
		if (itemCode == CODE_CUCUMBER && itemCount > 0) {
			return new ItemStack(SpiceFeature.CUCUMBER, itemCount);
		}
		if (itemCode == CODE_SLICED_CUCUMBER && itemCount > 0) {
			return new ItemStack(SpiceFeature.SLICED_CUCUMBER, itemCount);
		}
		if (itemCode == CODE_TOMATO && itemCount > 0) {
			return new ItemStack(SpiceFeature.TOMATO, itemCount);
		}
		if (itemCode == CODE_SLICED_TOMATO && itemCount > 0) {
			return new ItemStack(SpiceFeature.SLICED_TOMATO, itemCount);
		}
		if (itemCode == CODE_GARLIC && itemCount > 0) {
			return new ItemStack(SpiceFeature.GARLIC, itemCount);
		}
		if (itemCode == CODE_MINCED_GARLIC && itemCount > 0) {
			return new ItemStack(SpiceFeature.MINCED_GARLIC, itemCount);
		}
		if (itemCode == CODE_LEAN_PORK && itemCount > 0) {
			return new ItemStack(SpiceFeature.LEAN_PORK, itemCount);
		}
		if (itemCode == CODE_MINCED_PORK && itemCount > 0) {
			return new ItemStack(SpiceFeature.MINCED_PORK, itemCount);
		}
		if (itemCode == CODE_PEANUT && itemCount > 0) {
			return new ItemStack(SpiceFeature.PEANUT, itemCount);
		}
		if (itemCode == CODE_PEANUT_KERNEL && itemCount > 0) {
			return new ItemStack(SpiceFeature.PEANUT_KERNEL, itemCount);
		}
		if (itemCode == CODE_COCONUT && itemCount > 0) {
			return new ItemStack(SpiceFeature.COCONUT, itemCount);
		}
		if (itemCode == CODE_HALVED_COCONUT && itemCount > 0) {
			return new ItemStack(SpiceFeature.HALVED_COCONUT, itemCount);
		}
		if (itemCode == CODE_GREEN_COCONUT && itemCount > 0) {
			return new ItemStack(SpiceFeature.GREEN_COCONUT, itemCount);
		}
		if (itemCode == CODE_MEDIUM_COCONUT && itemCount > 0) {
			return new ItemStack(SpiceFeature.MEDIUM_COCONUT, itemCount);
		}
		if (itemCode == CODE_BANH_TET && itemCount > 0) {
			return new ItemStack(SpiceFeature.BANH_TET, itemCount);
		}
		if (itemCode == CODE_BANH_TET_SLICE && itemCount > 0) {
			return new ItemStack(SpiceFeature.BANH_TET_SLICE, itemCount);
		}
		if (itemCode == CODE_BANH_CHUNG && itemCount > 0) {
			return new ItemStack(SpiceFeature.BANH_CHUNG, itemCount);
		}
		if (itemCode == CODE_BANH_CHUNG_PIECE && itemCount > 0) {
			return new ItemStack(SpiceFeature.BANH_CHUNG_PIECE, itemCount);
		}
		return ItemStack.EMPTY;
	}

	private void sync() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		itemCode = input.getIntOr("BoardItemCode", CODE_EMPTY);
		itemCount = input.getIntOr("BoardItemCount", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("BoardItemCode", itemCode);
		output.putInt("BoardItemCount", itemCount);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		itemCode = ModRegistry.getInt(tag, "BoardItemCode", CODE_EMPTY);
		itemCount = ModRegistry.getInt(tag, "BoardItemCount", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("BoardItemCode", itemCode);
		tag.putInt("BoardItemCount", itemCount);
	}
	*///?}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
