package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.SmokingRackBlock;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class SmokingRackBlockEntity extends BlockEntity {
	public static final int MAX_SLOTS = 4;
	public static final int SMOKE_TICKS = 600; // 30 seconds of real slow-smoking above fire!

	// 0 = empty, 1 = marinated_buffalo_meat
	private final int[] codes = new int[MAX_SLOTS];
	private final int[] ticks = new int[MAX_SLOTS];

	public SmokingRackBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.SMOKING_RACK_BE, pos, state);
	}

	public static boolean canSmoke(ItemStack stack) {
		return SpiceFeature.MARINATED_BUFFALO_MEAT != null && stack.is(SpiceFeature.MARINATED_BUFFALO_MEAT);
	}

	public boolean tryHang(ItemStack stack) {
		if (!canSmoke(stack)) return false;
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (codes[i] == 0) {
				codes[i] = 1;
				ticks[i] = 0;
				sync();
				return true;
			}
		}
		return false;
	}

	public ItemStack takeOne() {
		// Prefer taking finished Smoked Buffalo Jerky first
		for (int i = MAX_SLOTS - 1; i >= 0; i--) {
			if (codes[i] != 0 && ticks[i] >= SMOKE_TICKS) {
				codes[i] = 0;
				ticks[i] = 0;
				sync();
				return new ItemStack(SpiceFeature.SMOKED_BUFFALO_JERKY);
			}
		}
		for (int i = MAX_SLOTS - 1; i >= 0; i--) {
			if (codes[i] != 0) {
				codes[i] = 0;
				ticks[i] = 0;
				sync();
				return new ItemStack(SpiceFeature.MARINATED_BUFFALO_MEAT);
			}
		}
		return ItemStack.EMPTY;
	}

	public ItemStack getDisplayStack(int slot) {
		if (slot < 0 || slot >= MAX_SLOTS || codes[slot] == 0) return ItemStack.EMPTY;
		return ticks[slot] >= SMOKE_TICKS
				? new ItemStack(SpiceFeature.SMOKED_BUFFALO_JERKY)
				: new ItemStack(SpiceFeature.MARINATED_BUFFALO_MEAT);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, SmokingRackBlockEntity be) {
		boolean hasAnyMeat = false;
		boolean hasSmokingMeat = false;
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (be.codes[i] != 0) {
				hasAnyMeat = true;
				if (be.ticks[i] < SMOKE_TICKS) {
					hasSmokingMeat = true;
				}
			}
		}

		// Re-check heat source every 10 ticks (near-zero CPU)
		boolean litBelow = state.getValue(SmokingRackBlock.SMOKING);
		if (level.getGameTime() % 10L == 0L) {
			boolean heat = SmokingRackBlock.hasHeatSourceBelow(level, pos);
			boolean shouldSmoke = heat && hasAnyMeat;
			if (shouldSmoke != litBelow) {
				level.setBlock(pos, state.setValue(SmokingRackBlock.SMOKING, shouldSmoke), Block.UPDATE_ALL);
				litBelow = shouldSmoke;
			}
		}

		if (!litBelow || !hasSmokingMeat) {
			return;
		}

		boolean dirty = false;
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (be.codes[i] != 0 && be.ticks[i] < SMOKE_TICKS) {
				be.ticks[i]++;
				if (be.ticks[i] == SMOKE_TICKS) {
					dirty = true;
					if (level instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 5, 0.25, 0.15, 0.25, 0.02);
					}
					level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.45f, 1.35f);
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
