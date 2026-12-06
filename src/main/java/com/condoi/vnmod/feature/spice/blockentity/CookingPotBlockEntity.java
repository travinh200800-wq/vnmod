package com.condoi.vnmod.feature.spice.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock.PotStage;
import com.condoi.vnmod.feature.spice.block.FirewoodPileBlock;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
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
 * BlockEntity for Vietnamese Aluminum Cooking Pot (Nồi):
 * - Fill with cold or boiling water (Bucket, Water Jug, Teapot, or Thermos) -> put up to 4 raw sweet potatoes
 *   -> place above Campfire, Fire, Magma, lit Firewood Pile, or Tea Cart stove -> boils in 12s (240 ticks;
 *   6s if started with pre-boiled water) into Boiled Sweet Potatoes (never burns!).
 * - Plain cold water also boils into Boiling Water in 5s (100 ticks) and can be scooped into a Teapot or Thermos!
 */
public class CookingPotBlockEntity extends BlockEntity {
	public static final int MAX_SLOTS = 16;
	public static final int MAX_PORK_SKIN = 16;
	public static final int MAX_SWEET_POTATO = 8;
	public static final int MAX_CORN = 6;
	public static final int WATER_BOIL_TICKS = 100; // 5 seconds to boil plain water
	public static final int BOIL_TICKS = 240; // 12 seconds to boil tender sweet potatoes

	private final PotState potState = new PotState();

	public CookingPotBlockEntity(BlockPos pos, BlockState state) {
		super(SpiceFeature.COOKING_POT_BE, pos, state);
	}

	public PotState getPotState() {
		if (level != null) {
			BlockState state = getBlockState();
			if (state.hasProperty(CookingPotBlock.STAGE)) {
				potState.syncStageFromBlock(state.getValue(CookingPotBlock.STAGE));
			}
		}
		return potState;
	}

	public int getItemCount() {
		return getPotState().getItemCount();
	}

	public boolean isEmpty() {
		return getPotState().isEmpty();
	}

	public boolean isCooked() {
		return getPotState().isCooked();
	}

	public boolean isBoilingWater() {
		return getPotState().isBoilingWater();
	}

	public ItemStack getDisplayStack(int slot) {
		return getPotState().getDisplayStack(slot);
	}

	public boolean tryAddPotato(ItemStack stack) {
		boolean added = getPotState().tryAddPotato(stack);
		if (added) {
			setChanged();
			sync();
		}
		return added;
	}

	public ItemStack tryTakeOne() {
		ItemStack out = getPotState().tryTakeOne();
		if (!out.isEmpty()) {
			setChanged();
			sync();
		}
		return out;
	}

	public List<ItemStack> drainAll() {
		List<ItemStack> list = getPotState().drainAll();
		setChanged();
		return list;
	}

	public static int getMaxCapacityForCode(int code) {
		return switch (code) {
			case 6, 7, 9, 10, 11, 12, 15, 16, 17 -> MAX_PORK_SKIN;
			case 5 -> MAX_CORN;
			case 13, 14 -> 1;
			case 1, 2, 3, 4 -> MAX_SWEET_POTATO;
			default -> MAX_SWEET_POTATO;
		};
	}

	public static String getContentNameKey(int code) {
		return switch (code) {
			case 6 -> "message.vnmod.cooking_pot.item.pork_skin";
			case 7 -> "message.vnmod.cooking_pot.item.raw_salt";
			case 9 -> "message.vnmod.cooking_pot.item.soybean";
			case 10 -> "message.vnmod.cooking_pot.item.glass_noodles";
			case 11 -> "message.vnmod.cooking_pot.item.broken_rice";
			case 12 -> "message.vnmod.cooking_pot.item.egg_meatloaf";
			case 13 -> "message.vnmod.cooking_pot.item.ground_chili";
			case 14 -> "message.vnmod.cooking_pot.item.rice_flour";
			case 15 -> "message.vnmod.cooking_pot.item.raw_shrimp";
			case 16 -> "message.vnmod.cooking_pot.item.raw_msg";
			case 17 -> "message.vnmod.cooking_pot.item.peanut";
			case 5 -> "message.vnmod.cooking_pot.item.corn";
			case 1, 2, 3, 4 -> "message.vnmod.cooking_pot.item.sweet_potato";
			default -> "message.vnmod.cooking_pot.item.generic";
		};
	}

	public static int getPotItemCode(ItemStack stack) {
		if (stack.is(SpiceFeature.PORK_SKIN)) {
			return 6;
		}
		if (stack.is(SpiceFeature.RAW_SALT)) {
			return 7;
		}
		if (stack.is(SpiceFeature.GROUND_SOYBEAN)) {
			return 9;
		}
		if (stack.is(SpiceFeature.GLASS_NOODLES)) {
			return 10;
		}
		if (stack.is(SpiceFeature.BROKEN_RICE)) {
			return 11;
		}
		if (stack.is(SpiceFeature.RAW_EGG_MEATLOAF)) {
			return 12;
		}
		if (stack.is(SpiceFeature.GROUND_CHILI)) {
			return 13;
		}
		if (stack.is(SpiceFeature.RICE_FLOUR)) {
			return 14;
		}
		if (stack.is(SpiceFeature.RAW_SHRIMP)) {
			return 15;
		}
		if (stack.is(SpiceFeature.RAW_MSG)) {
			return 16;
		}
		if (stack.is(SpiceFeature.PEANUT)) {
			return 17;
		}
		return FirewoodPileBlockEntity.getTypeCode(stack);
	}

	public static ItemStack toResultStack(int code, boolean isBoiled) {
		if (isBoiled) {
			Item item = switch (code) {
				case 1 -> SpiceFeature.BOILED_YELLOW_SWEET_POTATO;
				case 2 -> SpiceFeature.BOILED_PURPLE_SWEET_POTATO;
				case 3 -> SpiceFeature.BOILED_WHITE_SWEET_POTATO;
				case 4 -> SpiceFeature.BOILED_HONEY_SWEET_POTATO;
				case 5 -> SpiceFeature.BOILED_CORN;
				case 6 -> SpiceFeature.BOILED_PORK_SKIN;
				case 7 -> SpiceFeature.COARSE_SALT;
				case 10 -> SpiceFeature.COOKED_GLASS_NOODLES;
				case 11 -> SpiceFeature.COOKED_BROKEN_RICE;
				case 12 -> SpiceFeature.STEAMED_EGG_MEATLOAF;
				default -> SpiceFeature.BOILED_YELLOW_SWEET_POTATO;
			};
			if (code == 9) {
				return KitchenJarItem.createSoyMilkJar(KitchenJarItem.SOY_MILK_MAX_USES);
			}
			if (code == 13) {
				return KitchenJarItem.createChiliSauceJar(KitchenJarItem.CHILI_SAUCE_MAX_USES);
			}
			if (code == 14) {
				return new ItemStack(SpiceFeature.WET_RICE_PAPER, 2);
			}
			if (code == 15) {
				return new ItemStack(SpiceFeature.BOILED_SHRIMP, 1);
			}
			if (code == 16) {
				return new ItemStack(SpiceFeature.MSG, 2);
			}
			if (code == 17) {
				return new ItemStack(SpiceFeature.BOILED_PEANUT, 1);
			}
			return new ItemStack(item);
		}
		Item raw = switch (code) {
			case 1 -> SpiceFeature.YELLOW_SWEET_POTATO;
			case 2 -> SpiceFeature.PURPLE_SWEET_POTATO;
			case 3 -> SpiceFeature.WHITE_SWEET_POTATO;
			case 4 -> SpiceFeature.HONEY_SWEET_POTATO;
			case 5 -> SpiceFeature.CORN;
			case 6 -> SpiceFeature.PORK_SKIN;
			case 7 -> SpiceFeature.RAW_SALT;
			case 9 -> SpiceFeature.GROUND_SOYBEAN;
			case 10 -> SpiceFeature.GLASS_NOODLES;
			case 11 -> SpiceFeature.BROKEN_RICE;
			case 12 -> SpiceFeature.RAW_EGG_MEATLOAF;
			case 13 -> SpiceFeature.GROUND_CHILI;
			case 14 -> SpiceFeature.RICE_FLOUR;
			case 15 -> SpiceFeature.RAW_SHRIMP;
			case 16 -> SpiceFeature.RAW_MSG;
			case 17 -> SpiceFeature.PEANUT;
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
			return below.getValue(FirewoodPileBlock.STAGE).isHot();
		}
		return false;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, CookingPotBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		PotState pot = be.getPotState();
		PotStage prevStage = state.getValue(CookingPotBlock.STAGE);
		pot.syncStageFromBlock(prevStage);
		boolean heated = isHeated(serverLevel, pos);
		boolean hasLid = state.hasProperty(CookingPotBlock.LID) && state.getValue(CookingPotBlock.LID);
		Runnable onMajor = () -> {
			be.setChanged();
			if (pot.getStage() != prevStage) {
				serverLevel.setBlock(pos, state.setValue(CookingPotBlock.STAGE, pot.getStage()), Block.UPDATE_ALL);
			} else {
				be.sync();
			}
		};
		pot.tick(serverLevel, pos.getX() + 0.5, pos.getY() + 0.42, pos.getZ() + 0.5, heated, onMajor, be::setChanged);
		if (hasLid && heated && serverLevel.getGameTime() % 2L == 0L && pot.getStage() != PotStage.READY) {
			pot.tick(serverLevel, pos.getX() + 0.5, pos.getY() + 0.42, pos.getZ() + 0.5, true, onMajor, be::setChanged);
		}
	}

	public void sync() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	public ItemStack toItemStack() {
		ItemStack stack = new ItemStack(SpiceFeature.COOKING_POT_ITEM);
		PotState pot = getPotState();
		if (pot.getStage() == PotStage.WATER && pot.isEmpty()) {
			if (pot.isBoilingWater()) {
				CookingPotItem.setHasBoilingWater(stack, true);
			} else {
				CookingPotItem.setHasWater(stack, true);
			}
		}
		return stack;
	}

	//? if >=1.21.5 {
	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		applyComponentsFromCustomData(components.get(DataComponents.CUSTOM_DATA));
	}
	//?} else {
	/*@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
		super.applyImplicitComponents(components);
		applyComponentsFromCustomData(components.get(DataComponents.CUSTOM_DATA));
	}
	*///?}

	private void applyComponentsFromCustomData(CustomData data) {
		if (data != null) {
			CompoundTag tag = data.copyTag();
			boolean boiling = ModRegistry.getBool(tag, "BoilingWater", false);
			boolean cold = ModRegistry.getBool(tag, "Water", false);
			if (boiling || cold) {
				potState.fillWater(boiling);
			}
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		PotState pot = getPotState();
		if (pot.getStage() == PotStage.WATER && pot.isEmpty()) {
			CompoundTag tag = new CompoundTag();
			if (pot.isBoilingWater()) {
				tag.putBoolean("BoilingWater", true);
			} else {
				tag.putBoolean("Water", true);
			}
			builder.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		}
	}

	//? if >=1.21.5 {
	@Override
	//?}
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			for (ItemStack drop : potState.drainAll()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
			}
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		potState.load(input, "BoilProgress", "Cooked", "BoilingWater", "PotStage", "Slot");
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		potState.save(output, "BoilProgress", "Cooked", "BoilingWater", "PotStage", "Slot");
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		potState.load(tag, "BoilProgress", "Cooked", "BoilingWater", "PotStage", "Slot");
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		potState.save(tag, "BoilProgress", "Cooked", "BoilingWater", "PotStage", "Slot");
	}
	*///?}

	/**
	 * Shared pot state used by both standalone {@link CookingPotBlockEntity} and the Tea Cart stove.
	 */
	public static final class PotState {
		private PotStage stage = PotStage.EMPTY;
		private boolean boilingWater = false;
		public static final int FLAG_GARLIC = 1;
		public static final int FLAG_TOMATO = 2;
		public static final int FLAG_SALT = 4;
		public static final int FLAG_SUGAR = 8;
		public static final int ALL_CHILI_FLAGS = 15;
		public static final int RICE_PAPER_TICKS = 80;
		private int boilProgress = 0;
		private int chiliFlags = 0;
		private boolean shrimpSalted = false;
		private boolean cooked = false;
		private final int[] slots = new int[MAX_SLOTS];

		public void syncStageFromBlock(PotStage blockStage) {
			this.stage = blockStage;
		}

		public PotStage getStage() {
			return stage;
		}

		public boolean isBoilingWater() {
			return boilingWater;
		}

		public int getBoilProgress() {
			return boilProgress;
		}

		public boolean isCooked() {
			return cooked;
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

		public int getPrimaryCode() {
			for (int s : slots) {
				if (s > 0) return s;
			}
			return 0;
		}

		public int getCurrentMaxCapacity() {
			int primary = getPrimaryCode();
			return primary > 0 ? getMaxCapacityForCode(primary) : MAX_SLOTS;
		}

		public int getWaterBoilPercent() {
			return boilingWater ? 100 : Math.min(100, Math.round(boilProgress * 100.0f / WATER_BOIL_TICKS));
		}

		public int getCookPercent() {
			int target = getPrimaryCode() == 14 ? RICE_PAPER_TICKS : BOIL_TICKS;
			return cooked ? 100 : Math.min(100, Math.round(boilProgress * 100.0f / target));
		}

		public boolean isShrimpSalted() { return shrimpSalted; }
		public void markShrimpSalted() { this.shrimpSalted = true; }

		public boolean isChiliReadyToSimmer() {
			return chiliFlags == ALL_CHILI_FLAGS;
		}

		public boolean tryAddChiliSeasoning(ItemStack stack) {
			if (cooked || getPrimaryCode() != 13) return false;
			int bit = 0;
			if (stack.is(SpiceFeature.MINCED_GARLIC)) bit = FLAG_GARLIC;
			else if (stack.is(SpiceFeature.SLICED_TOMATO)) bit = FLAG_TOMATO;
			else if (stack.is(SpiceFeature.SALT)) bit = FLAG_SALT;
			else if (stack.is(Items.SUGAR)) bit = FLAG_SUGAR;
			if (bit == 0 || (chiliFlags & bit) != 0) return false;
			chiliFlags |= bit;
			return true;
		}

		public String getMissingChiliText() {
			List<String> miss = new ArrayList<>();
			if ((chiliFlags & FLAG_GARLIC) == 0) miss.add("Tỏi Băm");
			if ((chiliFlags & FLAG_TOMATO) == 0) miss.add("Cà Chua Cắt Lát");
			if ((chiliFlags & FLAG_SALT) == 0) miss.add("Muối");
			if ((chiliFlags & FLAG_SUGAR) == 0) miss.add("Đường");
			return String.join(", ", miss);
		}

		public ItemStack getDisplayStack(int slot) {
			if (slot < 0 || slot >= MAX_SLOTS || slots[slot] <= 0) {
				return ItemStack.EMPTY;
			}
			if (slots[slot] == 14 || (cooked && (slots[slot] == 9 || slots[slot] == 13))) {
				return ItemStack.EMPTY;
			}
			return toResultStack(slots[slot], cooked);
		}

		public void fillWater(boolean boiling) {
			this.stage = PotStage.WATER;
			this.boilingWater = boiling;
			this.boilProgress = 0;
			this.cooked = false;
		}

		public void clearWater() {
			this.stage = PotStage.EMPTY;
			this.boilingWater = false;
			this.boilProgress = 0;
			this.cooked = false;
		}

		public boolean tryAddPotato(ItemStack stack) {
			if (cooked || (stage != PotStage.WATER && stage != PotStage.BOILING)) {
				return false;
			}
			int code = getPotItemCode(stack);
			if (code == 0) {
				return false;
			}
			boolean wasEmpty = isEmpty();
			int cap = wasEmpty ? getMaxCapacityForCode(code) : Math.min(getCurrentMaxCapacity(), getMaxCapacityForCode(code));
			if (getItemCount() >= cap) {
				return false;
			}
			for (int i = 0; i < cap; i++) {
				if (slots[i] == 0) {
					slots[i] = code;
					if (wasEmpty) {
						// Pre-boiled water cuts boiling time in half
						boilProgress = boilingWater ? (BOIL_TICKS / 2) : 0;
						boilingWater = false;
					} else {
						boilProgress = Math.max(0, boilProgress - 40);
					}
					stage = PotStage.BOILING;
					return true;
				}
			}
			return false;
		}

		public ItemStack tryTakeOne() {
			for (int i = MAX_SLOTS - 1; i >= 0; i--) {
				if (slots[i] > 0) {
					ItemStack out = (cooked && slots[i] == 15 && shrimpSalted) ? new ItemStack(SpiceFeature.BOILED_SHRIMP, 2) : toResultStack(slots[i], cooked);
					slots[i] = 0;
					if (isEmpty()) {
						boolean wasRicePaper = (stage == PotStage.RICE_PAPER_READY);
						stage = wasRicePaper ? PotStage.WATER
								: ((stage == PotStage.READY || stage == PotStage.DRY_SALT || stage == PotStage.SOY_MILK || stage == PotStage.BROKEN_RICE || stage == PotStage.CHILI_SAUCE || cooked) ? PotStage.EMPTY : PotStage.WATER);
						cooked = false;
						boilProgress = 0;
						boilingWater = wasRicePaper;
						chiliFlags = 0;
						shrimpSalted = false;
					}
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
			boilingWater = false;
			chiliFlags = 0;
						shrimpSalted = false;
			stage = PotStage.EMPTY;
			return list;
		}

		public void resetAll() {
			for (int i = 0; i < MAX_SLOTS; i++) {
				slots[i] = 0;
			}
			cooked = false;
			boilProgress = 0;
			boilingWater = false;
			chiliFlags = 0;
						shrimpSalted = false;
			stage = PotStage.EMPTY;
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
			if (stage == PotStage.WATER && isEmpty()) {
				if (!heated) {
					return;
				}
				if (boilingWater) {
					if (serverLevel.getGameTime() % 20L == 0L) {
						serverLevel.sendParticles(ParticleTypes.CLOUD, px, py + 0.08, pz, 1, 0.08, 0.04, 0.08, 0.015);
					}
					return;
				}
				boilProgress++;
				if (boilProgress % 16 == 0) {
					serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, px, py, pz, 2, 0.12, 0.02, 0.12, 0.01);
				}
				if (boilProgress >= WATER_BOIL_TICKS) {
					boilProgress = 0;
					boilingWater = true;
					BlockPos boilPos = BlockPos.containing(px, py, pz);
					serverLevel.playSound(null, boilPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.22f, 1.55f);
					serverLevel.playSound(null, boilPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.38f, 1.25f);
					serverLevel.sendParticles(ParticleTypes.CLOUD, px, py + 0.08, pz, 4, 0.10, 0.04, 0.10, 0.02);
					onMajorChange.run();
				} else {
					onDirty.run();
				}
				return;
			}

			if (stage != PotStage.BOILING || isEmpty() || cooked || !heated) {
				return;
			}
			int activeCode = getPrimaryCode();
			if (activeCode == 13 && chiliFlags != ALL_CHILI_FLAGS) {
				return; // Wait until Minced Garlic, Sliced Tomato, Salt, and Sugar are all added!
			}

			boilProgress++;
			if (serverLevel.getGameTime() % 14L == 0L) {
				serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, px, py, pz, 3, 0.14, 0.03, 0.14, 0.01);
				serverLevel.sendParticles(ParticleTypes.CLOUD, px, py + 0.08, pz, 1, 0.10, 0.05, 0.10, 0.02);
			}
			if (serverLevel.getGameTime() % 42L == 0L) {
				serverLevel.playSound(null, BlockPos.containing(px, py, pz), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.20f, 1.15f);
			}

			int targetTicks = (activeCode == 14) ? RICE_PAPER_TICKS : BOIL_TICKS;
			if (boilProgress >= targetTicks) {
				cooked = true;
				boilingWater = false;
				int pcode = activeCode;
				if (pcode == 13) {
					// 1 full authentic Chili Sauce batch yields 4 squeeze bottles / jars!
					for (int i = 0; i < 4; i++) slots[i] = 13;
				}
				stage = (pcode == 7 || pcode == 16) ? PotStage.DRY_SALT : (pcode == 9 ? PotStage.SOY_MILK : (pcode == 11 ? PotStage.BROKEN_RICE : (pcode == 13 ? PotStage.CHILI_SAUCE : (pcode == 14 ? PotStage.RICE_PAPER_READY : PotStage.READY))));
				BlockPos soundPos = BlockPos.containing(px, py, pz);
				serverLevel.playSound(null, soundPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.28f, 1.45f);
				serverLevel.playSound(null, soundPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.48f, 1.12f);
				serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py + 0.10, pz, 6, 0.15, 0.08, 0.15, 0.02);
				onMajorChange.run();
			} else {
				onDirty.run();
			}
		}

		//? if >=1.21.6 {
		public void load(ValueInput input, String progKey, String cookedKey, String boilingKey, String stageKey, String slotPrefix) {
			boilProgress = input.getIntOr(progKey, 0);
			cooked = input.getBooleanOr(cookedKey, false);
			boilingWater = input.getBooleanOr(boilingKey, false);
			stage = parseStage(input.getStringOr(stageKey, ""));
			chiliFlags = input.getIntOr(slotPrefix + "ChiliFlags", 0);
			shrimpSalted = input.getBooleanOr(slotPrefix + "ShrimpSalted", false);
			for (int i = 0; i < MAX_SLOTS; i++) {
				slots[i] = input.getIntOr(slotPrefix + i, 0);
			}
		}

		public void save(ValueOutput output, String progKey, String cookedKey, String boilingKey, String stageKey, String slotPrefix) {
			output.putInt(progKey, boilProgress);
			output.putBoolean(cookedKey, cooked);
			output.putBoolean(boilingKey, boilingWater);
			output.putString(stageKey, stage.getSerializedName());
			output.putInt(slotPrefix + "ChiliFlags", chiliFlags);
			output.putBoolean(slotPrefix + "ShrimpSalted", shrimpSalted);
			for (int i = 0; i < MAX_SLOTS; i++) {
				output.putInt(slotPrefix + i, slots[i]);
			}
		}
		//?} else {
		/*public void load(CompoundTag tag, String progKey, String cookedKey, String boilingKey, String stageKey, String slotPrefix) {
			boilProgress = ModRegistry.getInt(tag, progKey, 0);
			cooked = ModRegistry.getBool(tag, cookedKey, false);
			boilingWater = ModRegistry.getBool(tag, boilingKey, false);
			stage = parseStage(ModRegistry.getString(tag, stageKey, ""));
			chiliFlags = ModRegistry.getInt(tag, slotPrefix + "ChiliFlags", 0);
			shrimpSalted = ModRegistry.getBool(tag, slotPrefix + "ShrimpSalted", false);
			for (int i = 0; i < MAX_SLOTS; i++) {
				slots[i] = ModRegistry.getInt(tag, slotPrefix + i, 0);
			}
		}

		public void save(CompoundTag tag, String progKey, String cookedKey, String boilingKey, String stageKey, String slotPrefix) {
			tag.putInt(progKey, boilProgress);
			tag.putBoolean(cookedKey, cooked);
			tag.putBoolean(boilingKey, boilingWater);
			tag.putString(stageKey, stage.getSerializedName());
			tag.putInt(slotPrefix + "ChiliFlags", chiliFlags);
			tag.putBoolean(slotPrefix + "ShrimpSalted", shrimpSalted);
			for (int i = 0; i < MAX_SLOTS; i++) {
				tag.putInt(slotPrefix + i, slots[i]);
			}
		}
		*///?}

		private static PotStage parseStage(String name) {
			for (PotStage value : PotStage.values()) {
				if (value.getSerializedName().equals(name)) {
					return value;
				}
			}
			return PotStage.EMPTY;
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
