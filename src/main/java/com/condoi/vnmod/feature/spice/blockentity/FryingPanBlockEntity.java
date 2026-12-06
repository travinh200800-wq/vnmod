package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.item.RoastedRiceItem;
import com.condoi.vnmod.feature.spice.item.TofuItem;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Vietnamese Cast-Iron Frying Pan (Chảo):
 * Holds up to 4 raw meats, fish, potatoes, corn, or sweet potatoes; sizzles over any heat source
 * (Campfire, Fire, Magma, hot Firewood Pile, or Tea Cart charcoal stove) and cooks in 8 seconds!
 */
public class FryingPanBlockEntity extends BlockEntity {
	public static final int MAX_SLOTS = 4;
	public static final int FRY_TICKS = 160; // 8 seconds
	public static final int RICE_BURN_TICKS = 320; // 16 seconds -> burnt black!
	public static final int SCALLION_FRY_TICKS = 100; // 5 seconds to fry scallion oil

	private final PanState panState = new PanState();

	public FryingPanBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.FRYING_PAN_BE, pos, state);
	}

	public PanState getPanState() {
		return panState;
	}

	public ItemStack getDisplayStack(int slot) {
		return panState.getDisplayStack(slot);
	}

	public List<ItemStack> drainAll() {
		List<ItemStack> out = panState.drainAll();
		setChanged();
		return out;
	}

	public static int getFoodCode(ItemStack stack) {
		if (stack.is(Items.BEEF)) return 1;
		if (stack.is(Items.PORKCHOP)) return 2;
		if (stack.is(Items.CHICKEN)) return 3;
		if (stack.is(Items.MUTTON)) return 4;
		if (stack.is(Items.RABBIT)) return 5;
		if (stack.is(Items.COD)) return 6;
		if (stack.is(Items.SALMON)) return 7;
		if (stack.is(Items.POTATO)) return 8;
		if (stack.is(SpiceFeature.CORN) || stack.is(SpiceFeature.ROASTED_CORN)) return 9;
		if (stack.is(SpiceFeature.YELLOW_SWEET_POTATO)) return 10;
		if (stack.is(SpiceFeature.PURPLE_SWEET_POTATO)) return 11;
		if (stack.is(SpiceFeature.WHITE_SWEET_POTATO)) return 12;
		if (stack.is(SpiceFeature.HONEY_SWEET_POTATO)) return 13;
		if (stack.is(SpiceFeature.LEAN_PORK)) return 14;
		if (stack.is(SpiceFeature.PORK_FAT)) return 15;
		if (stack.is(SpiceFeature.WHITE_RICE) || stack.is(SpiceFeature.BROWN_RICE)) return 17;
		if (stack.is(SpiceFeature.TOFU) && !TofuItem.isFried(stack)) return 18;
		if (stack.is(SpiceFeature.PEANUT_KERNEL)) return 19;
		if (stack.is(SpiceFeature.RAW_SHRIMP_CHILI_SALT)) return 20;
		return 0;
	}

	public static ItemStack toStackForTicks(int code, int tick) {
		if (code == 17) {
			if (tick >= RICE_BURN_TICKS) return RoastedRiceItem.createBurnt(1);
			if (tick >= FRY_TICKS) return RoastedRiceItem.createHot(1);
			return new ItemStack(SpiceFeature.WHITE_RICE);
		}
		if (code == 18) return tick >= FRY_TICKS ? TofuItem.createFried(1) : TofuItem.createRaw(1);
		return toStack(code, tick >= FRY_TICKS);
	}

	public static ItemStack toStack(int code, boolean cooked) {
		Item item = cooked ? switch (code) {
			case 1 -> Items.COOKED_BEEF;
			case 2 -> Items.COOKED_PORKCHOP;
			case 3 -> Items.COOKED_CHICKEN;
			case 4 -> Items.COOKED_MUTTON;
			case 5 -> Items.COOKED_RABBIT;
			case 6 -> Items.COOKED_COD;
			case 7 -> Items.COOKED_SALMON;
			case 8 -> Items.BAKED_POTATO;
			case 9 -> SpiceFeature.ROASTED_CORN;
			case 10 -> SpiceFeature.ROASTED_YELLOW_SWEET_POTATO;
			case 11 -> SpiceFeature.ROASTED_PURPLE_SWEET_POTATO;
			case 12 -> SpiceFeature.ROASTED_WHITE_SWEET_POTATO;
			case 13 -> SpiceFeature.ROASTED_HONEY_SWEET_POTATO;
			case 14 -> SpiceFeature.COOKED_LEAN_PORK;
			case 15 -> SpiceFeature.PORK_CRACKLINGS;
			case 16 -> SpiceFeature.SCALLION_OIL_ROASTED_CORN;
			case 17 -> SpiceFeature.ROASTED_RICE;
			case 18 -> SpiceFeature.TOFU;
			case 19 -> SpiceFeature.ROASTED_PEANUT;
			case 20 -> SpiceFeature.SHRIMP_CHILI_SALT;
			default -> Items.AIR;
		} : switch (code) {
			case 1 -> Items.BEEF;
			case 2 -> Items.PORKCHOP;
			case 3 -> Items.CHICKEN;
			case 4 -> Items.MUTTON;
			case 5 -> Items.RABBIT;
			case 6 -> Items.COD;
			case 7 -> Items.SALMON;
			case 8 -> Items.POTATO;
			case 9 -> SpiceFeature.CORN;
			case 10 -> SpiceFeature.YELLOW_SWEET_POTATO;
			case 11 -> SpiceFeature.PURPLE_SWEET_POTATO;
			case 12 -> SpiceFeature.WHITE_SWEET_POTATO;
			case 13 -> SpiceFeature.HONEY_SWEET_POTATO;
			case 14 -> SpiceFeature.LEAN_PORK;
			case 15 -> SpiceFeature.PORK_FAT;
			case 16 -> SpiceFeature.CORN;
			case 17 -> SpiceFeature.WHITE_RICE;
			case 18 -> SpiceFeature.TOFU;
			case 19 -> SpiceFeature.PEANUT_KERNEL;
			case 20 -> SpiceFeature.RAW_SHRIMP_CHILI_SALT;
			default -> Items.AIR;
		};
		if (code == 18) return cooked ? TofuItem.createFried(1) : TofuItem.createRaw(1);
		return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, FryingPanBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		boolean heated = CookingPotBlockEntity.isHeated(serverLevel, pos);
		be.panState.tick(serverLevel, pos.getX() + 0.5, pos.getY() + 0.16, pos.getZ() + 0.5, heated, be::sync, be::setChanged);
	}

	public void sync() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		panState.load(input, "PanSlot", "PanTick");
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		panState.save(output, "PanSlot", "PanTick");
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		panState.load(tag, "PanSlot", "PanTick");
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		panState.save(tag, "PanSlot", "PanTick");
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

	/**
	 * Reusable 4-slot pan cooking state shared by standalone FryingPanBlock and TeaCart stove.
	 */
	public static final class PanState {
		private final int[] codes = new int[MAX_SLOTS];
		private final int[] ticks = new int[MAX_SLOTS];
		private boolean hasLardOil = false;
		private boolean hasFryingOil = false;
		private boolean fryingScallion = false;
		private int scallionTicks = 0;
		private boolean hasScallionOil = false;

		public boolean hasLardOil() { return hasLardOil; }
		public void setHasLardOil(boolean hasOil) { this.hasLardOil = hasOil; }
		public boolean hasFryingOil() { return hasFryingOil; }
		public boolean isFryingScallion() { return fryingScallion; }
		public boolean hasScallionOil() { return hasScallionOil; }

		public boolean pourFryingOil() {
			if (!isEmpty() || hasLardOil || hasFryingOil || fryingScallion || hasScallionOil) return false;
			hasFryingOil = true;
			return true;
		}

		public boolean startScallionOilFry() {
			if (!hasFryingOil || fryingScallion || hasScallionOil) return false;
			fryingScallion = true;
			scallionTicks = 0;
			return true;
		}

		public boolean scoopScallionOil() {
			if (!hasScallionOil) return false;
			hasScallionOil = false;
			hasFryingOil = false;
			fryingScallion = false;
			scallionTicks = 0;
			return true;
		}

		public boolean isEmpty() {
			for (int c : codes) {
				if (c > 0) return false;
			}
			return true;
		}

		public int getCount() {
			int n = 0;
			for (int c : codes) {
				if (c > 0) n++;
			}
			return n;
		}

		public boolean tryAdd(ItemStack stack) {
			int code = getFoodCode(stack);
			if (code == 0) return false;
			for (int i = 0; i < MAX_SLOTS; i++) {
				if (codes[i] == 0) {
					codes[i] = code;
					ticks[i] = stack.is(SpiceFeature.ROASTED_CORN) ? FRY_TICKS : 0;
					return true;
				}
			}
			return false;
		}

		public boolean hasBrushableCorn() {
			for (int i = 0; i < MAX_SLOTS; i++) {
				if (codes[i] == 9) return true;
			}
			return false;
		}

		public boolean tryBrushCorn() {
			int best = -1;
			int bestTicks = -1;
			for (int i = 0; i < MAX_SLOTS; i++) {
				if (codes[i] == 9 && ticks[i] > bestTicks) {
					bestTicks = ticks[i];
					best = i;
				}
			}
			if (best < 0) return false;
			codes[best] = 16;
			return true;
		}

		public boolean tryTakeRoastedShrimpSalt() {
			for (int i = MAX_SLOTS - 1; i >= 0; i--) {
				if (codes[i] == 20 && ticks[i] >= FRY_TICKS) {
					codes[i] = 0;
					ticks[i] = 0;
					return true;
				}
			}
			return false;
		}

		public ItemStack tryTakeOne() {
			int best = -1;
			for (int i = MAX_SLOTS - 1; i >= 0; i--) {
				if (codes[i] > 0) {
					if (ticks[i] >= FRY_TICKS) {
						best = i;
						break;
					}
					if (best == -1) {
						best = i;
					}
				}
			}
			if (best == -1) return ItemStack.EMPTY;
			ItemStack out = toStackForTicks(codes[best], ticks[best]);
			codes[best] = 0;
			ticks[best] = 0;
			return out;
		}

		public ItemStack getDisplayStack(int slot) {
			if (slot == 0 && (fryingScallion || hasScallionOil)) {
				return new ItemStack(SpiceFeature.CHOPPED_SCALLION);
			}
			if (slot < 0 || slot >= MAX_SLOTS || codes[slot] <= 0) return ItemStack.EMPTY;
			return toStackForTicks(codes[slot], ticks[slot]);
		}

		public List<ItemStack> drainAll() {
			List<ItemStack> out = new ArrayList<>();
			for (int i = 0; i < MAX_SLOTS; i++) {
				if (codes[i] > 0) {
					out.add(toStackForTicks(codes[i], ticks[i]));
					codes[i] = 0;
					ticks[i] = 0;
				}
			}
			return out;
		}

		public void resetAll() {
			for (int i = 0; i < MAX_SLOTS; i++) {
				codes[i] = 0;
				ticks[i] = 0;
			}
			hasLardOil = false;
			hasFryingOil = false;
			fryingScallion = false;
			scallionTicks = 0;
			hasScallionOil = false;
		}

		public void tick(
				ServerLevel serverLevel,
				double px,
				double py,
				double pz,
				boolean heated,
				Runnable onMajorChange,
				Runnable onDirty
		) {
			if (!heated) return;
			if (fryingScallion && !hasScallionOil) {
				scallionTicks++;
				if (serverLevel.getGameTime() % 12L == 0L) {
					serverLevel.sendParticles(ParticleTypes.SMOKE, px, py + 0.05, pz, 2, 0.12, 0.02, 0.12, 0.01);
				}
				if (serverLevel.getGameTime() % 32L == 0L) {
					serverLevel.playSound(null, BlockPos.containing(px, py, pz),
							SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.35f, 1.45f);
				}
				if (scallionTicks >= SCALLION_FRY_TICKS) {
					fryingScallion = false;
					hasScallionOil = true;
					BlockPos soundPos = BlockPos.containing(px, py, pz);
					serverLevel.playSound(null, soundPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25f, 1.55f);
					serverLevel.playSound(null, soundPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.45f, 1.25f);
					serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py + 0.08, pz, 5, 0.14, 0.06, 0.14, 0.02);
					onMajorChange.run();
				} else {
					onDirty.run();
				}
				return;
			}
			if (isEmpty()) return;
			boolean anyCooking = false;
			boolean anyFinished = false;
			boolean anyBurnt = false;
			for (int i = 0; i < MAX_SLOTS; i++) {
				int limit = (codes[i] == 17) ? RICE_BURN_TICKS : FRY_TICKS;
				if (codes[i] > 0 && ticks[i] < limit) {
					anyCooking = true;
					ticks[i]++;
					if (ticks[i] == FRY_TICKS) {
						anyFinished = true;
						if (codes[i] == 15) {
							hasLardOil = true;
						}
					} else if (codes[i] == 17 && ticks[i] == RICE_BURN_TICKS) {
						anyBurnt = true;
					}
				}
			}
			if (anyBurnt) {
				BlockPos soundPos = BlockPos.containing(px, py, pz);
				serverLevel.playSound(null, soundPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.55f, 0.75f);
				serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, px, py + 0.1, pz, 8, 0.14, 0.08, 0.14, 0.02);
				onMajorChange.run();
			}
			if (anyCooking && serverLevel.getGameTime() % 14L == 0L) {
				serverLevel.sendParticles(ParticleTypes.SMOKE, px, py + 0.04, pz, 2, 0.14, 0.02, 0.14, 0.01);
			}
			if (anyCooking && serverLevel.getGameTime() % 38L == 0L) {
				serverLevel.playSound(null, BlockPos.containing(px, py, pz),
						SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.35f, 1.35f);
			}
			if (anyFinished) {
				BlockPos soundPos = BlockPos.containing(px, py, pz);
				serverLevel.playSound(null, soundPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25f, 1.5f);
				serverLevel.playSound(null, soundPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.42f, 1.2f);
				serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py + 0.08, pz, 4, 0.14, 0.06, 0.14, 0.02);
				onMajorChange.run();
			} else if (anyCooking) {
				onDirty.run();
			}
		}

		//? if >=1.21.6 {
		public void load(ValueInput input, String codePrefix, String tickPrefix) {
			for (int i = 0; i < MAX_SLOTS; i++) {
				codes[i] = input.getIntOr(codePrefix + i, 0);
				ticks[i] = input.getIntOr(tickPrefix + i, 0);
			}
			hasLardOil = input.getBooleanOr(codePrefix + "HasOil", false);
			hasFryingOil = input.getBooleanOr(codePrefix + "HasFryOil", false);
			fryingScallion = input.getBooleanOr(codePrefix + "FryScallion", false);
			scallionTicks = input.getIntOr(codePrefix + "ScallionTicks", 0);
			hasScallionOil = input.getBooleanOr(codePrefix + "HasScallionOil", false);
		}

		public void save(ValueOutput output, String codePrefix, String tickPrefix) {
			for (int i = 0; i < MAX_SLOTS; i++) {
				output.putInt(codePrefix + i, codes[i]);
				output.putInt(tickPrefix + i, ticks[i]);
			}
			output.putBoolean(codePrefix + "HasOil", hasLardOil);
			output.putBoolean(codePrefix + "HasFryOil", hasFryingOil);
			output.putBoolean(codePrefix + "FryScallion", fryingScallion);
			output.putInt(codePrefix + "ScallionTicks", scallionTicks);
			output.putBoolean(codePrefix + "HasScallionOil", hasScallionOil);
		}
		//?} else {
		/*public void load(CompoundTag tag, String codePrefix, String tickPrefix) {
			for (int i = 0; i < MAX_SLOTS; i++) {
				codes[i] = ModRegistry.getInt(tag, codePrefix + i, 0);
				ticks[i] = ModRegistry.getInt(tag, tickPrefix + i, 0);
			}
			hasLardOil = ModRegistry.getBool(tag, codePrefix + "HasOil", false);
			hasFryingOil = ModRegistry.getBool(tag, codePrefix + "HasFryOil", false);
			fryingScallion = ModRegistry.getBool(tag, codePrefix + "FryScallion", false);
			scallionTicks = ModRegistry.getInt(tag, codePrefix + "ScallionTicks", 0);
			hasScallionOil = ModRegistry.getBool(tag, codePrefix + "HasScallionOil", false);
		}

		public void save(CompoundTag tag, String codePrefix, String tickPrefix) {
			for (int i = 0; i < MAX_SLOTS; i++) {
				tag.putInt(codePrefix + i, codes[i]);
				tag.putInt(tickPrefix + i, ticks[i]);
			}
			tag.putBoolean(codePrefix + "HasOil", hasLardOil);
			tag.putBoolean(codePrefix + "HasFryOil", hasFryingOil);
			tag.putBoolean(codePrefix + "FryScallion", fryingScallion);
			tag.putInt(codePrefix + "ScallionTicks", scallionTicks);
			tag.putBoolean(codePrefix + "HasScallionOil", hasScallionOil);
		}
		*///?}
	}
}
