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
import net.minecraft.world.item.Items;
import java.util.ArrayList;
import java.util.List;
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
	// Bitmask for Muối Ớt Tôm: 1=Muối, 2=Ớt, 4=Đường, 8=Bột Ngọt (Tôm Khô is base)
	private int mixFlags = 0;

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

	private static boolean isAnyChili(ItemStack stack) {
		return stack.is(SpiceFeature.CHILI_PEPPER) || stack.is(SpiceFeature.GROUND_CHILI);
	}

	public boolean isShrimpSaltReadyToPound() {
		return mixFlags == 15;
	}

	public String getMissingShrimpSaltText() {
		List<String> miss = new ArrayList<>();
		if ((mixFlags & 1) == 0) miss.add("Muối");
		if ((mixFlags & 2) == 0) miss.add("Ớt");
		if ((mixFlags & 4) == 0) miss.add("Đường");
		if ((mixFlags & 8) == 0) miss.add("Bột Ngọt");
		return String.join(", ", miss);
	}

	public boolean canAcceptSpiceSaltMix(ItemStack stack) {
		MortarContent cur = getContent();
		if (cur == MortarContent.EMPTY) {
			return stack.is(SpiceFeature.DRIED_SHRIMP);
		}
		if (cur == MortarContent.SALT && isAnyChili(stack)) return true;
		if (cur == MortarContent.FRESH_CHILI && stack.is(SpiceFeature.SALT)) return true;
		if (cur == MortarContent.CHILI_SALT_MIX && stack.is(SpiceFeature.DRIED_SHRIMP)) return true;
		if (cur == MortarContent.SHRIMP_SALT_MIX) {
			if (stack.is(SpiceFeature.SALT) && (mixFlags & 1) == 0) return true;
			if (isAnyChili(stack) && (mixFlags & 2) == 0) return true;
			if (stack.is(Items.SUGAR) && (mixFlags & 4) == 0) return true;
			if (stack.is(SpiceFeature.MSG) && (mixFlags & 8) == 0) return true;
		}
		return false;
	}

	public boolean tryAddSpiceSaltMix(ItemStack stack, boolean consume) {
		MortarContent cur = getContent();
		if (cur == MortarContent.EMPTY && stack.is(SpiceFeature.DRIED_SHRIMP)) {
			count = 1;
			pounds = 0;
			mixFlags = 0;
			if (consume) stack.shrink(1);
			updateBlockContent(MortarContent.SHRIMP_SALT_MIX);
			return true;
		}
		if ((cur == MortarContent.SALT && isAnyChili(stack))
				|| (cur == MortarContent.FRESH_CHILI && stack.is(SpiceFeature.SALT))) {
			count = Math.max(1, count);
			pounds = 0;
			mixFlags = 3; // Salt + Chili
			if (consume) stack.shrink(1);
			updateBlockContent(MortarContent.CHILI_SALT_MIX);
			return true;
		}
		if (cur == MortarContent.CHILI_SALT_MIX && stack.is(SpiceFeature.DRIED_SHRIMP)) {
			count = 1;
			pounds = 0;
			mixFlags = 3; // Already has Salt + Chili!
			if (consume) stack.shrink(1);
			updateBlockContent(MortarContent.SHRIMP_SALT_MIX);
			return true;
		}
		if (cur == MortarContent.SHRIMP_SALT_MIX) {
			int bit = 0;
			if (stack.is(SpiceFeature.SALT)) bit = 1;
			else if (isAnyChili(stack)) bit = 2;
			else if (stack.is(Items.SUGAR)) bit = 4;
			else if (stack.is(SpiceFeature.MSG)) bit = 8;
			if (bit == 0 || (mixFlags & bit) != 0) return false;
			mixFlags |= bit;
			if (consume) stack.shrink(1);
			setChanged();
			return true;
		}
		return false;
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
		} else if (stack.is(SpiceFeature.GLUTINOUS_RICE_SEEDS)) {
			addUnits = 1;
			target = MortarContent.GLUTINOUS_PADDY;
		} else if (stack.is(SpiceFeature.GLUTINOUS_RICE_PANICLE)) {
			addUnits = 3;
			target = MortarContent.GLUTINOUS_PADDY;
		} else if (stack.is(SpiceFeature.BROWN_RICE)) {
			addUnits = 1;
			target = MortarContent.BROWN_RICE;
		} else if (stack.is(SpiceFeature.WHITE_RICE)) {
			addUnits = 1;
			target = MortarContent.WHITE_RICE;
		} else if (stack.is(SpiceFeature.BROKEN_RICE)) {
			addUnits = 1;
			target = MortarContent.BROKEN_RICE;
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
		} else if (stack.is(SpiceFeature.DRIED_CHILI)) {
			addUnits = 1;
			target = MortarContent.DRIED_CHILI;
		} else if (stack.is(SpiceFeature.CHILI_PEPPER)) {
			addUnits = 1;
			target = MortarContent.FRESH_CHILI;
		} else if (stack.is(SpiceFeature.SALT)) {
			addUnits = 1;
			target = MortarContent.SALT;
		} else if (stack.is(SpiceFeature.PEANUT)) {
			addUnits = 1;
			target = MortarContent.PEANUT_SHELL;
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
		if (count <= 0 || (cur != MortarContent.PADDY && cur != MortarContent.BROWN_RICE && cur != MortarContent.WHITE_RICE && cur != MortarContent.BROKEN_RICE && cur != MortarContent.ROASTED_RICE && cur != MortarContent.PEPPER && cur != MortarContent.COARSE_SALT && cur != MortarContent.SOYBEAN && cur != MortarContent.DRIED_CHILI && cur != MortarContent.FRESH_CHILI && cur != MortarContent.CHILI_SALT_MIX && cur != MortarContent.SHRIMP_SALT_MIX && cur != MortarContent.PEANUT_SHELL && cur != MortarContent.GLUTINOUS_PADDY)) {
			return -1;
		}
		if (cur == MortarContent.SHRIMP_SALT_MIX && !isShrimpSaltReadyToPound()) {
			return -2;
		}
		pounds++;
		// Cracking White Rice into Broken Rice (Gạo Tấm) takes just 1 pound!
		if (cur == MortarContent.WHITE_RICE) {
			pounds = 0;
			updateBlockContent(MortarContent.BROKEN_RICE);
			return 7;
		}
		if (cur == MortarContent.PEANUT_SHELL) {
			pounds = 0;
			count = Math.min(64, count * 2);
			updateBlockContent(MortarContent.PEANUT_KERNEL);
			return 13;
		}
		if (pounds >= POUNDS_PER_STAGE) {
			pounds = 0;
			if (cur == MortarContent.PADDY) {
				updateBlockContent(MortarContent.BROWN_RICE);
				return 1;
			} else if (cur == MortarContent.GLUTINOUS_PADDY) {
				updateBlockContent(MortarContent.GLUTINOUS_RICE);
				return 2;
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
			} else if (cur == MortarContent.BROKEN_RICE) {
				updateBlockContent(MortarContent.RICE_FLOUR);
				return 8;
			} else if (cur == MortarContent.DRIED_CHILI) {
				count = Math.min(64, count * 2);
				updateBlockContent(MortarContent.CHILI_POWDER);
				return 9;
			} else if (cur == MortarContent.FRESH_CHILI) {
				count = Math.min(64, count * 2);
				updateBlockContent(MortarContent.GROUND_CHILI);
				return 10;
			} else if (cur == MortarContent.CHILI_SALT_MIX) {
				count = Math.min(64, count * 2);
				mixFlags = 0;
				updateBlockContent(MortarContent.CHILI_SALT);
				return 11;
			} else if (cur == MortarContent.SHRIMP_SALT_MIX) {
				count = 4;
				mixFlags = 0;
				updateBlockContent(MortarContent.RAW_SHRIMP_CHILI_SALT);
				return 12;
			} else {
				updateBlockContent(MortarContent.GROUND_SOYBEAN);
				return 6;
			}
		}
		setChanged();
		return 0;
	}

	public List<ItemStack> takeAllItems() {
		if (count <= 0) return List.of();
		MortarContent cur = getContent();
		if (cur == MortarContent.CHILI_SALT_MIX) {
			List<ItemStack> out = new ArrayList<>();
			out.add(new ItemStack(SpiceFeature.SALT, Math.max(1, count)));
			out.add(new ItemStack(SpiceFeature.CHILI_PEPPER, 1));
			count = 0;
			pounds = 0;
			mixFlags = 0;
			updateBlockContent(MortarContent.EMPTY);
			return out;
		}
		if (cur == MortarContent.SHRIMP_SALT_MIX) {
			List<ItemStack> out = new ArrayList<>();
			out.add(new ItemStack(SpiceFeature.DRIED_SHRIMP, Math.max(1, count)));
			if ((mixFlags & 1) != 0) out.add(new ItemStack(SpiceFeature.SALT, 1));
			if ((mixFlags & 2) != 0) out.add(new ItemStack(SpiceFeature.CHILI_PEPPER, 1));
			if ((mixFlags & 4) != 0) out.add(new ItemStack(Items.SUGAR, 1));
			if ((mixFlags & 8) != 0) out.add(new ItemStack(SpiceFeature.MSG, 1));
			count = 0;
			pounds = 0;
			mixFlags = 0;
			updateBlockContent(MortarContent.EMPTY);
			return out;
		}
		ItemStack single = takeAll();
		return single.isEmpty() ? List.of() : List.of(single);
	}

	public ItemStack takeAll() {
		if (count <= 0) return ItemStack.EMPTY;
		MortarContent cur = getContent();
		int take = Math.min(64, count);
		ItemStack out = switch (cur) {
			case PADDY -> new ItemStack(SpiceFeature.RICE_SEEDS, take);
			case BROWN_RICE -> new ItemStack(SpiceFeature.BROWN_RICE, take);
			case WHITE_RICE -> new ItemStack(SpiceFeature.WHITE_RICE, take);
			case GLUTINOUS_PADDY -> new ItemStack(SpiceFeature.GLUTINOUS_RICE_SEEDS, take);
			case GLUTINOUS_RICE -> new ItemStack(SpiceFeature.GLUTINOUS_RICE, take);
			case BROKEN_RICE -> new ItemStack(SpiceFeature.BROKEN_RICE, take);
			case RICE_FLOUR -> new ItemStack(SpiceFeature.RICE_FLOUR, take);
			case ROASTED_RICE -> RoastedRiceItem.createCooled(take);
			case THINH -> new ItemStack(SpiceFeature.ROASTED_RICE_POWDER, take);
			case PEPPER -> new ItemStack(SpiceFeature.BLACK_PEPPER, take);
			case GROUND_PEPPER -> new ItemStack(SpiceFeature.GROUND_PEPPER, take);
			case COARSE_SALT -> new ItemStack(SpiceFeature.COARSE_SALT, take);
			case SALT -> new ItemStack(SpiceFeature.SALT, take);
			case SOYBEAN -> new ItemStack(SpiceFeature.SOYBEAN, take);
			case GROUND_SOYBEAN -> new ItemStack(SpiceFeature.GROUND_SOYBEAN, take);
			case DRIED_CHILI -> new ItemStack(SpiceFeature.DRIED_CHILI, take);
			case CHILI_POWDER -> new ItemStack(SpiceFeature.CHILI_POWDER, take);
			case FRESH_CHILI -> new ItemStack(SpiceFeature.CHILI_PEPPER, take);
			case GROUND_CHILI -> new ItemStack(SpiceFeature.GROUND_CHILI, take);
			case CHILI_SALT_MIX -> new ItemStack(SpiceFeature.SALT, take);
			case CHILI_SALT -> new ItemStack(SpiceFeature.CHILI_SALT, take);
			case SHRIMP_SALT_MIX -> new ItemStack(SpiceFeature.DRIED_SHRIMP, take);
			case RAW_SHRIMP_CHILI_SALT -> new ItemStack(SpiceFeature.RAW_SHRIMP_CHILI_SALT, take);
			case SHRIMP_CHILI_SALT -> new ItemStack(SpiceFeature.SHRIMP_CHILI_SALT, take);
			case PEANUT_SHELL -> new ItemStack(SpiceFeature.PEANUT, take);
			case PEANUT_KERNEL -> new ItemStack(SpiceFeature.PEANUT_KERNEL, take);
			case EMPTY -> ItemStack.EMPTY;
		};
		count -= take;
		if (count <= 0) {
			count = 0;
			pounds = 0;
			mixFlags = 0;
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
			for (ItemStack drop : takeAllItems()) {
				if (!drop.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
				}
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
		mixFlags = input.getIntOr("MortarMixFlags", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("MortarCount", count);
		output.putInt("MortarPounds", pounds);
		output.putInt("MortarMixFlags", mixFlags);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		count = ModRegistry.getInt(tag, "MortarCount", 0);
		pounds = ModRegistry.getInt(tag, "MortarPounds", 0);
		mixFlags = ModRegistry.getInt(tag, "MortarMixFlags", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("MortarCount", count);
		tag.putInt("MortarPounds", pounds);
		tag.putInt("MortarMixFlags", mixFlags);
	}
	*///?}
}
