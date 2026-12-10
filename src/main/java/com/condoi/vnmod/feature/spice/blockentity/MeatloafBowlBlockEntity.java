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

/**
 * Tô Inox (Stainless Steel Mixing & Marinating Bowl):
 * - Mode 1 (Chả Trứng): Thịt Nạc Băm + Nấm Mèo Thái Sợi + Miến Dong Cắt Khúc + Hành Lá Cắt Nhỏ + Trứng Gà -> 2x Chả Trứng Sống
 * - Mode 2 (Ướp Thịt Trâu): Thịt Trâu Sống + Ớt + Tỏi + Gừng + Muối (hoặc Muối Ớt thay cho Ớt+Muối) -> 2x Thịt Trâu Ướp
 */
public class MeatloafBowlBlockEntity extends BlockEntity {
	public static final int MODE_NONE = 0;
	public static final int MODE_MEATLOAF = 1;
	public static final int MODE_BUFFALO_MARINADE = 2;

	// Mode 1 flags (Chả Trứng)
	public static final int FLAG_PORK = 1;
	public static final int FLAG_WOOD_EAR = 2;
	public static final int FLAG_NOODLES = 4;
	public static final int FLAG_SCALLION = 8;
	public static final int FLAG_EGG = 16;

	// Mode 2 flags (Ướp Thịt Trâu)
	public static final int FLAG_BUFFALO = 1;
	public static final int FLAG_CHILI = 2;
	public static final int FLAG_GARLIC = 4;
	public static final int FLAG_GINGER = 8;
	public static final int FLAG_SALT = 16;

	public static final int ALL_FLAGS = 31;

	private int mode = MODE_NONE;
	private int flags = 0;
	private boolean mixed = false;

	public MeatloafBowlBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.MEATLOAF_BOWL_BE, pos, state);
	}

	public int getMode() {
		return mode;
	}

	public boolean isEmpty() {
		return flags == 0 && !mixed;
	}

	public boolean isComplete() {
		return mode != MODE_NONE && flags == ALL_FLAGS;
	}

	public int getIngredientCount() {
		return Math.min(5, Integer.bitCount(flags));
	}

	private static int meatloafBitFor(ItemStack stack) {
		if (stack.is(SpiceFeature.MINCED_PORK)) return FLAG_PORK;
		if (stack.is(SpiceFeature.SLICED_WOOD_EAR_MUSHROOM)) return FLAG_WOOD_EAR;
		if (stack.is(SpiceFeature.CHOPPED_GLASS_NOODLES)) return FLAG_NOODLES;
		if (stack.is(SpiceFeature.CHOPPED_SCALLION)) return FLAG_SCALLION;
		if (stack.is(Items.EGG)) return FLAG_EGG;
		return 0;
	}

	private static int buffaloBitFor(ItemStack stack) {
		if (stack.is(SpiceFeature.RAW_BUFFALO_MEAT)) return FLAG_BUFFALO;
		if (stack.is(SpiceFeature.CHILI_PEPPER)) return FLAG_CHILI;
		if (stack.is(SpiceFeature.GARLIC)) return FLAG_GARLIC;
		if (stack.is(SpiceFeature.GINGER)) return FLAG_GINGER;
		if (stack.is(SpiceFeature.SALT)) return FLAG_SALT;
		if (stack.is(SpiceFeature.CHILI_SALT)) return FLAG_CHILI | FLAG_SALT;
		return 0;
	}

	public boolean canAccept(ItemStack stack) {
		if (mixed || stack.isEmpty()) return false;
		if (mode == MODE_NONE) {
			return meatloafBitFor(stack) != 0 || buffaloBitFor(stack) != 0;
		}
		if (mode == MODE_MEATLOAF) {
			int bit = meatloafBitFor(stack);
			return bit != 0 && (flags & bit) == 0;
		}
		if (mode == MODE_BUFFALO_MARINADE) {
			int bit = buffaloBitFor(stack);
			return bit != 0 && (flags & bit) != bit;
		}
		return false;
	}

	public boolean tryAddIngredient(ItemStack stack, boolean consume) {
		if (mixed || stack.isEmpty()) return false;
		int targetMode = mode;
		int bit;
		if (targetMode == MODE_NONE) {
			int mBit = meatloafBitFor(stack);
			int bBit = buffaloBitFor(stack);
			if (mBit != 0) {
				targetMode = MODE_MEATLOAF;
				bit = mBit;
			} else if (bBit != 0) {
				targetMode = MODE_BUFFALO_MARINADE;
				bit = bBit;
			} else {
				return false;
			}
		} else if (targetMode == MODE_MEATLOAF) {
			bit = meatloafBitFor(stack);
			if (bit == 0 || (flags & bit) != 0) return false;
		} else {
			bit = buffaloBitFor(stack);
			if (bit == 0 || (flags & bit) == bit) return false;
		}

		this.mode = targetMode;
		this.flags |= bit;
		if (consume) stack.shrink(1);
		syncState();
		return true;
	}

	public void markMixed() {
		this.mixed = true;
		syncState();
	}

	public ItemStack collectOutput() {
		ItemStack out = (mode == MODE_BUFFALO_MARINADE)
				? new ItemStack(SpiceFeature.MARINATED_BUFFALO_MEAT, 2)
				: new ItemStack(SpiceFeature.RAW_EGG_MEATLOAF, 2);
		clearAll();
		return out;
	}

	public void clearAll() {
		this.mode = MODE_NONE;
		this.flags = 0;
		this.mixed = false;
		syncState();
	}

	public List<ItemStack> drainIngredients() {
		List<ItemStack> out = new ArrayList<>();
		if (mixed) {
			out.add(mode == MODE_BUFFALO_MARINADE
					? new ItemStack(SpiceFeature.MARINATED_BUFFALO_MEAT, 2)
					: new ItemStack(SpiceFeature.RAW_EGG_MEATLOAF, 2));
		} else if (mode == MODE_BUFFALO_MARINADE) {
			if ((flags & FLAG_BUFFALO) != 0) out.add(new ItemStack(SpiceFeature.RAW_BUFFALO_MEAT));
			if ((flags & FLAG_CHILI) != 0) out.add(new ItemStack(SpiceFeature.CHILI_PEPPER));
			if ((flags & FLAG_GARLIC) != 0) out.add(new ItemStack(SpiceFeature.GARLIC));
			if ((flags & FLAG_GINGER) != 0) out.add(new ItemStack(SpiceFeature.GINGER));
			if ((flags & FLAG_SALT) != 0) out.add(new ItemStack(SpiceFeature.SALT));
		} else if (mode == MODE_MEATLOAF) {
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
		if (mode == MODE_BUFFALO_MARINADE) {
			if ((flags & FLAG_BUFFALO) == 0) miss.add("Thịt Trâu Sống");
			if ((flags & FLAG_CHILI) == 0) miss.add("Ớt");
			if ((flags & FLAG_GARLIC) == 0) miss.add("Tỏi");
			if ((flags & FLAG_GINGER) == 0) miss.add("Gừng");
			if ((flags & FLAG_SALT) == 0) miss.add("Muối");
		} else {
			if ((flags & FLAG_PORK) == 0) miss.add("Thịt Nạc Băm");
			if ((flags & FLAG_WOOD_EAR) == 0) miss.add("Nấm Mèo Thái Sợi");
			if ((flags & FLAG_NOODLES) == 0) miss.add("Miến Dong Cắt Khúc");
			if ((flags & FLAG_SCALLION) == 0) miss.add("Hành Lá Cắt Nhỏ");
			if ((flags & FLAG_EGG) == 0) miss.add("Trứng Gà");
		}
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
		mode = input.getIntOr("BowlMode", MODE_NONE);
		flags = input.getIntOr("BowlFlags", 0);
		mixed = input.getBooleanOr("BowlMixed", false);
		if (mode == MODE_NONE && flags != 0) mode = MODE_MEATLOAF;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("BowlMode", mode);
		output.putInt("BowlFlags", flags);
		output.putBoolean("BowlMixed", mixed);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		mode = ModRegistry.getInt(tag, "BowlMode", MODE_NONE);
		flags = ModRegistry.getInt(tag, "BowlFlags", 0);
		mixed = ModRegistry.getBool(tag, "BowlMixed", false);
		if (mode == MODE_NONE && flags != 0) mode = MODE_MEATLOAF;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("BowlMode", mode);
		tag.putInt("BowlFlags", flags);
		tag.putBoolean("BowlMixed", mixed);
	}
	*///?}
}
