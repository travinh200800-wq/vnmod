package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CharcoalGrillBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class CharcoalGrillBlockEntity extends BlockEntity {
	public static final int MAX_SLOTS = 4;
	public static final int GRILL_TICKS = 200; // 10 seconds

	private final int[] codes = new int[MAX_SLOTS];
	private final int[] ticks = new int[MAX_SLOTS];
	private int fuelTicks = 0;

	public CharcoalGrillBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.CHARCOAL_GRILL_BE, pos, state);
	}

	public static int getCode(ItemStack stack) {
		if (stack.is(SpiceFeature.PORK_RIBS)) return 1;
		if (stack.is(SpiceFeature.LEAN_PORK)) return 2;
		if (stack.is(SpiceFeature.CORN)) return 3;
		if (stack.is(SpiceFeature.YELLOW_SWEET_POTATO)) return 4;
		if (stack.is(SpiceFeature.PURPLE_SWEET_POTATO)) return 5;
		if (stack.is(SpiceFeature.WHITE_SWEET_POTATO)) return 6;
		if (stack.is(SpiceFeature.HONEY_SWEET_POTATO)) return 7;
		if (stack.is(Items.PORKCHOP)) return 8;
		if (stack.is(Items.BEEF)) return 9;
		if (stack.is(Items.CHICKEN)) return 10;
		if (stack.is(Items.MUTTON)) return 11;
		return 0;
	}

	public static ItemStack toStack(int code, boolean cooked) {
		Item item = cooked ? switch (code) {
			case 1 -> SpiceFeature.GRILLED_PORK_RIBS;
			case 2 -> SpiceFeature.COOKED_LEAN_PORK;
			case 3 -> SpiceFeature.ROASTED_CORN;
			case 4 -> SpiceFeature.ROASTED_YELLOW_SWEET_POTATO;
			case 5 -> SpiceFeature.ROASTED_PURPLE_SWEET_POTATO;
			case 6 -> SpiceFeature.ROASTED_WHITE_SWEET_POTATO;
			case 7 -> SpiceFeature.ROASTED_HONEY_SWEET_POTATO;
			case 8 -> Items.COOKED_PORKCHOP;
			case 9 -> Items.COOKED_BEEF;
			case 10 -> Items.COOKED_CHICKEN;
			case 11 -> Items.COOKED_MUTTON;
			default -> Items.AIR;
		} : switch (code) {
			case 1 -> SpiceFeature.PORK_RIBS;
			case 2 -> SpiceFeature.LEAN_PORK;
			case 3 -> SpiceFeature.CORN;
			case 4 -> SpiceFeature.YELLOW_SWEET_POTATO;
			case 5 -> SpiceFeature.PURPLE_SWEET_POTATO;
			case 6 -> SpiceFeature.WHITE_SWEET_POTATO;
			case 7 -> SpiceFeature.HONEY_SWEET_POTATO;
			case 8 -> Items.PORKCHOP;
			case 9 -> Items.BEEF;
			case 10 -> Items.CHICKEN;
			case 11 -> Items.MUTTON;
			default -> Items.AIR;
		};
		return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
	}

	public void addFuel(int amount) {
		fuelTicks = Math.min(12000, fuelTicks + amount);
		if (level != null && !level.isClientSide()) {
			BlockState st = getBlockState();
			if (st.hasProperty(CharcoalGrillBlock.LIT) && !st.getValue(CharcoalGrillBlock.LIT)) {
				level.setBlock(worldPosition, st.setValue(CharcoalGrillBlock.LIT, true), Block.UPDATE_ALL);
			}
			sync();
		}
	}

	public boolean tryPlace(ItemStack stack) {
		int code = getCode(stack);
		if (code == 0) return false;
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (codes[i] == 0) {
				codes[i] = code;
				ticks[i] = 0;
				sync();
				return true;
			}
		}
		return false;
	}

	public ItemStack takeOne() {
		// Prefer taking finished grilled food first
		for (int i = MAX_SLOTS - 1; i >= 0; i--) {
			if (codes[i] != 0 && ticks[i] >= GRILL_TICKS) {
				ItemStack out = toStack(codes[i], true);
				codes[i] = 0;
				ticks[i] = 0;
				sync();
				return out;
			}
		}
		for (int i = MAX_SLOTS - 1; i >= 0; i--) {
			if (codes[i] != 0) {
				ItemStack out = toStack(codes[i], false);
				codes[i] = 0;
				ticks[i] = 0;
				sync();
				return out;
			}
		}
		return ItemStack.EMPTY;
	}

	public ItemStack getDisplayStack(int slot) {
		if (slot < 0 || slot >= MAX_SLOTS || codes[slot] == 0) return ItemStack.EMPTY;
		return toStack(codes[slot], ticks[slot] >= GRILL_TICKS);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, CharcoalGrillBlockEntity be) {
		if (be.fuelTicks <= 0) {
			if (state.hasProperty(CharcoalGrillBlock.LIT) && state.getValue(CharcoalGrillBlock.LIT)) {
				level.setBlock(pos, state.setValue(CharcoalGrillBlock.LIT, false), Block.UPDATE_ALL);
			}
			return;
		}
		be.fuelTicks--;
		boolean dirty = false;
		boolean hasCooking = false;
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (be.codes[i] != 0 && be.ticks[i] < GRILL_TICKS) {
				be.ticks[i]++;
				hasCooking = true;
				if (be.ticks[i] == GRILL_TICKS) {
					dirty = true;
					level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.35f, 1.5f);
					if (level instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
								pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
								4, 0.18, 0.08, 0.18, 0.015);
					}
				}
			}
		}
		if (hasCooking && level.getGameTime() % 20 == 0) {
			level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.35f, 1.3f);
		}
		if (be.fuelTicks == 0) {
			level.setBlock(pos, state.setValue(CharcoalGrillBlock.LIT, false), Block.UPDATE_ALL);
			dirty = true;
		}
		if (dirty) {
			be.sync();
		} else if (level.getGameTime() % 20L == 0L) {
			be.setChanged();
		}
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
		fuelTicks = input.getIntOr("GrillFuel", 0);
		for (int i = 0; i < MAX_SLOTS; i++) {
			codes[i] = input.getIntOr("GCode" + i, 0);
			ticks[i] = input.getIntOr("GTick" + i, 0);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("GrillFuel", fuelTicks);
		for (int i = 0; i < MAX_SLOTS; i++) {
			output.putInt("GCode" + i, codes[i]);
			output.putInt("GTick" + i, ticks[i]);
		}
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		fuelTicks = ModRegistry.getInt(tag, "GrillFuel", 0);
		for (int i = 0; i < MAX_SLOTS; i++) {
			codes[i] = ModRegistry.getInt(tag, "GCode" + i, 0);
			ticks[i] = ModRegistry.getInt(tag, "GTick" + i, 0);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("GrillFuel", fuelTicks);
		for (int i = 0; i < MAX_SLOTS; i++) {
			tag.putInt("GCode" + i, codes[i]);
			tag.putInt("GTick" + i, ticks[i]);
		}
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
