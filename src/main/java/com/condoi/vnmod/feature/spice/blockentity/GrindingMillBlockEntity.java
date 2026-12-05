package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.GrindingMillBlock;
import com.condoi.vnmod.feature.spice.block.GrindingMillBlock.MillContent;
import net.minecraft.world.level.block.Block;
import com.condoi.vnmod.feature.spice.item.RoastedRiceItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

/**
 * Vietnamese Electric Multi-Purpose Mill (Máy Xay Đa Năng):
 * - Grinds Paddy -> Brown Rice, Brown Rice -> White Rice, Cooled Roasted Rice -> Thính Gạo,
 *   and Black/Pink Pepper -> 2x Ground Pepper (Tiêu Xay)!
 * - Frugal power: 1 Redstone Dust = 32 grinds (max 128), OR attach a Daylight Detector Solar Panel
 *   for free daytime auto-grinding!
 */
public class GrindingMillBlockEntity extends BlockEntity {
	public static final int MAX_INPUT = 64;
	public static final int MAX_REDSTONE_CHARGE = 128;
	public static final int CHARGE_PER_REDSTONE = 32; // Very frugal: 1 Redstone = 32 grinds!
	public static final int AUTO_GRIND_TICKS = 25;    // Fast electric grinding (~1.25s/item)

	// Input recipe type codes
	public static final int TYPE_NONE = 0;
	public static final int TYPE_PADDY = 1;        // -> Brown Rice (1x)
	public static final int TYPE_BROWN_RICE = 2;   // -> White Rice (1x)
	public static final int TYPE_ROASTED_RICE = 3; // -> Thính Gạo (1x)
	public static final int TYPE_PEPPER = 4;       // -> Ground Pepper (2x)
	public static final int TYPE_COARSE_SALT = 5;  // -> Refined Salt (2x)
	public static final int TYPE_SOYBEAN = 6;      // -> Ground Soybean (1x)
	public static final int TYPE_ARROWROOT = 7;    // -> Arrowroot Starch (2x)

	private int inputType = TYPE_NONE;
	private int inputCount = 0;
	private int outputType = TYPE_NONE;
	private int outputCount = 0;
	private int redstoneCharge = 0;
	private int grindTicks = 0;

	public GrindingMillBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.GRINDING_MILL_BE, pos, state);
	}

	public int getInputCount() { return inputCount; }
	public int getOutputCount() { return outputCount; }
	public int getRedstoneCharge() { return redstoneCharge; }

	public void syncVisualState() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(GrindingMillBlock.CONTENT)) {
				MillContent target = MillContent.EMPTY;
				if (outputCount > 0) {
					target = switch (outputType) {
						case TYPE_PADDY -> MillContent.BROWN_RICE;
						case TYPE_BROWN_RICE -> MillContent.WHITE_RICE;
						case TYPE_ROASTED_RICE -> MillContent.THINH;
						case TYPE_PEPPER -> MillContent.GROUND_PEPPER;
						case TYPE_COARSE_SALT -> MillContent.WHITE_RICE;
						case TYPE_SOYBEAN -> MillContent.THINH;
						case TYPE_ARROWROOT -> MillContent.WHITE_RICE;
						default -> MillContent.EMPTY;
					};
				} else if (inputCount > 0) {
					target = switch (inputType) {
						case TYPE_PADDY -> MillContent.PADDY;
						case TYPE_BROWN_RICE -> MillContent.BROWN_RICE;
						case TYPE_ROASTED_RICE -> MillContent.ROASTED_RICE;
						case TYPE_PEPPER -> MillContent.PEPPER;
						case TYPE_COARSE_SALT -> MillContent.WHITE_RICE;
						case TYPE_SOYBEAN -> MillContent.THINH;
						case TYPE_ARROWROOT -> MillContent.WHITE_RICE;
						default -> MillContent.EMPTY;
					};
				}
				if (st.getValue(GrindingMillBlock.CONTENT) != target) {
					level.setBlock(worldPosition, st.setValue(GrindingMillBlock.CONTENT, target), Block.UPDATE_ALL);
				}
			}
		}
	}

	public static int resolveInputType(ItemStack stack) {
		if (stack.is(SpiceFeature.RICE_SEEDS) || stack.is(SpiceFeature.RICE_PANICLE)) return TYPE_PADDY;
		if (stack.is(SpiceFeature.BROWN_RICE)) return TYPE_BROWN_RICE;
		if (RoastedRiceItem.isCooled(stack)) return TYPE_ROASTED_RICE;
		if (stack.is(SpiceFeature.BLACK_PEPPER) || stack.is(SpiceFeature.PINK_PEPPERCORN)) return TYPE_PEPPER;
		if (stack.is(SpiceFeature.COARSE_SALT)) return TYPE_COARSE_SALT;
		if (stack.is(SpiceFeature.SOYBEAN)) return TYPE_SOYBEAN;
		if (stack.is(SpiceFeature.ARROWROOT)) return TYPE_ARROWROOT;
		return TYPE_NONE;
	}

	public int tryAddInput(ItemStack stack, boolean consume) {
		int t = resolveInputType(stack);
		if (t == TYPE_NONE) return 0;
		if (inputCount > 0 && inputType != t) return 0;
		if (outputCount > 0 && outputType != t) return 0;
		int unitPerItem = stack.is(SpiceFeature.RICE_PANICLE) ? 3 : 1;
		int maxItems = (MAX_INPUT - inputCount) / unitPerItem;
		if (maxItems <= 0) return 0;
		int takeItems = Math.min(maxItems, stack.getCount());
		int added = takeItems * unitPerItem;
		inputType = t;
		inputCount += added;
		if (consume) stack.shrink(takeItems);
		syncVisualState();
		return added;
	}

	public boolean tryAddRedstone(ItemStack stack, boolean consume) {
		if (!stack.is(Items.REDSTONE) || redstoneCharge >= MAX_REDSTONE_CHARGE) {
			return false;
		}
		redstoneCharge = Math.min(MAX_REDSTONE_CHARGE, redstoneCharge + CHARGE_PER_REDSTONE);
		if (consume) stack.shrink(1);
		setChanged();
		return true;
	}

	private static int getYieldForType(int type) {
		if (type == TYPE_ROASTED_RICE) return 8;
		if (type == TYPE_PEPPER || type == TYPE_COARSE_SALT || type == TYPE_ARROWROOT) return 2;
		return 1;
	}

	public int manualGrindStep() {
		if (inputCount <= 0 || inputType == TYPE_NONE) return 0;
		if (outputCount > 0 && outputType != inputType) return 0;
		int done = Math.min(2, inputCount);
		int yield = getYieldForType(inputType);
		inputCount -= done;
		outputType = inputType;
		outputCount += done * yield;
		if (inputCount == 0) inputType = TYPE_NONE;
		syncVisualState();
		return done * yield;
	}

	private static ItemStack makeOutputStack(int type, int count) {
		if (count <= 0) return ItemStack.EMPTY;
		return switch (type) {
			case TYPE_PADDY -> new ItemStack(SpiceFeature.BROWN_RICE, count);
			case TYPE_BROWN_RICE -> new ItemStack(SpiceFeature.WHITE_RICE, count);
			case TYPE_ROASTED_RICE -> new ItemStack(SpiceFeature.ROASTED_RICE_POWDER, count);
			case TYPE_PEPPER -> new ItemStack(SpiceFeature.GROUND_PEPPER, count);
			case TYPE_COARSE_SALT -> new ItemStack(SpiceFeature.SALT, count);
			case TYPE_SOYBEAN -> new ItemStack(SpiceFeature.GROUND_SOYBEAN, count);
			case TYPE_ARROWROOT -> new ItemStack(SpiceFeature.ARROWROOT_STARCH, count);
			default -> ItemStack.EMPTY;
		};
	}

	private static ItemStack makeInputStack(int type, int count) {
		if (count <= 0) return ItemStack.EMPTY;
		return switch (type) {
			case TYPE_PADDY -> new ItemStack(SpiceFeature.RICE_SEEDS, count);
			case TYPE_BROWN_RICE -> new ItemStack(SpiceFeature.BROWN_RICE, count);
			case TYPE_ROASTED_RICE -> RoastedRiceItem.createCooled(count);
			case TYPE_PEPPER -> new ItemStack(SpiceFeature.BLACK_PEPPER, count);
			case TYPE_COARSE_SALT -> new ItemStack(SpiceFeature.COARSE_SALT, count);
			case TYPE_SOYBEAN -> new ItemStack(SpiceFeature.SOYBEAN, count);
			case TYPE_ARROWROOT -> new ItemStack(SpiceFeature.ARROWROOT, count);
			default -> ItemStack.EMPTY;
		};
	}

	public ItemStack takeAllOutput() {
		if (outputCount <= 0 || outputType == TYPE_NONE) return ItemStack.EMPTY;
		int take = Math.min(64, outputCount);
		ItemStack out = makeOutputStack(outputType, take);
		outputCount -= take;
		if (outputCount <= 0) {
			outputCount = 0;
			outputType = TYPE_NONE;
		}
		syncVisualState();
		return out;
	}

	public static boolean isSolarPowered(Level level, BlockPos pos, BlockState state) {
		if (!state.hasProperty(GrindingMillBlock.SOLAR) || !state.getValue(GrindingMillBlock.SOLAR)) {
			return false;
		}
		//? if >=1.21.5 {
		boolean daytime = level.isBrightOutside();
		//?} else {
		/*boolean daytime = level.isDay();
		*///?}
		return daytime && level.canSeeSky(pos.above()) && !level.isRainingAt(pos.above());
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, GrindingMillBlockEntity be) {
		if (!(level instanceof ServerLevel sl) || be.inputCount <= 0 || be.inputType == TYPE_NONE) {
			be.grindTicks = 0;
			return;
		}
		if (be.outputCount > 0 && be.outputType != be.inputType) {
			return;
		}
		boolean solar = isSolarPowered(level, pos, state);
		if (!solar && be.redstoneCharge <= 0) {
			return;
		}
		be.grindTicks++;
		if (be.grindTicks % 15 == 0) {
			sl.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.3f, 1.15f);
			sl.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5, 1, 0.12, 0.04, 0.12, 0.01);
		}
		if (be.grindTicks >= AUTO_GRIND_TICKS) {
			be.grindTicks = 0;
			int yield = getYieldForType(be.inputType);
			be.inputCount--;
			be.outputType = be.inputType;
			be.outputCount += yield;
			if (!solar && be.redstoneCharge > 0) {
				be.redstoneCharge--;
			}
			if (be.inputCount <= 0) {
				be.inputCount = 0;
				be.inputType = TYPE_NONE;
				sl.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.45f, 1.35f);
			}
			be.syncVisualState();
		}
	}

	//? if >=1.21.5 {
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		dropStored(pos, state);
		super.preRemoveSideEffects(pos, state);
	}
	//?}

	public void dropStored(BlockPos pos, BlockState state) {
		if (level == null || level.isClientSide()) return;
		while (inputCount > 0) {
			int take = Math.min(64, inputCount);
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, makeInputStack(inputType, take));
			inputCount -= take;
		}
		inputType = TYPE_NONE;
		while (outputCount > 0) {
			int take = Math.min(64, outputCount);
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, makeOutputStack(outputType, take));
			outputCount -= take;
		}
		outputType = TYPE_NONE;
		if (state.hasProperty(GrindingMillBlock.SOLAR) && state.getValue(GrindingMillBlock.SOLAR)) {
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, new ItemStack(Items.DAYLIGHT_DETECTOR, 1));
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		inputType = input.getIntOr("MillInType", 0);
		inputCount = input.getIntOr("MillIn", 0);
		outputType = input.getIntOr("MillOutType", 0);
		outputCount = input.getIntOr("MillOut", 0);
		redstoneCharge = input.getIntOr("MillRedstone", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("MillInType", inputType);
		output.putInt("MillIn", inputCount);
		output.putInt("MillOutType", outputType);
		output.putInt("MillOut", outputCount);
		output.putInt("MillRedstone", redstoneCharge);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		inputType = ModRegistry.getInt(tag, "MillInType", 0);
		inputCount = ModRegistry.getInt(tag, "MillIn", 0);
		outputType = ModRegistry.getInt(tag, "MillOutType", 0);
		outputCount = ModRegistry.getInt(tag, "MillOut", 0);
		redstoneCharge = ModRegistry.getInt(tag, "MillRedstone", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("MillInType", inputType);
		tag.putInt("MillIn", inputCount);
		tag.putInt("MillOutType", outputType);
		tag.putInt("MillOut", outputCount);
		tag.putInt("MillRedstone", redstoneCharge);
	}
	*///?}
}
