package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.FirewoodPileBlock;
import com.condoi.vnmod.feature.spice.block.FirewoodPileBlock.PileStage;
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
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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
 * BlockEntity for Vietnamese Firewood & Ember Roasting Pile (Đống Củi / Than Vùi Khoai):
 * - Gradual burn-down: BURNING_HIGH (7s) -> BURNING_LOW (6s) -> EMBERS_HIGH (75s) -> EMBERS_LOW (45s) -> ASH.
 * - Up to 4 sweet potatoes buried individually; each slot renders its exact raw / roasted / burnt 3D model!
 */
public class FirewoodPileBlockEntity extends BlockEntity {
	public static final int MAX_POTATOES = 4;
	public static final int BURN_HIGH_TICKS = 1200;  // 60s blazing fire
	public static final int BURN_LOW_TICKS = 800;    // 40s dying flames
	public static final int EMBER_HIGH_TICKS = 2400; // 120s thick hot embers
	public static final int EMBER_LOW_TICKS = 1200;  // 60s thinning embers before ash
	public static final int COOK_READY_TICKS = 300;  // 15s -> perfectly roasted
	public static final int COOK_BURNT_TICKS = 600;  // 30s -> burnt black!

	private final int[] potatoTypes = new int[MAX_POTATOES];
	private final int[] cookTicks = new int[MAX_POTATOES];
	private int stageTicks = 0;

	public FirewoodPileBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.FIREWOOD_PILE_BE, pos, state);
	}

	public void setStageTicks(int ticks) {
		this.stageTicks = ticks;
		setChanged();
	}

	public void addStageTicks(int ticks, int cap) {
		this.stageTicks = Math.min(cap, this.stageTicks + ticks);
		setChanged();
	}

	public int getPotatoCount() {
		int c = 0;
		for (int t : potatoTypes) {
			if (t > 0) c++;
		}
		return c;
	}

	public boolean hasAnyPotato() {
		return getPotatoCount() > 0;
	}

	public ItemStack getDisplayStack(int slot) {
		if (slot < 0 || slot >= MAX_POTATOES || potatoTypes[slot] <= 0) {
			return ItemStack.EMPTY;
		}
		return toResultStack(potatoTypes[slot], cookTicks[slot]);
	}

	public boolean hasAnyReady() {
		for (int i = 0; i < MAX_POTATOES; i++) {
			if (potatoTypes[i] > 0 && cookTicks[i] >= COOK_READY_TICKS && cookTicks[i] < COOK_BURNT_TICKS) {
				return true;
			}
		}
		return false;
	}

	public boolean hasAnyBurnt() {
		for (int i = 0; i < MAX_POTATOES; i++) {
			if (potatoTypes[i] > 0 && cookTicks[i] >= COOK_BURNT_TICKS) {
				return true;
			}
		}
		return false;
	}

	public static int getTypeCode(ItemStack stack) {
		if (stack.is(SpiceFeature.YELLOW_SWEET_POTATO)) return 1;
		if (stack.is(SpiceFeature.PURPLE_SWEET_POTATO)) return 2;
		if (stack.is(SpiceFeature.WHITE_SWEET_POTATO)) return 3;
		if (stack.is(SpiceFeature.HONEY_SWEET_POTATO)) return 4;
		if (stack.is(SpiceFeature.CORN) || stack.is(SpiceFeature.ROASTED_CORN)) return 5;
		return 0;
	}

	public boolean tryBuryPotato(ItemStack stack) {
		int code = getTypeCode(stack);
		if (code == 0) return false;
		for (int i = 0; i < MAX_POTATOES; i++) {
			if (potatoTypes[i] == 0) {
				potatoTypes[i] = code;
				cookTicks[i] = stack.is(SpiceFeature.ROASTED_CORN) ? COOK_READY_TICKS : 0;
				setChanged();
				sync();
				return true;
			}
		}
		return false;
	}

	public boolean hasBrushableCorn() {
		for (int i = 0; i < MAX_POTATOES; i++) {
			if (potatoTypes[i] == 5 && cookTicks[i] < COOK_BURNT_TICKS) {
				return true;
			}
		}
		return false;
	}

	public boolean tryBrushCorn() {
		int bestIdx = -1;
		int bestTicks = -1;
		for (int i = 0; i < MAX_POTATOES; i++) {
			if (potatoTypes[i] == 5 && cookTicks[i] < COOK_BURNT_TICKS && cookTicks[i] > bestTicks) {
				bestTicks = cookTicks[i];
				bestIdx = i;
			}
		}
		if (bestIdx < 0) return false;
		potatoTypes[bestIdx] = 6;
		if (cookTicks[bestIdx] >= COOK_READY_TICKS) {
			cookTicks[bestIdx] = COOK_READY_TICKS;
		}
		setChanged();
		sync();
		return true;
	}

	public ItemStack tryPullOnePotato() {
		int bestIdx = -1;
		int bestTicks = -1;
		for (int i = 0; i < MAX_POTATOES; i++) {
			if (potatoTypes[i] > 0 && cookTicks[i] > bestTicks) {
				bestTicks = cookTicks[i];
				bestIdx = i;
			}
		}
		if (bestIdx < 0) return ItemStack.EMPTY;
		ItemStack result = toResultStack(potatoTypes[bestIdx], cookTicks[bestIdx]);
		potatoTypes[bestIdx] = 0;
		cookTicks[bestIdx] = 0;
		setChanged();
		sync();
		return result;
	}

	public List<ItemStack> drainAllPotatoes() {
		List<ItemStack> drops = new ArrayList<>();
		for (int i = 0; i < MAX_POTATOES; i++) {
			if (potatoTypes[i] > 0) {
				drops.add(toResultStack(potatoTypes[i], cookTicks[i]));
				potatoTypes[i] = 0;
				cookTicks[i] = 0;
			}
		}
		setChanged();
		return drops;
	}

	public static ItemStack toResultStack(int code, int ticks) {
		if (ticks >= COOK_BURNT_TICKS) {
			return new ItemStack((code == 5 || code == 6) ? SpiceFeature.BURNT_CORN : SpiceFeature.BURNT_SWEET_POTATO);
		}
		if (ticks >= COOK_READY_TICKS) {
			Item roasted = switch (code) {
				case 1 -> SpiceFeature.ROASTED_YELLOW_SWEET_POTATO;
				case 2 -> SpiceFeature.ROASTED_PURPLE_SWEET_POTATO;
				case 3 -> SpiceFeature.ROASTED_WHITE_SWEET_POTATO;
				case 4 -> SpiceFeature.ROASTED_HONEY_SWEET_POTATO;
				case 5 -> SpiceFeature.ROASTED_CORN;
				case 6 -> SpiceFeature.SCALLION_OIL_ROASTED_CORN;
				default -> SpiceFeature.ROASTED_YELLOW_SWEET_POTATO;
			};
			return new ItemStack(roasted);
		}
		Item raw = switch (code) {
			case 1 -> SpiceFeature.YELLOW_SWEET_POTATO;
			case 2 -> SpiceFeature.PURPLE_SWEET_POTATO;
			case 3 -> SpiceFeature.WHITE_SWEET_POTATO;
			case 4 -> SpiceFeature.HONEY_SWEET_POTATO;
			case 5, 6 -> SpiceFeature.CORN;
			default -> SpiceFeature.YELLOW_SWEET_POTATO;
		};
		return new ItemStack(raw);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, FirewoodPileBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) return;
		PileStage stage = state.getValue(FirewoodPileBlock.STAGE);
		if (!stage.isHot()) return;

		be.stageTicks--;
		be.cookBuriedPotatoes(serverLevel, pos, 1);

		if (be.stageTicks <= 0) {
			PileStage next;
			int nextTicks;
			switch (stage) {
				case BURNING_HIGH -> { next = PileStage.BURNING_LOW; nextTicks = BURN_LOW_TICKS; }
				case BURNING_LOW  -> { next = PileStage.EMBERS_HIGH; nextTicks = EMBER_HIGH_TICKS; }
				case EMBERS_HIGH  -> { next = PileStage.EMBERS_LOW;  nextTicks = EMBER_LOW_TICKS; }
				default           -> { next = PileStage.ASH;         nextTicks = 0; }
			}
			be.stageTicks = nextTicks;
			serverLevel.setBlock(pos, state.setValue(FirewoodPileBlock.STAGE, next), Block.UPDATE_ALL);
			if (next == PileStage.EMBERS_HIGH || next == PileStage.ASH) {
				serverLevel.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.35f, 1.1f);
			}
			be.setChanged();
		} else if (serverLevel.getGameTime() % 20L == 0L) {
			be.setChanged();
		}
	}

	private void cookBuriedPotatoes(ServerLevel level, BlockPos pos, int step) {
		boolean changed = false;
		for (int i = 0; i < MAX_POTATOES; i++) {
			if (potatoTypes[i] <= 0) continue;
			int prev = cookTicks[i];
			cookTicks[i] = prev + step;
			changed = true;

			if (prev < COOK_READY_TICKS && cookTicks[i] >= COOK_READY_TICKS) {
				level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.85f, 1.4f);
				level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 5, 0.15, 0.1, 0.15, 0.02);
				sync();
			}
			if (prev < COOK_BURNT_TICKS && cookTicks[i] >= COOK_BURNT_TICKS) {
				level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.75f, 0.75f);
				level.sendParticles(ParticleTypes.LARGE_SMOKE,
						pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 10, 0.2, 0.15, 0.2, 0.03);
				sync();
			}
		}

		if (changed && level.getGameTime() % 18L == 0L) {
			if (hasAnyBurnt()) {
				level.sendParticles(ParticleTypes.LARGE_SMOKE,
						pos.getX() + 0.5, pos.getY() + 0.32, pos.getZ() + 0.5, 2, 0.14, 0.05, 0.14, 0.015);
			} else if (hasAnyReady()) {
				level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						pos.getX() + 0.5, pos.getY() + 0.32, pos.getZ() + 0.5, 1, 0.12, 0.05, 0.12, 0.015);
			}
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
		stageTicks = input.getIntOr("StageTicks", 0);
		for (int i = 0; i < MAX_POTATOES; i++) {
			potatoTypes[i] = input.getIntOr("PType" + i, 0);
			cookTicks[i] = input.getIntOr("PCook" + i, 0);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("StageTicks", stageTicks);
		for (int i = 0; i < MAX_POTATOES; i++) {
			output.putInt("PType" + i, potatoTypes[i]);
			output.putInt("PCook" + i, cookTicks[i]);
		}
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		stageTicks = ModRegistry.getInt(tag, "StageTicks", 0);
		for (int i = 0; i < MAX_POTATOES; i++) {
			potatoTypes[i] = ModRegistry.getInt(tag, "PType" + i, 0);
			cookTicks[i] = ModRegistry.getInt(tag, "PCook" + i, 0);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("StageTicks", stageTicks);
		for (int i = 0; i < MAX_POTATOES; i++) {
			tag.putInt("PType" + i, potatoTypes[i]);
			tag.putInt("PCook" + i, cookTicks[i]);
		}
	}
	*///?}

	//? if >=1.21.5 {
	@Override
	//?}
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			for (ItemStack drop : drainAllPotatoes()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
			}
		}
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}
}
