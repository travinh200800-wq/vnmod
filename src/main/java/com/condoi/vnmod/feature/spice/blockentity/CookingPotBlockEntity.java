package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock.PotStage;
import com.condoi.vnmod.feature.spice.block.FirewoodPileBlock;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

import java.util.ArrayList;
import java.util.List;

/**
 * BlockEntity for Vietnamese Aluminum Cooking Pot (Nồi Luộc):
 * - Fill with water -> put up to 4 raw sweet potatoes -> place above Campfire, Fire, Magma,
 *   or lit Firewood Pile -> boils in 12s (240 ticks) into Boiled Sweet Potatoes (never burns!).
 */
public class CookingPotBlockEntity extends BlockEntity {
	public static final int MAX_SLOTS = 4;
	public static final int BOIL_TICKS = 240; // 12 seconds to boil tender sweet potatoes

	// 0=empty, 1=yellow, 2=purple, 3=white, 4=honey
	private final int[] slots = new int[MAX_SLOTS];
	private int boilProgress = 0;
	private boolean cooked = false;

	public CookingPotBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.COOKING_POT_BE, pos, state);
	}

	public int getItemCount() {
		int c = 0;
		for (int s : slots) {
			if (s > 0) c++;
		}
		return c;
	}

	public boolean isEmpty() {
		return getItemCount() == 0;
	}

	public boolean isCooked() {
		return cooked;
	}

	public boolean tryAddPotato(ItemStack stack) {
		if (cooked) {
			return false;
		}
		int code = FirewoodPileBlockEntity.getTypeCode(stack);
		if (code == 0) {
			return false;
		}
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (slots[i] == 0) {
				slots[i] = code;
				boilProgress = Math.max(0, boilProgress - 40);
				setChanged();
				sync();
				return true;
			}
		}
		return false;
	}

	public ItemStack tryTakeOne() {
		for (int i = MAX_SLOTS - 1; i >= 0; i--) {
			if (slots[i] > 0) {
				ItemStack out = toResultStack(slots[i], cooked);
				slots[i] = 0;
				if (isEmpty()) {
					cooked = false;
					boilProgress = 0;
				}
				setChanged();
				sync();
				return out;
			}
		}
		return ItemStack.EMPTY;
	}

	public List<ItemStack> drainAll() {
		List<ItemStack> list = new ArrayList<>();
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (slots[i] > 0) {
				list.add(toResultStack(slots[i], cooked));
				slots[i] = 0;
			}
		}
		cooked = false;
		boilProgress = 0;
		setChanged();
		return list;
	}

	private static ItemStack toResultStack(int code, boolean isBoiled) {
		if (isBoiled) {
			Item item = switch (code) {
				case 1 -> SpiceFeature.BOILED_YELLOW_SWEET_POTATO;
				case 2 -> SpiceFeature.BOILED_PURPLE_SWEET_POTATO;
				case 3 -> SpiceFeature.BOILED_WHITE_SWEET_POTATO;
				case 4 -> SpiceFeature.BOILED_HONEY_SWEET_POTATO;
				default -> SpiceFeature.BOILED_YELLOW_SWEET_POTATO;
			};
			return new ItemStack(item);
		}
		Item raw = switch (code) {
			case 1 -> SpiceFeature.YELLOW_SWEET_POTATO;
			case 2 -> SpiceFeature.PURPLE_SWEET_POTATO;
			case 3 -> SpiceFeature.WHITE_SWEET_POTATO;
			case 4 -> SpiceFeature.HONEY_SWEET_POTATO;
			default -> SpiceFeature.YELLOW_SWEET_POTATO;
		};
		return new ItemStack(raw);
	}

	public static boolean isHeated(Level level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		if (below.is(Blocks.FIRE) || below.is(Blocks.SOUL_FIRE) || below.is(Blocks.MAGMA_BLOCK) || below.is(Blocks.LAVA)) {
			return true;
		}
		if ((below.is(Blocks.CAMPFIRE) || below.is(Blocks.SOUL_CAMPFIRE)) && below.hasProperty(CampfireBlock.LIT)) {
			return below.getValue(CampfireBlock.LIT);
		}
		if (below.is(SpiceFeature.FIREWOOD_PILE)) {
			var st = below.getValue(FirewoodPileBlock.STAGE);
			return st == FirewoodPileBlock.PileStage.BURNING || st == FirewoodPileBlock.PileStage.EMBERS;
		}
		return false;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, CookingPotBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		PotStage stage = state.getValue(CookingPotBlock.STAGE);
		if (stage != PotStage.BOILING || be.isEmpty() || be.cooked) {
			return;
		}
		if (!isHeated(serverLevel, pos)) {
			return;
		}

		be.boilProgress++;
		if (serverLevel.getGameTime() % 14L == 0L) {
			serverLevel.sendParticles(ParticleTypes.BUBBLE_POP,
					pos.getX() + 0.5, pos.getY() + 0.42, pos.getZ() + 0.5, 3, 0.14, 0.03, 0.14, 0.01);
			serverLevel.sendParticles(ParticleTypes.CLOUD,
					pos.getX() + 0.5, pos.getY() + 0.50, pos.getZ() + 0.5, 1, 0.10, 0.05, 0.10, 0.02);
		}

		if (be.boilProgress >= BOIL_TICKS) {
			be.cooked = true;
			be.setChanged();
			serverLevel.setBlock(pos, state.setValue(CookingPotBlock.STAGE, PotStage.READY), Block.UPDATE_ALL);
			serverLevel.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.9f, 1.15f);
			serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
					pos.getX() + 0.5, pos.getY() + 0.52, pos.getZ() + 0.5, 6, 0.15, 0.08, 0.15, 0.02);
		} else {
			be.setChanged();
		}
	}

	private void sync() {
		if (level != null && !level.isClientSide()) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		boilProgress = input.getIntOr("BoilProgress", 0);
		cooked = input.getBooleanOr("Cooked", false);
		for (int i = 0; i < MAX_SLOTS; i++) {
			slots[i] = input.getIntOr("Slot" + i, 0);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("BoilProgress", boilProgress);
		output.putBoolean("Cooked", cooked);
		for (int i = 0; i < MAX_SLOTS; i++) {
			output.putInt("Slot" + i, slots[i]);
		}
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		boilProgress = ModRegistry.getInt(tag, "BoilProgress", 0);
		cooked = ModRegistry.getBool(tag, "Cooked", false);
		for (int i = 0; i < MAX_SLOTS; i++) {
			slots[i] = ModRegistry.getInt(tag, "Slot" + i, 0);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("BoilProgress", boilProgress);
		tag.putBoolean("Cooked", cooked);
		for (int i = 0; i < MAX_SLOTS; i++) {
			tag.putInt("Slot" + i, slots[i]);
		}
	}
	*///?}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}
}
