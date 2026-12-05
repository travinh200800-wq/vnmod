package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.RiceMortarBlock;
import com.condoi.vnmod.feature.spice.block.RiceMortarBlock.MortarContent;
import com.condoi.vnmod.feature.spice.item.RoastedRiceItem;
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
 * Traditional Vietnamese Rice Mortar BlockEntity (Cối Giã Gạo):
 * - Holds up to 16 units per batch (Rice Seeds = 1 unit, Ripe Rice Panicle = 3 units).
 * - Pound 4 times with Wooden Pestle: Paddy -> Brown Rice (Gạo Lứt).
 * - Pound 4 more times: Brown Rice -> White Rice (Gạo Trắng).
 */
public class RiceMortarBlockEntity extends BlockEntity {
	public static final int MAX_BATCH = 16;
	public static final int POUNDS_PER_STAGE = 4;

	private int count = 0;
	private int pounds = 0;

	public RiceMortarBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.RICE_MORTAR_BE, pos, state);
	}

	public int getCount() {
		return count;
	}

	public int getPounds() {
		return pounds;
	}

	public boolean isEmpty() {
		return count <= 0;
	}

	public MortarContent getContent() {
		BlockState st = getBlockState();
		return st.hasProperty(RiceMortarBlock.CONTENT) ? st.getValue(RiceMortarBlock.CONTENT) : MortarContent.EMPTY;
	}

	public boolean tryAddInput(ItemStack stack, boolean consume) {
		MortarContent cur = getContent();
		int addUnits = 0;
		MortarContent target = null;
		if (stack.is(SpiceFeature.RICE_SEEDS)) {
			addUnits = 1;
			target = MortarContent.PADDY;
		} else if (stack.is(SpiceFeature.RICE_PANICLE)) {
			addUnits = 3;
			target = MortarContent.PADDY;
		} else if (stack.is(SpiceFeature.BROWN_RICE)) {
			addUnits = 1;
			target = MortarContent.BROWN_RICE;
		} else if (RoastedRiceItem.isCooled(stack)) {
			addUnits = 1;
			target = MortarContent.ROASTED_RICE;
		} else if (stack.is(SpiceFeature.BLACK_PEPPER) || stack.is(SpiceFeature.PINK_PEPPERCORN)) {
			addUnits = 1;
			target = MortarContent.PEPPER;
		} else if (stack.is(SpiceFeature.COARSE_SALT)) {
			addUnits = 1;
			target = MortarContent.COARSE_SALT;
		} else if (stack.is(SpiceFeature.SOYBEAN)) {
			addUnits = 1;
			target = MortarContent.SOYBEAN;
		}
		if (target == null) return false;
		if (cur != MortarContent.EMPTY && cur != target) return false;
		if (count >= MAX_BATCH) return false;

		int room = MAX_BATCH - count;
		int canAdd = Math.min(room, addUnits);
		if (canAdd <= 0) return false;
		count += canAdd;
		pounds = 0;
		if (consume) stack.shrink(1);
		updateBlockContent(target);
		return true;
	}

	/**
	 * Pounds once with Wooden Pestle. Returns 1 if upgraded Paddy->Brown Rice,
	 * 2 if upgraded Brown Rice->White Rice, 0 if still pounding, -1 if cannot pound.
	 */
	public int poundOnce() {
		MortarContent cur = getContent();
		if (count <= 0 || (cur != MortarContent.PADDY && cur != MortarContent.BROWN_RICE && cur != MortarContent.ROASTED_RICE && cur != MortarContent.PEPPER && cur != MortarContent.COARSE_SALT && cur != MortarContent.SOYBEAN)) {
			return -1;
		}
		pounds++;
		if (pounds >= POUNDS_PER_STAGE) {
			pounds = 0;
			if (cur == MortarContent.PADDY) {
				updateBlockContent(MortarContent.BROWN_RICE);
				return 1;
			} else if (cur == MortarContent.BROWN_RICE) {
				updateBlockContent(MortarContent.WHITE_RICE);
				return 2;
			} else if (cur == MortarContent.ROASTED_RICE) {
				count = count * 8;
				updateBlockContent(MortarContent.THINH);
				return 3;
			} else if (cur == MortarContent.PEPPER) {
				count = Math.min(64, count * 2);
				updateBlockContent(MortarContent.GROUND_PEPPER);
				return 4;
			} else if (cur == MortarContent.COARSE_SALT) {
				count = Math.min(64, count * 2);
				updateBlockContent(MortarContent.SALT);
				return 5;
			} else {
				updateBlockContent(MortarContent.GROUND_SOYBEAN);
				return 6;
			}
		}
		setChanged();
		return 0;
	}

	public ItemStack takeAll() {
		if (count <= 0) return ItemStack.EMPTY;
		MortarContent cur = getContent();
		int take = Math.min(64, count);
		ItemStack out = switch (cur) {
			case PADDY -> new ItemStack(SpiceFeature.RICE_SEEDS, take);
			case BROWN_RICE -> new ItemStack(SpiceFeature.BROWN_RICE, take);
			case WHITE_RICE -> new ItemStack(SpiceFeature.WHITE_RICE, take);
			case ROASTED_RICE -> RoastedRiceItem.createCooled(take);
			case THINH -> new ItemStack(SpiceFeature.ROASTED_RICE_POWDER, take);
			case PEPPER -> new ItemStack(SpiceFeature.BLACK_PEPPER, take);
			case GROUND_PEPPER -> new ItemStack(SpiceFeature.GROUND_PEPPER, take);
			case COARSE_SALT -> new ItemStack(SpiceFeature.COARSE_SALT, take);
			case SALT -> new ItemStack(SpiceFeature.SALT, take);
			case SOYBEAN -> new ItemStack(SpiceFeature.SOYBEAN, take);
			case GROUND_SOYBEAN -> new ItemStack(SpiceFeature.GROUND_SOYBEAN, take);
			case EMPTY -> ItemStack.EMPTY;
		};
		count -= take;
		if (count <= 0) {
			count = 0;
			pounds = 0;
			updateBlockContent(MortarContent.EMPTY);
		} else {
			setChanged();
		}
		return out;
	}

	private void updateBlockContent(MortarContent next) {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(RiceMortarBlock.CONTENT) && st.getValue(RiceMortarBlock.CONTENT) != next) {
				level.setBlock(worldPosition, st.setValue(RiceMortarBlock.CONTENT, next), Block.UPDATE_ALL);
			}
		}
	}

	//? if >=1.21.5 {
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null && !level.isClientSide() && count > 0) {
			ItemStack drop = takeAll();
			if (!drop.isEmpty()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
			}
		}
		super.preRemoveSideEffects(pos, state);
	}
	//?}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		count = input.getIntOr("MortarCount", 0);
		pounds = input.getIntOr("MortarPounds", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("MortarCount", count);
		output.putInt("MortarPounds", pounds);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		count = ModRegistry.getInt(tag, "MortarCount", 0);
		pounds = ModRegistry.getInt(tag, "MortarPounds", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("MortarCount", count);
		tag.putInt("MortarPounds", pounds);
	}
	*///?}
}
