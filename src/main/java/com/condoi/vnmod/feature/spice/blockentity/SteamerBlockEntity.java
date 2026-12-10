package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock;
import com.condoi.vnmod.feature.spice.block.SteamerBlock;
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

public class SteamerBlockEntity extends BlockEntity {
	public static final int MAX_SLOTS = 4;
	public static final int STEAM_TICKS = 240; // 12 seconds

	private final int[] codes = new int[MAX_SLOTS];
	private final int[] ticks = new int[MAX_SLOTS];

	public SteamerBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.STEAMER_BE, pos, state);
	}

	public static int getCode(ItemStack stack) {
		if (stack.is(SpiceFeature.RAW_EGG_MEATLOAF)) return 1;
		if (stack.is(SpiceFeature.PORK_SKIN)) return 2;
		if (stack.is(SpiceFeature.CORN)) return 3;
		if (stack.is(SpiceFeature.YELLOW_SWEET_POTATO)) return 4;
		if (stack.is(SpiceFeature.PURPLE_SWEET_POTATO)) return 5;
		if (stack.is(SpiceFeature.WHITE_SWEET_POTATO)) return 6;
		if (stack.is(SpiceFeature.HONEY_SWEET_POTATO)) return 7;
		return 0;
	}

	public static ItemStack toStack(int code, boolean cooked) {
		Item item = cooked ? switch (code) {
			case 1 -> SpiceFeature.STEAMED_EGG_MEATLOAF;
			case 2 -> SpiceFeature.BOILED_PORK_SKIN;
			case 3 -> SpiceFeature.BOILED_CORN;
			case 4 -> SpiceFeature.BOILED_YELLOW_SWEET_POTATO;
			case 5 -> SpiceFeature.BOILED_PURPLE_SWEET_POTATO;
			case 6 -> SpiceFeature.BOILED_WHITE_SWEET_POTATO;
			case 7 -> SpiceFeature.BOILED_HONEY_SWEET_POTATO;
			default -> Items.AIR;
		} : switch (code) {
			case 1 -> SpiceFeature.RAW_EGG_MEATLOAF;
			case 2 -> SpiceFeature.PORK_SKIN;
			case 3 -> SpiceFeature.CORN;
			case 4 -> SpiceFeature.YELLOW_SWEET_POTATO;
			case 5 -> SpiceFeature.PURPLE_SWEET_POTATO;
			case 6 -> SpiceFeature.WHITE_SWEET_POTATO;
			case 7 -> SpiceFeature.HONEY_SWEET_POTATO;
			default -> Items.AIR;
		};
		return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
	}

	public static boolean hasSteamSource(Level level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		if (below.is(SpiceFeature.COOKING_POT) && below.hasProperty(CookingPotBlock.STAGE)) {
			CookingPotBlock.PotStage stage = below.getValue(CookingPotBlock.STAGE);
			return stage == CookingPotBlock.PotStage.BOILING;
		}
		if (below.is(SpiceFeature.STEAMER) && below.hasProperty(SteamerBlock.STEAMING)) {
			return below.getValue(SteamerBlock.STEAMING);
		}
		return false;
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
		for (int i = MAX_SLOTS - 1; i >= 0; i--) {
			if (codes[i] != 0 && ticks[i] >= STEAM_TICKS) {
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
		return toStack(codes[slot], ticks[slot] >= STEAM_TICKS);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, SteamerBlockEntity be) {
		boolean steam = state.hasProperty(SteamerBlock.STEAMING) && state.getValue(SteamerBlock.STEAMING);
		if (level.getGameTime() % 10L == 0L) {
			steam = hasSteamSource(level, pos);
			if (state.hasProperty(SteamerBlock.STEAMING) && state.getValue(SteamerBlock.STEAMING) != steam) {
				level.setBlock(pos, state.setValue(SteamerBlock.STEAMING, steam), Block.UPDATE_ALL);
			}
		}
		if (!steam) return;

		// Closed lid steams 2x faster (full speed); open lid steams at half speed
		boolean closed = !state.getValue(SteamerBlock.OPEN);
		if (!closed && (level.getGameTime() & 1L) != 0L) {
			return;
		}

		boolean dirty = false;
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (be.codes[i] != 0 && be.ticks[i] < STEAM_TICKS) {
				be.ticks[i]++;
				if (be.ticks[i] == STEAM_TICKS) {
					dirty = true;
					level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5f, 1.3f);
					if (level instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.CLOUD,
								pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5,
								6, 0.2, 0.1, 0.2, 0.02);
					}
				}
			}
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
		for (int i = 0; i < MAX_SLOTS; i++) {
			codes[i] = input.getIntOr("SCode" + i, 0);
			ticks[i] = input.getIntOr("STick" + i, 0);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		for (int i = 0; i < MAX_SLOTS; i++) {
			output.putInt("SCode" + i, codes[i]);
			output.putInt("STick" + i, ticks[i]);
		}
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		for (int i = 0; i < MAX_SLOTS; i++) {
			codes[i] = ModRegistry.getInt(tag, "SCode" + i, 0);
			ticks[i] = ModRegistry.getInt(tag, "STick" + i, 0);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		for (int i = 0; i < MAX_SLOTS; i++) {
			tag.putInt("SCode" + i, codes[i]);
			tag.putInt("STick" + i, ticks[i]);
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
