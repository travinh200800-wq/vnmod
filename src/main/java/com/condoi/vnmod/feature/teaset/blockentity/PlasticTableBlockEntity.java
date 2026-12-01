package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.core.util.ItemContainerHelper;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.AluminumTeapotBlock;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.MixOutcome;
import com.condoi.vnmod.feature.teaset.block.PlateBlock;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.TeacupItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.tobacco.blockentity.TobaccoJarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

/**
 * BlockEntity for each half of the 2-block red plastic table (Bàn Nhựa Đỏ 2 Block).
 * Supports either a full Tea Tray setup (tray + teapot + up to 8 cups/glasses)
 * OR a tabletop prop (Plate with seeds/glass, 20L Water Jug, Thermos, Bamboo Pipe, Tobacco Jar, Tea Box, Teapot)
 * paired with up to 4 direct tabletop glasses or teacups.
 */
public class PlasticTableBlockEntity extends BlockEntity {
	public static final int MAX_CUPS = TeaTrayStorage.MAX_CUPS;
	public static final int MAX_DIRECT_DRINKS = 4;

	private static final int TRAY_SLOT = 0;
	private static final int TEAPOT_SLOT = 1;
	private static final int FIRST_CUP_SLOT = 2;
	private static final int PROP_SLOT = 10;
	private static final int PLATE_EXTRA_SLOT = 11;
	private static final int TOTAL_SLOTS = 12;

	private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
	private final TeaTrayStorage storage = new TeaTrayStorage(items, TEAPOT_SLOT, FIRST_CUP_SLOT);

	public PlasticTableBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.PLASTIC_TABLE_BE, pos, state);
	}

	public TeaTrayStorage getStorage() {
		return storage;
	}

	public boolean hasTray() {
		return !items.get(TRAY_SLOT).isEmpty();
	}

	public boolean hasProp() {
		return !items.get(PROP_SLOT).isEmpty();
	}

	public ItemStack getPropStack() {
		return items.get(PROP_SLOT);
	}

	public boolean hasPlateProp() {
		return items.get(PROP_SLOT).is(TeaSetFeature.PLATE.asItem());
	}

	public boolean hasWaterJugProp() {
		return items.get(PROP_SLOT).is(TeaSetFeature.WATER_JUG_20L.asItem());
	}

	public boolean hasTeapot() {
		if (hasTray()) {
			return storage.hasTeapot();
		}
		return items.get(PROP_SLOT).is(TeaSetFeature.ALUMINUM_TEAPOT.asItem());
	}

	public ItemStack getDirectDrinkAt(int index) {
		if (index < 0 || index >= MAX_DIRECT_DRINKS) {
			return ItemStack.EMPTY;
		}
		return items.get(FIRST_CUP_SLOT + index);
	}

	public int getDirectDrinkCount() {
		int c = 0;
		for (int i = 0; i < MAX_DIRECT_DRINKS; i++) {
			if (!items.get(FIRST_CUP_SLOT + i).isEmpty()) {
				c++;
			}
		}
		return c;
	}

	public int getCupCount() {
		return hasTray() ? storage.getCupCount() : getDirectDrinkCount();
	}

	public boolean hasPlateSeeds() {
		return hasPlateProp() && items.get(PLATE_EXTRA_SLOT).is(TeaSetFeature.SUNFLOWER_SEEDS);
	}

	public int getPlateSeedCount() {
		return hasPlateSeeds() ? items.get(PLATE_EXTRA_SLOT).getCount() : 0;
	}

	public boolean hasPlateGlassCup() {
		return hasPlateProp() && items.get(PLATE_EXTRA_SLOT).is(TeaSetFeature.GLASS_CUP.asItem());
	}

	public ItemStack getPlateGlassCup() {
		return hasPlateGlassCup() ? items.get(PLATE_EXTRA_SLOT) : ItemStack.EMPTY;
	}

	public boolean hasBrewedTea() {
		if (hasTray()) {
			return storage.hasBrewedTea();
		}
		return hasTeapot() && AluminumTeapotItem.getServings(items.get(PROP_SLOT)) > 0;
	}

	public boolean hasAnyEmptyCup() {
		if (hasTray()) {
			return storage.hasAnyEmptyCup();
		}
		if (hasPlateGlassCup() && GlassCupBlock.canPourHotTea(items.get(PLATE_EXTRA_SLOT), false)) {
			return true;
		}
		for (int i = 0; i < MAX_DIRECT_DRINKS; i++) {
			ItemStack cup = getDirectDrinkAt(i);
			if (cup.isEmpty()) {
				continue;
			}
			if (cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
				if (GlassCupBlock.canPourHotTea(cup, false)) {
					return true;
				}
			} else if (!TeacupItem.isFilled(cup)) {
				return true;
			}
		}
		return false;
	}

	public static boolean isPlaceableProp(ItemStack stack) {
		return stack.is(TeaSetFeature.PLATE.asItem())
				|| stack.is(TeaSetFeature.WATER_JUG_20L.asItem())
				|| stack.is(TeaSetFeature.THERMOS_FLASK.asItem())
				|| stack.is(TeaSetFeature.TEA_BOX.asItem())
				|| stack.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())
				|| stack.is(TobaccoFeature.TOBACCO_JAR)
				|| stack.is(TobaccoFeature.BAMBOO_PIPE);
	}

	public boolean tryPlaceTray(ItemStack source, boolean consume) {
		if (hasTray() || hasProp() || getDirectDrinkCount() > 0 || source.isEmpty()) {
			return false;
		}
		items.set(TRAY_SLOT, source.copyWithCount(1));
		if (consume) {
			source.shrink(1);
		}
		syncTableState();
		return true;
	}

	public boolean tryPlaceProp(ItemStack source, boolean consume) {
		if (hasTray() || hasProp() || source.isEmpty() || !isPlaceableProp(source)) {
			return false;
		}
		items.set(PROP_SLOT, source.copyWithCount(1));
		if (consume) {
			source.shrink(1);
		}
		syncTableState();
		return true;
	}

	public boolean tryPlaceTeapot(ItemStack source, boolean consume) {
		if (hasTray()) {
			if (storage.tryPlaceTeapot(source, consume)) {
				syncTableState();
				return true;
			}
			return false;
		}
		return tryPlaceProp(source, consume);
	}

	public boolean tryPlaceCup(ItemStack source, boolean consume) {
		if (source.isEmpty()) {
			return false;
		}
		if (hasTray()) {
			if (storage.tryPlaceCup(source, consume)) {
				syncTableState();
				return true;
			}
			return false;
		}
		// If empty plate is waiting as prop and no direct glass on it yet, allow placing GlassCup onto plate if desired,
		// otherwise place in direct tabletop drink slots 0..3
		if (hasPlateProp() && !hasPlateSeeds() && !hasPlateGlassCup() && source.is(TeaSetFeature.GLASS_CUP.asItem())) {
			items.set(PLATE_EXTRA_SLOT, GlassCupItem.createStack(GlassCupItem.getIceUses(source), GlassCupItem.getLiquid(source)));
			if (consume) {
				source.shrink(1);
			}
			syncTableState();
			return true;
		}
		for (int i = 0; i < MAX_DIRECT_DRINKS; i++) {
			int slot = FIRST_CUP_SLOT + i;
			if (items.get(slot).isEmpty()) {
				ItemStack placed = source.is(TeaSetFeature.GLASS_CUP.asItem())
						? GlassCupItem.createStack(GlassCupItem.getIceUses(source), GlassCupItem.getLiquid(source))
						: (TeacupItem.isFilled(source) ? TeacupItem.createFilledCup() : new ItemStack(TeaSetFeature.TEACUP));
				items.set(slot, placed);
				if (consume) {
					source.shrink(1);
				}
				syncTableState();
				return true;
			}
		}
		return false;
	}

	public int tryAddPlateSeeds(ItemStack source, boolean consume) {
		if (!hasPlateProp() || hasPlateGlassCup() || !source.is(TeaSetFeature.SUNFLOWER_SEEDS) || source.isEmpty()) {
			return 0;
		}
		ItemStack current = items.get(PLATE_EXTRA_SLOT);
		int space = PlateBlockEntity.MAX_SEEDS - current.getCount();
		if (space <= 0) {
			return 0;
		}
		int move = Math.min(space, source.getCount());
		if (current.isEmpty()) {
			items.set(PLATE_EXTRA_SLOT, new ItemStack(TeaSetFeature.SUNFLOWER_SEEDS, move));
		} else {
			current.grow(move);
		}
		if (consume) {
			source.shrink(move);
		}
		syncTableState();
		return move;
	}

	public boolean tryEatOnePlateSeed() {
		if (!hasPlateSeeds()) {
			return false;
		}
		ItemStack seeds = items.get(PLATE_EXTRA_SLOT);
		seeds.shrink(1);
		if (seeds.isEmpty()) {
			items.set(PLATE_EXTRA_SLOT, ItemStack.EMPTY);
		}
		syncTableState();
		return true;
	}

	public boolean tryMixGlass(
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			ItemStack ingredient
	) {
		if (hasTray()) {
			if (storage.tryMixGlassIngredient(level, pos, player, hand, ingredient)) {
				syncTableState();
				return true;
			}
			return false;
		}

		if (hasPlateGlassCup()) {
			ItemStack cup = items.get(PLATE_EXTRA_SLOT);
			MixOutcome outcome = GlassCupBlock.tryMixIngredient(
					level, pos, player, hand, ingredient,
					GlassCupItem.getIceUses(cup), GlassCupItem.getLiquid(cup));
			if (outcome != null) {
				if (outcome.changed()) {
					items.set(PLATE_EXTRA_SLOT, GlassCupItem.createStack(outcome.iceUses(), outcome.liquid()));
					syncTableState();
				}
				if (!level.isClientSide() && outcome.message() != null && player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(outcome.message(), true);
				}
				return true;
			}
		}

		for (int i = 0; i < MAX_DIRECT_DRINKS; i++) {
			int slot = FIRST_CUP_SLOT + i;
			ItemStack cup = items.get(slot);
			if (cup.isEmpty() || !cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
				continue;
			}
			MixOutcome outcome = GlassCupBlock.tryMixIngredient(
					level, pos, player, hand, ingredient,
					GlassCupItem.getIceUses(cup), GlassCupItem.getLiquid(cup));
			if (outcome == null) {
				return false;
			}
			if (outcome.changed()) {
				items.set(slot, GlassCupItem.createStack(outcome.iceUses(), outcome.liquid()));
				syncTableState();
				if (!level.isClientSide() && outcome.message() != null && player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(outcome.message(), true);
				}
				return true;
			}
		}
		return false;
	}

	public boolean tryPourCups() {
		if (hasTray()) {
			if (storage.tryPourCups()) {
				syncTableState();
				return true;
			}
			return false;
		}
		if (!hasBrewedTea()) {
			return false;
		}
		ItemStack pot = items.get(PROP_SLOT);
		int servings = AluminumTeapotItem.getServings(pot);
		int poured = 0;

		if (hasPlateGlassCup() && servings > 0) {
			ItemStack plateCup = items.get(PLATE_EXTRA_SLOT);
			if (GlassCupBlock.canPourHotTea(plateCup, false)) {
				items.set(PLATE_EXTRA_SLOT, GlassCupBlock.pourHotTeaIntoGlass(plateCup));
				servings--;
				poured++;
			}
		}

		for (int i = 0; i < MAX_DIRECT_DRINKS && servings > 0; i++) {
			int slot = FIRST_CUP_SLOT + i;
			ItemStack cup = items.get(slot);
			if (cup.isEmpty()) {
				continue;
			}
			if (cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
				if (GlassCupBlock.canPourHotTea(cup, false)) {
					items.set(slot, GlassCupBlock.pourHotTeaIntoGlass(cup));
					servings--;
					poured++;
				}
			} else if (!TeacupItem.isFilled(cup)) {
				items.set(slot, TeacupItem.createFilledCup());
				servings--;
				poured++;
			}
		}

		if (poured <= 0) {
			return false;
		}
		AluminumTeapotItem.setServings(pot, servings);
		syncTableState();
		return true;
	}

	public ItemStack tryTakeFilledCup() {
		if (hasTray()) {
			ItemStack taken = storage.tryTakeFilledCup();
			if (!taken.isEmpty()) {
				syncTableState();
			}
			return taken;
		}
		if (hasPlateGlassCup() && GlassCupItem.isDrinkable(items.get(PLATE_EXTRA_SLOT))) {
			ItemStack taken = items.get(PLATE_EXTRA_SLOT);
			items.set(PLATE_EXTRA_SLOT, ItemStack.EMPTY);
			syncTableState();
			return taken;
		}
		for (int i = MAX_DIRECT_DRINKS - 1; i >= 0; i--) {
			int slot = FIRST_CUP_SLOT + i;
			ItemStack cup = items.get(slot);
			if (cup.isEmpty()) {
				continue;
			}
			boolean filled = cup.is(TeaSetFeature.GLASS_CUP.asItem())
					? GlassCupItem.isDrinkable(cup)
					: TeacupItem.isFilled(cup);
			if (filled) {
				items.set(slot, ItemStack.EMPTY);
				syncTableState();
				return cup;
			}
		}
		return ItemStack.EMPTY;
	}

	public TeaTrayStorage.ServedCup tryServeCustomerCup() {
		if (hasTray()) {
			TeaTrayStorage.ServedCup served = storage.tryServeCustomerCup();
			if (served != null) {
				syncTableState();
			}
			return served;
		}

		ItemStack preFilled = tryTakeFilledCup();
		if (!preFilled.isEmpty()) {
			return new TeaTrayStorage.ServedCup(preFilled, true);
		}

		if (hasBrewedTea()) {
			ItemStack pot = items.get(PROP_SLOT);
			int servings = AluminumTeapotItem.getServings(pot);
			if (servings > 0) {
				for (int i = MAX_DIRECT_DRINKS - 1; i >= 0; i--) {
					int slot = FIRST_CUP_SLOT + i;
					ItemStack cup = items.get(slot);
					if (cup.isEmpty()) {
						continue;
					}
					if (cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
						if (GlassCupBlock.canPourHotTea(cup, true)) {
							items.set(slot, ItemStack.EMPTY);
							AluminumTeapotItem.setServings(pot, servings - 1);
							syncTableState();
							return new TeaTrayStorage.ServedCup(GlassCupBlock.pourHotTeaIntoGlass(cup), true);
						}
					} else if (!TeacupItem.isFilled(cup)) {
						items.set(slot, ItemStack.EMPTY);
						AluminumTeapotItem.setServings(pot, servings - 1);
						syncTableState();
						return new TeaTrayStorage.ServedCup(TeacupItem.createFilledCup(), true);
					}
				}
				AluminumTeapotItem.setServings(pot, servings - 1);
				syncTableState();
				return new TeaTrayStorage.ServedCup(TeacupItem.createFilledCup(), false);
			}
		}

		return null;
	}

	public boolean tryReturnEmptyCup(ItemStack emptyCup) {
		if (emptyCup.isEmpty()) {
			return false;
		}
		if (hasTray()) {
			if (storage.tryReturnEmptyCup(emptyCup)) {
				syncTableState();
				return true;
			}
			return false;
		}
		if (hasPlateProp() && !hasPlateSeeds() && !hasPlateGlassCup() && emptyCup.is(TeaSetFeature.GLASS_CUP.asItem())) {
			items.set(PLATE_EXTRA_SLOT, emptyCup.copyWithCount(1));
			syncTableState();
			return true;
		}
		for (int i = 0; i < MAX_DIRECT_DRINKS; i++) {
			int slot = FIRST_CUP_SLOT + i;
			if (items.get(slot).isEmpty()) {
				items.set(slot, emptyCup.copyWithCount(1));
				syncTableState();
				return true;
			}
		}
		return false;
	}

	public boolean tryConsumeTobaccoFromJarProp() {
		ItemStack prop = items.get(PROP_SLOT);
		if (!prop.is(TobaccoFeature.TOBACCO_JAR)) {
			return false;
		}
		NonNullList<ItemStack> jarItems = NonNullList.withSize(TobaccoJarBlockEntity.MAX_STACKS, ItemStack.EMPTY);
		prop.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(jarItems);
		if (ItemContainerHelper.takeUpTo(jarItems, 1) <= 0) {
			return false;
		}
		if (ItemContainerHelper.countItems(jarItems) == 0) {
			prop.remove(DataComponents.CONTAINER);
		} else {
			prop.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(jarItems));
		}
		syncTableState();
		return true;
	}

	public ItemStack tryTakeTeapot() {
		if (hasTray()) {
			ItemStack taken = storage.tryTakeTeapot();
			if (!taken.isEmpty()) {
				syncTableState();
			}
			return taken;
		}
		if (items.get(PROP_SLOT).is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			ItemStack taken = items.get(PROP_SLOT);
			items.set(PROP_SLOT, ItemStack.EMPTY);
			syncTableState();
			return taken;
		}
		return ItemStack.EMPTY;
	}

	public ItemStack tryTakeCup() {
		if (hasTray()) {
			ItemStack taken = storage.tryTakeCup();
			if (!taken.isEmpty()) {
				syncTableState();
			}
			return taken;
		}
		if (hasPlateGlassCup()) {
			ItemStack taken = items.get(PLATE_EXTRA_SLOT);
			items.set(PLATE_EXTRA_SLOT, ItemStack.EMPTY);
			syncTableState();
			return taken;
		}
		for (int i = MAX_DIRECT_DRINKS - 1; i >= 0; i--) {
			int slot = FIRST_CUP_SLOT + i;
			ItemStack cup = items.get(slot);
			if (!cup.isEmpty()) {
				items.set(slot, ItemStack.EMPTY);
				syncTableState();
				return cup;
			}
		}
		return ItemStack.EMPTY;
	}

	public ItemStack tryTakeTray() {
		if (!hasTray() || hasTeapot() || getCupCount() > 0) {
			return ItemStack.EMPTY;
		}
		ItemStack tray = items.get(TRAY_SLOT);
		items.set(TRAY_SLOT, ItemStack.EMPTY);
		syncTableState();
		return tray;
	}

	public ItemStack tryTakePlateExtraOrProp() {
		if (!items.get(PLATE_EXTRA_SLOT).isEmpty()) {
			ItemStack extra = items.get(PLATE_EXTRA_SLOT);
			items.set(PLATE_EXTRA_SLOT, ItemStack.EMPTY);
			syncTableState();
			return extra;
		}
		if (!items.get(PROP_SLOT).isEmpty()) {
			ItemStack prop = items.get(PROP_SLOT);
			items.set(PROP_SLOT, ItemStack.EMPTY);
			syncTableState();
			return prop;
		}
		return ItemStack.EMPTY;
	}

	public BlockState getPropRenderState() {
		ItemStack prop = items.get(PROP_SLOT);
		if (prop.isEmpty()) {
			return null;
		}
		if (prop.is(TeaSetFeature.PLATE.asItem())) {
			return TeaSetFeature.PLATE.defaultBlockState().setValue(PlateBlock.FILLED, hasPlateSeeds());
		}
		if (prop.is(TeaSetFeature.WATER_JUG_20L.asItem())) {
			return TeaSetFeature.WATER_JUG_20L.defaultBlockState();
		}
		if (prop.is(TeaSetFeature.THERMOS_FLASK.asItem())) {
			return TeaSetFeature.THERMOS_FLASK.defaultBlockState();
		}
		if (prop.is(TeaSetFeature.TEA_BOX.asItem())) {
			return TeaSetFeature.TEA_BOX.defaultBlockState();
		}
		if (prop.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			return TeaSetFeature.ALUMINUM_TEAPOT.defaultBlockState()
					.setValue(AluminumTeapotBlock.FILLED, AluminumTeapotItem.getServings(prop) > 0);
		}
		if (prop.is(TobaccoFeature.TOBACCO_JAR)) {
			return TobaccoFeature.TOBACCO_JAR_BLOCK.defaultBlockState();
		}
		if (prop.is(TobaccoFeature.BAMBOO_PIPE)) {
			return TobaccoFeature.BAMBOO_PIPE_BLOCK.defaultBlockState();
		}
		return null;
	}

	public void syncTableState() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState state = getBlockState();
			level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items.clear();
		ContainerHelper.loadAllItems(input, items);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		items.clear();
		ContainerHelper.loadAllItems(tag, items, registries);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
	}
	*///?}

	//? if >=1.21.5 {
	@Override
	//?}
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			Containers.dropContents(level, pos, items);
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
