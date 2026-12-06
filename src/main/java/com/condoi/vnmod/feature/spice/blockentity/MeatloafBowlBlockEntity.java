package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.MeatloafBowlBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

import java.util.ArrayList;
import java.util.List;

public class MeatloafBowlBlockEntity extends BlockEntity {
	public static final int FLAG_PORK = 1;
	public static final int FLAG_WOOD_EAR = 2;
	public static final int FLAG_NOODLES = 4;
	public static final int FLAG_SCALLION = 8;
	public static final int FLAG_EGG = 16;
	public static final int ALL_FLAGS = 31;

	private int flags = 0;
	private boolean mixed = false;

	public MeatloafBowlBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.MEATLOAF_BOWL_BE, pos, state);
	}

	public boolean isEmpty() {
		return flags == 0 && !mixed;
	}

	public boolean isComplete() {
		return flags == ALL_FLAGS;
	}

	public int getIngredientCount() {
		return Integer.bitCount(flags);
	}

	private static int bitFor(ItemStack stack) {
		if (stack.is(SpiceFeature.MINCED_PORK)) return FLAG_PORK;
		if (stack.is(SpiceFeature.SLICED_WOOD_EAR_MUSHROOM)) return FLAG_WOOD_EAR;
		if (stack.is(SpiceFeature.CHOPPED_GLASS_NOODLES)) return FLAG_NOODLES;
		if (stack.is(SpiceFeature.CHOPPED_SCALLION)) return FLAG_SCALLION;
		if (stack.is(Items.EGG)) return FLAG_EGG;
		return 0;
	}

	public boolean canAccept(ItemStack stack) {
		if (mixed) return false;
		int bit = bitFor(stack);
		return bit != 0 && (flags & bit) == 0;
	}

	public boolean tryAddIngredient(ItemStack stack, boolean consume) {
		int bit = bitFor(stack);
		if (mixed || bit == 0 || (flags & bit) != 0) return false;
		flags |= bit;
		if (consume) stack.shrink(1);
		syncState();
		return true;
	}

	public void markMixed() {
		this.mixed = true;
		syncState();
	}

	public void clearAll() {
		this.flags = 0;
		this.mixed = false;
		syncState();
	}

	public List<ItemStack> drainIngredients() {
		List<ItemStack> out = new ArrayList<>();
		if (mixed) {
			out.add(new ItemStack(SpiceFeature.RAW_EGG_MEATLOAF, 2));
		} else {
			if ((flags & FLAG_PORK) != 0) out.add(new ItemStack(SpiceFeature.MINCED_PORK));
			if ((flags & FLAG_WOOD_EAR) != 0) out.add(new ItemStack(SpiceFeature.SLICED_WOOD_EAR_MUSHROOM));
			if ((flags & FLAG_NOODLES) != 0) out.add(new ItemStack(SpiceFeature.CHOPPED_GLASS_NOODLES));
			if ((flags & FLAG_SCALLION) != 0) out.add(new ItemStack(SpiceFeature.CHOPPED_SCALLION));
			if ((flags & FLAG_EGG) != 0) out.add(new ItemStack(Items.EGG));
		}
		clearAll();
		return out;
	}

	public String getMissingText() {
		List<String> miss = new ArrayList<>();
		if ((flags & FLAG_PORK) == 0) miss.add("Thịt Nạc Băm");
		if ((flags & FLAG_WOOD_EAR) == 0) miss.add("Nấm Mèo Thái Sợi");
		if ((flags & FLAG_NOODLES) == 0) miss.add("Miến Dong Cắt Khúc");
		if ((flags & FLAG_SCALLION) == 0) miss.add("Hành Lá Cắt Nhỏ");
		if ((flags & FLAG_EGG) == 0) miss.add("Trứng Gà");
		return String.join(", ", miss);
	}

	private void syncState() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(MeatloafBowlBlock.FILL) && st.hasProperty(MeatloafBowlBlock.MIXED)) {
				BlockState next = st.setValue(MeatloafBowlBlock.FILL, getIngredientCount())
						.setValue(MeatloafBowlBlock.MIXED, mixed);
				if (next != st) {
					level.setBlock(worldPosition, next, Block.UPDATE_ALL);
				}
			}
		}
	}

	//? if >=1.21.5 {
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null && !level.isClientSide() && !isEmpty()) {
			for (ItemStack drop : drainIngredients()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, drop);
			}
		}
		super.preRemoveSideEffects(pos, state);
	}
	//?}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		flags = input.getIntOr("BowlFlags", 0);
		mixed = input.getBooleanOr("BowlMixed", false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("BowlFlags", flags);
		output.putBoolean("BowlMixed", mixed);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		flags = ModRegistry.getInt(tag, "BowlFlags", 0);
		mixed = ModRegistry.getBool(tag, "BowlMixed", false);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("BowlFlags", flags);
		tag.putBoolean("BowlMixed", mixed);
	}
	*///?}
}
