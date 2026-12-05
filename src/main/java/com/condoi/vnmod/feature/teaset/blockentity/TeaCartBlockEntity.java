package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.util.ItemContainerHelper;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock.PotStage;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FryingPanBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FirewoodPileBlockEntity;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.teaset.TeaEffects;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.TeaStallRegistry;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.block.TeaCartBlock;
import com.condoi.vnmod.feature.teaset.block.TeaCartBlock.TeapotState;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.TeacupItem;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.tobacco.blockentity.TobaccoJarBlockEntity;
import com.condoi.vnmod.feature.tobacco.item.CigaretteItem;
import com.condoi.vnmod.feature.tobacco.item.CigarettePackItem;
import com.condoi.vnmod.feature.tobacco.item.RusticTobaccoPouchItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
//? if >=1.21.9 {
import net.minecraft.world.entity.ContainerUser;
//?}
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * BlockEntity for the sidewalk iced-tea cart (xe đẩy trà đá) storing attached counter items
 * plus a built-in 27-slot Shulker-like storage chest that preserves its items when broken.
 */
public class TeaCartBlockEntity extends BlockEntity implements Container, MenuProvider {
	public static final int CHEST_SLOTS = 27;
	public static final int MAX_CUPS = 4;
	public static final int MAX_ROAST_SLOTS = 2;

	public enum StoveMode {
		NONE,
		POT,
		PAN,
		ROAST
	}

	private static final int TEAPOT_SLOT = 0;
	private static final int TEA_BOX_SLOT = 1;
	private static final int TRAY_SLOT = 2;
	private static final int FIRST_CUP_SLOT = 3;
	private static final int ATTACHMENT_SLOTS = 3 + MAX_CUPS;
	private static final String TAG_ATTACHMENTS = "Attachments";
	private static final String TAG_BREWING_TEA = "BrewingTea";
	private static final String TAG_BREW_PROGRESS = "BrewProgress";
	private static final String TAG_PLAYER_OWNED = "PlayerOwned";
	private static final String TAG_CUPS_SOLD = "CupsSold";
	private static final String TAG_EMERALDS_EARNED = "EmeraldsEarned";
	private static final String TAG_STOVE_MODE = "StoveMode";

	private final NonNullList<ItemStack> chestItems = NonNullList.withSize(CHEST_SLOTS, ItemStack.EMPTY);
	private final NonNullList<ItemStack> attachments = NonNullList.withSize(ATTACHMENT_SLOTS, ItemStack.EMPTY);
	private final TeaTrayStorage cupStorage = new TeaTrayStorage(attachments, TEAPOT_SLOT, FIRST_CUP_SLOT, MAX_CUPS);
	private StoveMode stoveMode = StoveMode.NONE;
	private final CookingPotBlockEntity.PotState potState = new CookingPotBlockEntity.PotState();
	private final FryingPanBlockEntity.PanState panState = new FryingPanBlockEntity.PanState();
	private final int[] roastTypes = new int[MAX_ROAST_SLOTS];
	private final int[] roastTicks = new int[MAX_ROAST_SLOTS];
	private int boardType = 0;
	private int boardItemCode = 0;
	private boolean brewingTea = false;
	private int brewProgress = 0;
	private boolean playerOwned = false;
	private int totalCupsSold = 0;
	private int totalEmeraldsEarned = 0;

	public TeaCartBlockEntity(BlockPos pos, BlockState state) {
		super(TeaSetFeature.TEA_CART_BE, pos, state);
	}

	public TeaTrayStorage getCupStorage() {
		return cupStorage;
	}

	public boolean hasTeapot() {
		return cupStorage.hasTeapot();
	}

	public boolean hasWaterInTeapot() {
		return hasTeapot() && AluminumTeapotItem.hasWater(attachments.get(TEAPOT_SLOT));
	}

	public boolean hasBoilingWaterInTeapot() {
		return hasTeapot() && AluminumTeapotItem.hasBoilingWater(attachments.get(TEAPOT_SLOT));
	}

	public boolean isHeatingWater() {
		return hasWaterInTeapot() && !hasBoilingWaterInTeapot() && !brewingTea && !hasBrewedTea() && brewProgress > 0;
	}

	public int getTeapotServings() {
		return cupStorage.getTeapotServings();
	}

	public boolean hasBrewedTea() {
		return cupStorage.hasBrewedTea();
	}

	public boolean hasTeaBox() {
		return !attachments.get(TEA_BOX_SLOT).isEmpty();
	}

	public boolean hasTray() {
		return !attachments.get(TRAY_SLOT).isEmpty();
	}

	public boolean hasAnyCup() {
		return cupStorage.getCupCount() > 0;
	}

	public boolean hasAnyEmptyCup() {
		return cupStorage.hasAnyEmptyCup();
	}

	public boolean hasAnyFilledCup() {
		return cupStorage.hasAnyFilledCup();
	}

	public boolean hasCookingPot() {
		return stoveMode == StoveMode.POT;
	}

	public boolean hasFryingPan() {
		return stoveMode == StoveMode.PAN;
	}

	public FryingPanBlockEntity.PanState getPanState() {
		return panState;
	}

	public boolean isStoveOccupied() {
		return hasTeapot() || stoveMode != StoveMode.NONE;
	}

	public StoveMode getStoveMode() {
		return stoveMode;
	}

	public CookingPotBlockEntity.PotState getPotState() {
		return potState;
	}

	public int getRoastCount() {
		int c = 0;
		for (int type : roastTypes) {
			if (type > 0) c++;
		}
		return c;
	}

	public ItemStack getRoastDisplayStack(int slot) {
		if (slot < 0 || slot >= MAX_ROAST_SLOTS || roastTypes[slot] <= 0) {
			return ItemStack.EMPTY;
		}
		return FirewoodPileBlockEntity.toResultStack(roastTypes[slot], roastTicks[slot]);
	}

	public boolean hasReadyOrBurntRoast() {
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			if (roastTypes[i] > 0 && roastTicks[i] >= FirewoodPileBlockEntity.COOK_READY_TICKS) {
				return true;
			}
		}
		return false;
	}

	public int getMaxRoastPercent() {
		int maxTicks = 0;
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			if (roastTypes[i] > 0 && roastTicks[i] > maxTicks) {
				maxTicks = roastTicks[i];
			}
		}
		return Math.min(100, Math.round(maxTicks * 100.0f / FirewoodPileBlockEntity.COOK_READY_TICKS));
	}

	public boolean tryPlaceTeapot(ItemStack source, boolean consume) {
		if (stoveMode != StoveMode.NONE) {
			return false;
		}
		if (cupStorage.tryPlaceTeapot(source, consume)) {
			syncCartState();
			return true;
		}
		return false;
	}

	public boolean tryPlaceCookingPot(ItemStack source, boolean consume) {
		if (hasTeapot() || stoveMode != StoveMode.NONE || source.isEmpty()) {
			return false;
		}
		stoveMode = StoveMode.POT;
		if (CookingPotItem.hasBoilingWater(source)) {
			potState.fillWater(true);
		} else if (CookingPotItem.hasWater(source)) {
			potState.fillWater(false);
		} else {
			potState.resetAll();
		}
		if (consume) {
			source.shrink(1);
		}
		syncCartState();
		return true;
	}

	public ItemStack tryTakeCookingPotOrPotato() {
		if (stoveMode != StoveMode.POT) {
			return ItemStack.EMPTY;
		}
		if (!potState.isEmpty()) {
			ItemStack taken = potState.tryTakeOne();
			syncCartState();
			return taken;
		}
		ItemStack potItem = new ItemStack(SpiceFeature.COOKING_POT_ITEM);
		if (potState.getStage() == PotStage.WATER) {
			if (potState.isBoilingWater()) {
				CookingPotItem.setHasBoilingWater(potItem, true);
			} else {
				CookingPotItem.setHasWater(potItem, true);
			}
		}
		stoveMode = StoveMode.NONE;
		potState.resetAll();
		syncCartState();
		return potItem;
	}

	public boolean tryPlaceFryingPan(ItemStack source, boolean consume) {
		if (hasTeapot() || stoveMode != StoveMode.NONE || source.isEmpty()) {
			return false;
		}
		stoveMode = StoveMode.PAN;
		panState.resetAll();
		if (consume) {
			source.shrink(1);
		}
		syncCartState();
		return true;
	}

	public ItemStack tryTakeFryingPanOrFood() {
		if (stoveMode != StoveMode.PAN) {
			return ItemStack.EMPTY;
		}
		if (!panState.isEmpty()) {
			ItemStack taken = panState.tryTakeOne();
			syncCartState();
			return taken;
		}
		stoveMode = StoveMode.NONE;
		panState.resetAll();
		syncCartState();
		return new ItemStack(SpiceFeature.FRYING_PAN_ITEM);
	}

	public boolean tryPlaceRoastPotato(ItemStack source, boolean consume) {
		if (hasTeapot() || stoveMode == StoveMode.POT || stoveMode == StoveMode.PAN) {
			return false;
		}
		int code = FirewoodPileBlockEntity.getTypeCode(source);
		if (code == 0) {
			return false;
		}
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			if (roastTypes[i] == 0) {
				roastTypes[i] = code;
				roastTicks[i] = source.is(SpiceFeature.ROASTED_CORN) ? FirewoodPileBlockEntity.COOK_READY_TICKS : 0;
				stoveMode = StoveMode.ROAST;
				if (consume) {
					source.shrink(1);
				}
				syncCartState();
				return true;
			}
		}
		return false;
	}

	public boolean hasBrushableRoastCorn() {
		if (stoveMode != StoveMode.ROAST) {
			return false;
		}
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			if (roastTypes[i] == 5 && roastTicks[i] < FirewoodPileBlockEntity.COOK_BURNT_TICKS) {
				return true;
			}
		}
		return false;
	}

	public boolean tryBrushRoastCorn() {
		if (stoveMode != StoveMode.ROAST) {
			return false;
		}
		int bestIdx = -1;
		int bestTicks = -1;
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			if (roastTypes[i] == 5 && roastTicks[i] < FirewoodPileBlockEntity.COOK_BURNT_TICKS && roastTicks[i] > bestTicks) {
				bestTicks = roastTicks[i];
				bestIdx = i;
			}
		}
		if (bestIdx < 0) {
			return false;
		}
		roastTypes[bestIdx] = 6;
		if (roastTicks[bestIdx] >= FirewoodPileBlockEntity.COOK_READY_TICKS) {
			roastTicks[bestIdx] = FirewoodPileBlockEntity.COOK_READY_TICKS;
		}
		syncCartState();
		return true;
	}

	public boolean hasCuttingBoard() {
		return boardType > 0;
	}

	public int getCuttingBoardType() {
		return boardType;
	}

	public int getBoardItemCode() {
		return boardItemCode;
	}

	public BlockState getCuttingBoardBlockState() {
		return switch (boardType) {
			case 1 -> SpiceFeature.WOODEN_CUTTING_BOARD.defaultBlockState();
			case 2 -> SpiceFeature.ROUND_WOODEN_CUTTING_BOARD.defaultBlockState();
			case 3 -> SpiceFeature.PLASTIC_CUTTING_BOARD.defaultBlockState();
			default -> null;
		};
	}

	public float getCuttingBoardHeightPx() {
		return switch (boardType) {
			case 1 -> 1.8f;
			case 2 -> 2.4f;
			case 3 -> 1.2f;
			default -> 1.8f;
		};
	}

	public ItemStack getCuttingBoardItemStack() {
		return switch (boardItemCode) {
			case 1 -> new ItemStack(SpiceFeature.SCALLION);
			case 2 -> new ItemStack(SpiceFeature.CHOPPED_SCALLION);
			case 3 -> new ItemStack(Items.PORKCHOP);
			case 4 -> new ItemStack(SpiceFeature.LEAN_PORK);
			case 5 -> new ItemStack(SpiceFeature.ROASTED_CORN);
			case 6 -> new ItemStack(SpiceFeature.SCALLION_OIL_ROASTED_CORN);
			case 7 -> new ItemStack(SpiceFeature.BOILED_PORK_SKIN);
			case 8 -> new ItemStack(SpiceFeature.SHREDDED_PORK_SKIN, 2);
			default -> ItemStack.EMPTY;
		};
	}

	public static int getCuttingBoardCode(ItemStack stack) {
		if (stack.is(SpiceFeature.WOODEN_CUTTING_BOARD_ITEM)) return 1;
		if (stack.is(SpiceFeature.ROUND_WOODEN_CUTTING_BOARD_ITEM)) return 2;
		if (stack.is(SpiceFeature.PLASTIC_CUTTING_BOARD_ITEM)) return 3;
		return 0;
	}

	public boolean tryPlaceCuttingBoard(ItemStack stack, boolean consume) {
		int code = getCuttingBoardCode(stack);
		if (code == 0 || boardType != 0) {
			return false;
		}
		boardType = code;
		boardItemCode = 0;
		if (consume) {
			stack.shrink(1);
		}
		syncCartState();
		return true;
	}

	public boolean tryPlaceOnBoard(ItemStack stack, boolean consume) {
		if (boardType == 0 || boardItemCode != 0) {
			return false;
		}
		int itemCode = 0;
		if (stack.is(SpiceFeature.SCALLION)) itemCode = 1;
		else if (stack.is(Items.PORKCHOP)) itemCode = 3;
		else if (stack.is(SpiceFeature.ROASTED_CORN)) itemCode = 5;
		else if (stack.is(SpiceFeature.BOILED_PORK_SKIN)) itemCode = 7;
		if (itemCode == 0) {
			return false;
		}
		boardItemCode = itemCode;
		if (consume) {
			stack.shrink(1);
		}
		syncCartState();
		return true;
	}

	public boolean canChopOnBoard() {
		return boardType > 0 && (boardItemCode == 1 || boardItemCode == 3 || boardItemCode == 7);
	}

	public java.util.List<ItemStack> chopOnBoard() {
		java.util.List<ItemStack> extras = new java.util.ArrayList<>();
		if (boardItemCode == 1) {
			boardItemCode = 2;
			syncCartState();
		} else if (boardItemCode == 7) {
			boardItemCode = 8;
			syncCartState();
		} else if (boardItemCode == 3) {
			boardItemCode = 0;
			extras.add(new ItemStack(SpiceFeature.LEAN_PORK, 1));
			extras.add(new ItemStack(SpiceFeature.PORK_FAT, 1));
			extras.add(new ItemStack(SpiceFeature.PORK_SKIN, 1));
			syncCartState();
		}
		return extras;
	}

	public boolean canBrushBoardCorn() {
		return boardType > 0 && boardItemCode == 5;
	}

	public boolean tryBrushBoardCorn() {
		if (!canBrushBoardCorn()) {
			return false;
		}
		boardItemCode = 6;
		syncCartState();
		return true;
	}

	public ItemStack tryTakeBoardItem() {
		if (boardType == 0 || boardItemCode == 0) {
			return ItemStack.EMPTY;
		}
		ItemStack taken = getCuttingBoardItemStack();
		boardItemCode = 0;
		syncCartState();
		return taken;
	}

	public ItemStack tryTakeCuttingBoard() {
		if (boardType == 0) {
			return ItemStack.EMPTY;
		}
		if (boardItemCode != 0) {
			return tryTakeBoardItem();
		}
		ItemStack board = switch (boardType) {
			case 1 -> new ItemStack(SpiceFeature.WOODEN_CUTTING_BOARD_ITEM);
			case 2 -> new ItemStack(SpiceFeature.ROUND_WOODEN_CUTTING_BOARD_ITEM);
			case 3 -> new ItemStack(SpiceFeature.PLASTIC_CUTTING_BOARD_ITEM);
			default -> ItemStack.EMPTY;
		};
		boardType = 0;
		syncCartState();
		return board;
	}


	public ItemStack tryTakeRoastPotato(boolean readyOnly) {
		int bestIdx = -1;
		int bestTicks = -1;
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			if (roastTypes[i] <= 0) {
				continue;
			}
			if (readyOnly && roastTicks[i] < FirewoodPileBlockEntity.COOK_READY_TICKS) {
				continue;
			}
			if (roastTicks[i] > bestTicks) {
				bestTicks = roastTicks[i];
				bestIdx = i;
			}
		}
		if (bestIdx < 0) {
			return ItemStack.EMPTY;
		}
		ItemStack result = FirewoodPileBlockEntity.toResultStack(roastTypes[bestIdx], roastTicks[bestIdx]);
		roastTypes[bestIdx] = 0;
		roastTicks[bestIdx] = 0;
		if (getRoastCount() == 0) {
			stoveMode = StoveMode.NONE;
		}
		syncCartState();
		return result;
	}

	public boolean tryFillTeapotWater() {
		if (!hasTeapot() || hasWaterInTeapot() || hasBoilingWaterInTeapot() || hasBrewedTea()) {
			return false;
		}
		AluminumTeapotItem.setHasWater(attachments.get(TEAPOT_SLOT), true);
		brewProgress = 0;
		syncCartState();
		return true;
	}

	public boolean tryFillTeapotBoilingWater() {
		if (!hasTeapot() || hasWaterInTeapot() || hasBoilingWaterInTeapot() || hasBrewedTea()) {
			return false;
		}
		AluminumTeapotItem.setHasBoilingWater(attachments.get(TEAPOT_SLOT), true);
		brewingTea = false;
		brewProgress = 0;
		syncCartState();
		return true;
	}

	public boolean tryDrainBoilingWaterToThermos() {
		if (!hasBoilingWaterInTeapot()) {
			return false;
		}
		AluminumTeapotItem.setHasBoilingWater(attachments.get(TEAPOT_SLOT), false);
		brewingTea = false;
		brewProgress = 0;
		syncCartState();
		return true;
	}

	public boolean isBrewingTea() {
		return brewingTea;
	}

	public int getBrewPercent() {
		return Math.min(100, Math.round(brewProgress * 100.0f / AluminumTeapotItem.BREW_TIME_TICKS));
	}

	public boolean startBrewingTeapot() {
		if (!hasTeapot() || !hasWaterInTeapot() || hasBrewedTea() || brewingTea) {
			return false;
		}
		brewingTea = true;
		syncCartState();
		return true;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, TeaCartBlockEntity cart) {
		if (level instanceof ServerLevel serverLevel && level.getGameTime() % 20 == 0) {
			TeaStallRegistry.trackCart(serverLevel, pos);
		}
		if (cart.stoveMode == StoveMode.POT && level instanceof ServerLevel serverLevel) {
			var stoveVec = TeaCartBlock.getStoveParticlePos(pos, state.getValue(TeaCartBlock.FACING));
			cart.potState.tick(
					serverLevel, stoveVec.x, stoveVec.y + 0.14, stoveVec.z,
					state.getValue(TeaCartBlock.LIT),
					cart::syncCartState, cart::setChanged
			);
			return;
		}
		if (cart.stoveMode == StoveMode.PAN && level instanceof ServerLevel serverLevel) {
			var stoveVec = TeaCartBlock.getStoveParticlePos(pos, state.getValue(TeaCartBlock.FACING));
			cart.panState.tick(
					serverLevel, stoveVec.x, stoveVec.y + 0.08, stoveVec.z,
					state.getValue(TeaCartBlock.LIT),
					cart::syncCartState, cart::setChanged
			);
			return;
		}
		if (cart.stoveMode == StoveMode.ROAST && level instanceof ServerLevel serverLevel) {
			tickRoastPotatoes(serverLevel, pos, state, cart);
			return;
		}
		if (!cart.hasTeapot()) {
			if (cart.brewingTea || cart.brewProgress > 0) {
				cart.brewingTea = false;
				cart.brewProgress = 0;
				cart.syncCartState();
			}
			return;
		}
		if (cart.hasBrewedTea() || (!cart.brewingTea && !cart.hasWaterInTeapot())) {
			return;
		}
		if (!state.getValue(TeaCartBlock.LIT)) {
			return;
		}

		cart.brewProgress++;
		if (cart.brewProgress % 20 == 0 && cart.brewProgress < AluminumTeapotItem.BREW_TIME_TICKS) {
			level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.3f, 1.15f);
			if (level instanceof ServerLevel serverLevel) {
				TeaEffects.emitBrewSteam(serverLevel,
						TeaCartBlock.getStoveParticlePos(pos, state.getValue(TeaCartBlock.FACING)).add(0.0, 0.25, 0.0));
			}
			cart.setChanged();
		}

		if (cart.brewProgress >= AluminumTeapotItem.BREW_TIME_TICKS) {
			if (cart.brewingTea) {
				cart.brewingTea = false;
				cart.brewProgress = 0;
				cart.tryBrewTeapot();
			} else {
				cart.brewProgress = 0;
				AluminumTeapotItem.setHasBoilingWater(cart.attachments.get(TEAPOT_SLOT), true);
				cart.syncCartState();
			}
			level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.85f, 1.15f);
			if (level instanceof ServerLevel serverLevel) {
				TeaEffects.emitBrewSteam(serverLevel,
						TeaCartBlock.getStoveParticlePos(pos, state.getValue(TeaCartBlock.FACING)).add(0.0, 0.3, 0.0));
			}
		}
	}

	private static void tickRoastPotatoes(ServerLevel level, BlockPos pos, BlockState state, TeaCartBlockEntity cart) {
		if (!state.getValue(TeaCartBlock.LIT)) {
			return;
		}
		var stoveVec = TeaCartBlock.getStoveParticlePos(pos, state.getValue(TeaCartBlock.FACING));
		boolean changed = false;
		boolean transitioned = false;
		boolean anyReady = false;
		boolean anyBurnt = false;
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			if (cart.roastTypes[i] <= 0) {
				continue;
			}
			int prev = cart.roastTicks[i]++;
			changed = true;
			if (prev < FirewoodPileBlockEntity.COOK_READY_TICKS
					&& cart.roastTicks[i] >= FirewoodPileBlockEntity.COOK_READY_TICKS) {
				level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.75f, 1.35f);
				level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						stoveVec.x, stoveVec.y + 0.12, stoveVec.z, 4, 0.10, 0.06, 0.10, 0.02);
				transitioned = true;
			}
			if (prev < FirewoodPileBlockEntity.COOK_BURNT_TICKS
					&& cart.roastTicks[i] >= FirewoodPileBlockEntity.COOK_BURNT_TICKS) {
				level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 0.75f);
				level.sendParticles(ParticleTypes.LARGE_SMOKE,
						stoveVec.x, stoveVec.y + 0.12, stoveVec.z, 8, 0.12, 0.08, 0.12, 0.025);
				transitioned = true;
			}
			if (cart.roastTicks[i] >= FirewoodPileBlockEntity.COOK_BURNT_TICKS) {
				anyBurnt = true;
			} else if (cart.roastTicks[i] >= FirewoodPileBlockEntity.COOK_READY_TICKS) {
				anyReady = true;
			}
		}

		if (transitioned) {
			cart.syncCartState();
		} else if (changed) {
			cart.setChanged();
			if (level.getGameTime() % 18L == 0L) {
				if (anyBurnt) {
					level.sendParticles(ParticleTypes.LARGE_SMOKE,
							stoveVec.x, stoveVec.y + 0.12, stoveVec.z, 2, 0.08, 0.04, 0.08, 0.015);
				} else if (anyReady) {
					level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
							stoveVec.x, stoveVec.y + 0.12, stoveVec.z, 1, 0.08, 0.04, 0.08, 0.015);
				}
			}
		}
	}

	public boolean tryBrewTeapot() {
		if (!hasTeapot() || (!hasWaterInTeapot() && !hasBoilingWaterInTeapot()) || hasBrewedTea()) {
			return false;
		}
		brewingTea = false;
		brewProgress = 0;
		ItemStack pot = attachments.get(TEAPOT_SLOT);
		AluminumTeapotItem.setHasWater(pot, false);
		AluminumTeapotItem.setHasBoilingWater(pot, false);
		AluminumTeapotItem.setServings(pot, AluminumTeapotItem.MAX_SERVINGS);
		syncCartState();
		return true;
	}

	public boolean consumeTeapotServing() {
		int servings = getTeapotServings();
		if (servings <= 0) {
			return false;
		}
		AluminumTeapotItem.setServings(attachments.get(TEAPOT_SLOT), servings - 1);
		syncCartState();
		return true;
	}

	public ItemStack tryTakeTeapot() {
		ItemStack pot = cupStorage.tryTakeTeapot();
		if (!pot.isEmpty()) {
			brewingTea = false;
			brewProgress = 0;
			syncCartState();
		}
		return pot;
	}

	public boolean tryPlaceCup(ItemStack source, boolean consume) {
		if (cupStorage.tryPlaceCup(source, consume)) {
			syncCartState();
			return true;
		}
		return false;
	}

	public boolean tryMixGlass(
			Level level,
			BlockPos pos,
			Player player,
			net.minecraft.world.InteractionHand hand,
			ItemStack ingredient
	) {
		if (cupStorage.tryMixGlassIngredient(level, pos, player, hand, ingredient)) {
			syncCartState();
			return true;
		}
		return false;
	}

	public boolean tryPourCups() {
		if (cupStorage.tryPourCups()) {
			syncCartState();
			return true;
		}
		return false;
	}

	public ItemStack tryTakeFilledCup() {
		ItemStack cup = cupStorage.tryTakeFilledCup();
		if (!cup.isEmpty()) {
			syncCartState();
		}
		return cup;
	}

	public TeaTrayStorage.ServedCup tryServeCustomerCup() {
		TeaTrayStorage.ServedCup served = cupStorage.tryServeCustomerCup();
		if (served != null) {
			syncCartState();
		}
		return served;
	}

	public boolean tryReturnEmptyCup(ItemStack emptyCup) {
		if (cupStorage.tryReturnEmptyCup(emptyCup)) {
			syncCartState();
			return true;
		}
		return false;
	}

	public ItemStack tryTakeCup() {
		ItemStack cup = cupStorage.tryTakeCup();
		if (!cup.isEmpty()) {
			syncCartState();
		}
		return cup;
	}

	public boolean tryPlaceTeaBox(ItemStack source, boolean consume) {
		if (hasTeaBox() || source.isEmpty()) {
			return false;
		}
		attachments.set(TEA_BOX_SLOT, source.copyWithCount(1));
		if (consume) {
			source.shrink(1);
		}
		syncCartState();
		return true;
	}

	public int getTeaBoxTotalCount() {
		if (!hasTeaBox()) {
			return 0;
		}
		return com.condoi.vnmod.core.ModRegistry.nonEmptyItems(attachments.get(TEA_BOX_SLOT)
				.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY))
				.mapToInt(ItemStack::getCount)
				.sum();
	}

	public int tryInsertTeaLeavesIntoBox(ItemStack source, boolean consume) {
		if (!hasTeaBox() || source.isEmpty()) {
			return 0;
		}
		ItemStack box = attachments.get(TEA_BOX_SLOT);
		NonNullList<ItemStack> boxItems = readBoxItems(box);
		int inserted = TeaBoxBlockEntity.insertLeaves(boxItems, source, consume);
		if (inserted > 0) {
			writeBoxItems(box, boxItems);
			syncCartState();
		}
		return inserted;
	}

	public ItemStack tryTakeTeaLeafStackFromBox() {
		if (!hasTeaBox()) {
			return ItemStack.EMPTY;
		}
		ItemStack box = attachments.get(TEA_BOX_SLOT);
		NonNullList<ItemStack> boxItems = readBoxItems(box);
		ItemStack taken = TeaBoxBlockEntity.takeLeafStack(boxItems);
		if (!taken.isEmpty()) {
			writeBoxItems(box, boxItems);
			syncCartState();
		}
		return taken;
	}

	public ItemStack tryTakeTeaBox() {
		ItemStack box = attachments.get(TEA_BOX_SLOT);
		if (box.isEmpty()) {
			return ItemStack.EMPTY;
		}
		attachments.set(TEA_BOX_SLOT, ItemStack.EMPTY);
		syncCartState();
		return box;
	}

	public boolean tryPlaceTray(ItemStack source, boolean consume) {
		if (hasTray() || source.isEmpty()) {
			return false;
		}
		attachments.set(TRAY_SLOT, source.copyWithCount(1));
		if (consume) {
			source.shrink(1);
		}
		syncCartState();
		return true;
	}

	public ItemStack tryTakeTray() {
		ItemStack tray = attachments.get(TRAY_SLOT);
		if (tray.isEmpty()) {
			return ItemStack.EMPTY;
		}
		attachments.set(TRAY_SLOT, ItemStack.EMPTY);
		syncCartState();
		return tray;
	}

	private static NonNullList<ItemStack> readBoxItems(ItemStack box) {
		NonNullList<ItemStack> boxItems = NonNullList.withSize(TeaBoxBlockEntity.MAX_STACKS, ItemStack.EMPTY);
		box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(boxItems);
		return boxItems;
	}

	private static void writeBoxItems(ItemStack box, NonNullList<ItemStack> boxItems) {
		if (TeaBoxBlockEntity.countLeaves(boxItems) == 0) {
			box.remove(DataComponents.CONTAINER);
		} else {
			box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(boxItems));
		}
	}

	public ItemStack toDropStack() {
		ItemStack stack = new ItemStack(TeaSetFeature.TEA_CART);
		if (!isEmpty()) {
			stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(chestItems));
		}
		return stack;
	}

	public void syncCartState() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState current = getBlockState();
			if (current.getBlock() instanceof TeaCartBlock) {
				TeapotState teapotState = !hasTeapot()
						? TeapotState.NONE
						: (hasBrewedTea() ? TeapotState.FILLED : TeapotState.EMPTY);
				BlockState updated = current
						.setValue(TeaCartBlock.TEAPOT, teapotState)
						.setValue(TeaCartBlock.HAS_TEA_BOX, hasTeaBox())
						.setValue(TeaCartBlock.HAS_TRAY, hasTray());
				level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
				level.sendBlockUpdated(worldPosition, updated, updated, Block.UPDATE_ALL);

				BlockPos rightPos = TeaCartBlock.getOtherHalfPos(worldPosition, current);
				BlockState rightState = level.getBlockState(rightPos);
				if (rightState.is(TeaSetFeature.TEA_CART)
						&& rightState.getValue(TeaCartBlock.PART) == TeaCartBlock.CartPart.RIGHT) {
					BlockState updatedRight = rightState
							.setValue(TeaCartBlock.LIT, updated.getValue(TeaCartBlock.LIT))
							.setValue(TeaCartBlock.TEAPOT, teapotState)
							.setValue(TeaCartBlock.HAS_TEA_BOX, hasTeaBox())
							.setValue(TeaCartBlock.HAS_TRAY, hasTray());
					level.setBlock(rightPos, updatedRight, Block.UPDATE_ALL);
				}
			}
		}
	}

	// ---- 27-slot Shulker-like Container & MenuProvider ----

	@Override
	public int getContainerSize() {
		return CHEST_SLOTS;
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack stack : chestItems) {
			if (!stack.isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return chestItems.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(chestItems, slot, amount);
		if (!removed.isEmpty()) {
			setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(chestItems, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		chestItems.set(slot, stack);
		stack.limitSize(getMaxStackSize(stack));
		setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return stack.getItem().canFitInsideContainerItems();
	}

	@Override
	public void clearContent() {
		chestItems.clear();
		setChanged();
	}

	//? if >=1.21.9 {
	@Override
	public void stopOpen(ContainerUser user) {
		if (level != null && !level.isClientSide() && !user.getLivingEntity().isSpectator()) {
			level.playSound(null, worldPosition, SoundEvents.SHULKER_BOX_CLOSE, SoundSource.BLOCKS,
					0.6f, level.getRandom().nextFloat() * 0.1f + 0.9f);
		}
	}
	//?} else {
	/*@Override
	public void stopOpen(Player user) {
		if (level != null && !level.isClientSide() && !user.isSpectator()) {
			level.playSound(null, worldPosition, SoundEvents.SHULKER_BOX_CLOSE, SoundSource.BLOCKS,
					0.6f, level.getRandom().nextFloat() * 0.1f + 0.9f);
		}
	}
	*///?}

	@Override
	public Component getDisplayName() {
		return Component.translatable("container.vnmod.tea_cart");
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return new ShulkerBoxMenu(containerId, playerInventory, this);
	}

	// ---- NBT & DataComponents Persistence ----

	public boolean isPlayerOwned() {
		return playerOwned;
	}

	public void markPlayerOwned() {
		if (!playerOwned) {
			playerOwned = true;
			setChanged();
		}
	}

	public int getTotalCupsSold() {
		return totalCupsSold;
	}

	public int getTotalEmeraldsEarned() {
		return totalEmeraldsEarned;
	}

	public boolean canServeVillagerCustomer() {
		return hasBrewedTea() || hasAnyFilledCup();
	}

	public record CigaretteSale(ItemStack cigaretteStack, int priceEmeralds) {
	}

	public static int getDrinkPrice(ItemStack cup) {
		if (cup.isEmpty()) {
			return 0;
		}
		if (cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
			return switch (GlassCupItem.getLiquid(cup)) {
				case SWEET_TEA -> 3;
				case TEA -> 2;
				case WATER, SUGAR -> 1;
				case NONE -> 0;
			};
		}
		return 1;
	}

	public static int getCigarettePrice(net.minecraft.world.item.Item cig) {
		if (cig == TobaccoFeature.CIGARETTE_BLACK || cig == TobaccoFeature.CIGARETTE_BERRY) {
			return 3;
		}
		if (cig == TobaccoFeature.CIGARETTE_MENTHOL) {
			return 2;
		}
		return 1;
	}

	/**
	 * Draws 1 pre-made drink (iced tea, sweet iced tea, filtered water, or filled hot teacup)
	 * from the Tea Cart's 27-slot chest for a waiting customer.
	 */
	public ItemStack drawPreparedDrinkFromChest() {
		for (int i = 0; i < CHEST_SLOTS; i++) {
			ItemStack stack = chestItems.get(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(TeaSetFeature.GLASS_CUP.asItem()) && GlassCupItem.isDrinkable(stack)) {
				ItemStack one = GlassCupItem.createStack(GlassCupItem.getIceUses(stack), GlassCupItem.getLiquid(stack));
				stack.shrink(1);
				if (stack.isEmpty()) {
					chestItems.set(i, ItemStack.EMPTY);
				}
				setChanged();
				return one;
			}
			if (stack.is(TeaSetFeature.TEACUP.asItem()) && TeacupItem.isFilled(stack)) {
				ItemStack one = TeacupItem.createFilledCup();
				stack.shrink(1);
				if (stack.isEmpty()) {
					chestItems.set(i, ItemStack.EMPTY);
				}
				setChanged();
				return one;
			}
		}
		return ItemStack.EMPTY;
	}

	/**
	 * Stores an empty returned glass/cup back into the Tea Cart's 27-slot chest (or tray showcase if space).
	 */
	public boolean returnEmptyCupToChest(ItemStack emptyCup) {
		if (emptyCup.isEmpty()) {
			return false;
		}
		for (int i = 0; i < CHEST_SLOTS; i++) {
			ItemStack slot = chestItems.get(i);
			if (ItemStack.isSameItemSameComponents(slot, emptyCup) && slot.getCount() < slot.getMaxStackSize()) {
				slot.grow(1);
				setChanged();
				return true;
			}
		}
		for (int i = 0; i < CHEST_SLOTS; i++) {
			if (chestItems.get(i).isEmpty()) {
				chestItems.set(i, emptyCup.copyWithCount(1));
				setChanged();
				return true;
			}
		}
		return false;
	}

	/**
	 * Draws 1 cigarette (either loose or from a cigarette pack) out of the Tea Cart's 27-slot chest.
	 */
	public CigaretteSale drawCigaretteFromChest() {
		for (int i = 0; i < CHEST_SLOTS; i++) {
			ItemStack stack = chestItems.get(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.getItem() instanceof CigaretteItem cigItem) {
				ItemStack one = stack.copyWithCount(1);
				stack.shrink(1);
				if (stack.isEmpty()) {
					chestItems.set(i, ItemStack.EMPTY);
				}
				setChanged();
				return new CigaretteSale(one, getCigarettePrice(cigItem));
			}
			if (stack.getItem() instanceof CigarettePackItem packItem) {
				int maxDamage = stack.getMaxDamage();
				int nextDamage = stack.getDamageValue() + 1;
				ItemStack cig = new ItemStack(packItem.getCigaretteItem());
				if (nextDamage >= maxDamage) {
					chestItems.set(i, ItemStack.EMPTY);
				} else {
					stack.setDamageValue(nextDamage);
				}
				setChanged();
				return new CigaretteSale(cig, getCigarettePrice(cig.getItem()));
			}
		}
		return null;
	}

	/**
	 * Draws 1 pinch of rustic tobacco (Thuốc Lào) from the Tea Cart's 27-slot chest:
	 * loose shredded leaf, inside a Rustic Tobacco Pouch, or inside a stored Tobacco Jar.
	 */
	public boolean drawRusticTobaccoFromChest() {
		for (int i = 0; i < CHEST_SLOTS; i++) {
			ItemStack stack = chestItems.get(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED)) {
				stack.shrink(1);
				if (stack.isEmpty()) {
					chestItems.set(i, ItemStack.EMPTY);
				}
				setChanged();
				return true;
			}
			if (stack.getItem() instanceof RusticTobaccoPouchItem) {
				int stored = RusticTobaccoPouchItem.getStored(stack);
				if (stored > 0) {
					RusticTobaccoPouchItem.setStored(stack, stored - 1);
					setChanged();
					return true;
				}
			}
			if (stack.is(TobaccoFeature.TOBACCO_JAR)) {
				NonNullList<ItemStack> jarItems = NonNullList.withSize(TobaccoJarBlockEntity.MAX_STACKS, ItemStack.EMPTY);
				stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(jarItems);
				if (ItemContainerHelper.takeUpTo(jarItems, 1) > 0) {
					if (ItemContainerHelper.countItems(jarItems) == 0) {
						stack.remove(DataComponents.CONTAINER);
					} else {
						stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(jarItems));
					}
					setChanged();
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Deposits Emerald revenue into the Tea Cart's 27-slot chest (or drops on top if completely full).
	 */
	public void depositSaleRevenue(ServerLevel level, BlockPos cartPos, int emeralds, int saleCount) {
		if (emeralds <= 0) {
			return;
		}
		insertEmeraldRevenue(level, cartPos, emeralds);
		recordSaleStats(emeralds, saleCount);
		level.playSound(null, cartPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.55f, 1.25f);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
				cartPos.getX() + 0.5, cartPos.getY() + 1.4, cartPos.getZ() + 0.5,
				5, 0.35, 0.25, 0.35, 0.02);
	}

	public void recordSaleStats(int emeralds, int saleCount) {
		totalCupsSold += Math.max(1, saleCount);
		totalEmeraldsEarned += Math.max(0, emeralds);
		setChanged();
	}

	public int serveVillagerCustomer(ServerLevel level, BlockPos cartPos, PlateBlockEntity snackPlate) {
		return serveVillagerCustomer(level, cartPos, snackPlate, null);
	}

	/**
	 * Legacy fallback server helper for non-tray customer payment.
	 */
	public int serveVillagerCustomer(
			ServerLevel level,
			BlockPos cartPos,
			PlateBlockEntity snackPlate,
			PlasticTableBlockEntity snackTable
	) {
		if (!playerOwned || !canServeVillagerCustomer()) {
			return 0;
		}
		boolean served = consumeTeapotServing();
		if (!served && cupStorage.consumeAnyFilledCup()) {
			served = true;
			syncCartState();
		}
		if (!served) {
			return 0;
		}

		int emeralds = 1;
		boolean ateSeed = (snackPlate != null && !snackPlate.isEmpty() && snackPlate.tryEatOne())
				|| (snackTable != null && snackTable.hasPlateSeeds() && snackTable.tryEatOnePlateSeed());
		if (ateSeed) {
			emeralds++;
		}

		depositSaleRevenue(level, cartPos, emeralds, 1);
		return emeralds;
	}

	private void insertEmeraldRevenue(ServerLevel level, BlockPos cartPos, int count) {
		int remaining = count;
		for (int i = 0; i < CHEST_SLOTS && remaining > 0; i++) {
			ItemStack slotStack = chestItems.get(i);
			if (slotStack.is(Items.EMERALD) && slotStack.getCount() < slotStack.getMaxStackSize()) {
				int add = Math.min(remaining, slotStack.getMaxStackSize() - slotStack.getCount());
				slotStack.grow(add);
				remaining -= add;
			}
		}
		for (int i = 0; i < CHEST_SLOTS && remaining > 0; i++) {
			if (chestItems.get(i).isEmpty()) {
				int add = Math.min(remaining, 64);
				chestItems.set(i, new ItemStack(Items.EMERALD, add));
				remaining -= add;
			}
		}
		if (remaining > 0) {
			Containers.dropItemStack(level, cartPos.getX() + 0.5, cartPos.getY() + 1.15, cartPos.getZ() + 0.5,
					new ItemStack(Items.EMERALD, remaining));
		}
	}

	//? if >=1.21.6 {
	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		chestItems.clear();
		ContainerHelper.loadAllItems(input, chestItems);
		attachments.clear();
		ContainerHelper.loadAllItems(input.childOrEmpty(TAG_ATTACHMENTS), attachments);
		brewingTea = input.getBooleanOr(TAG_BREWING_TEA, false);
		brewProgress = input.getIntOr(TAG_BREW_PROGRESS, 0);
		playerOwned = input.getBooleanOr(TAG_PLAYER_OWNED, false);
		totalCupsSold = input.getIntOr(TAG_CUPS_SOLD, 0);
		totalEmeraldsEarned = input.getIntOr(TAG_EMERALDS_EARNED, 0);
		stoveMode = parseStoveMode(input.getStringOr(TAG_STOVE_MODE, ""));
		potState.load(input, "PotBoilProgress", "PotCooked", "PotBoilingWater", "PotStage", "PotSlot");
		panState.load(input, "PanSlot", "PanTick");
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			roastTypes[i] = input.getIntOr("RoastType" + i, 0);
			roastTicks[i] = input.getIntOr("RoastTick" + i, 0);
		}
		boardType = input.getIntOr("BoardType", 0);
		boardItemCode = input.getIntOr("BoardItem", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, chestItems);
		ContainerHelper.saveAllItems(output.child(TAG_ATTACHMENTS), attachments);
		output.putBoolean(TAG_BREWING_TEA, brewingTea);
		output.putInt(TAG_BREW_PROGRESS, brewProgress);
		output.putBoolean(TAG_PLAYER_OWNED, playerOwned);
		output.putInt(TAG_CUPS_SOLD, totalCupsSold);
		output.putInt(TAG_EMERALDS_EARNED, totalEmeraldsEarned);
		output.putString(TAG_STOVE_MODE, stoveMode.name());
		potState.save(output, "PotBoilProgress", "PotCooked", "PotBoilingWater", "PotStage", "PotSlot");
		panState.save(output, "PanSlot", "PanTick");
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			output.putInt("RoastType" + i, roastTypes[i]);
			output.putInt("RoastTick" + i, roastTicks[i]);
		}
		output.putInt("BoardType", boardType);
		output.putInt("BoardItem", boardItemCode);
	}
	//?} else {
	/*@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		chestItems.clear();
		ContainerHelper.loadAllItems(tag, chestItems, registries);
		attachments.clear();
		if (tag.contains(TAG_ATTACHMENTS)) {
			ContainerHelper.loadAllItems(ModRegistry.getCompound(tag, TAG_ATTACHMENTS), attachments, registries);
		}
		brewingTea = ModRegistry.getBool(tag, TAG_BREWING_TEA, false);
		brewProgress = ModRegistry.getInt(tag, TAG_BREW_PROGRESS, 0);
		playerOwned = ModRegistry.getBool(tag, TAG_PLAYER_OWNED, false);
		totalCupsSold = ModRegistry.getInt(tag, TAG_CUPS_SOLD, 0);
		totalEmeraldsEarned = ModRegistry.getInt(tag, TAG_EMERALDS_EARNED, 0);
		stoveMode = parseStoveMode(ModRegistry.getString(tag, TAG_STOVE_MODE, ""));
		potState.load(tag, "PotBoilProgress", "PotCooked", "PotBoilingWater", "PotStage", "PotSlot");
		panState.load(tag, "PanSlot", "PanTick");
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			roastTypes[i] = ModRegistry.getInt(tag, "RoastType" + i, 0);
			roastTicks[i] = ModRegistry.getInt(tag, "RoastTick" + i, 0);
		}
		boardType = ModRegistry.getInt(tag, "BoardType", 0);
		boardItemCode = ModRegistry.getInt(tag, "BoardItem", 0);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, chestItems, registries);
		CompoundTag attTag = new CompoundTag();
		ContainerHelper.saveAllItems(attTag, attachments, registries);
		tag.put(TAG_ATTACHMENTS, attTag);
		tag.putBoolean(TAG_BREWING_TEA, brewingTea);
		tag.putInt(TAG_BREW_PROGRESS, brewProgress);
		tag.putBoolean(TAG_PLAYER_OWNED, playerOwned);
		tag.putInt(TAG_CUPS_SOLD, totalCupsSold);
		tag.putInt(TAG_EMERALDS_EARNED, totalEmeraldsEarned);
		tag.putString(TAG_STOVE_MODE, stoveMode.name());
		potState.save(tag, "PotBoilProgress", "PotCooked", "PotBoilingWater", "PotStage", "PotSlot");
		panState.save(tag, "PanSlot", "PanTick");
		for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
			tag.putInt("RoastType" + i, roastTypes[i]);
			tag.putInt("RoastTick" + i, roastTicks[i]);
		}
		tag.putInt("BoardType", boardType);
		tag.putInt("BoardItem", boardItemCode);
	}
	*///?}

	private static StoveMode parseStoveMode(String raw) {
		for (StoveMode mode : StoveMode.values()) {
			if (mode.name().equals(raw)) {
				return mode;
			}
		}
		return StoveMode.NONE;
	}

	//? if >=1.21.5 {
	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		chestItems.clear();
		components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(chestItems);
	}
	//?} else {
	/*@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
		super.applyImplicitComponents(components);
		chestItems.clear();
		components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(chestItems);
	}
	*///?}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		if (!isEmpty()) {
			builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(chestItems));
		}
	}

	//? if >=1.21.5 {
	@Override
	//?}
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		// Only drop counter attachments and stove items; chestItems stay preserved inside the dropped cart item
		if (level != null) {
			TeaStallRegistry.untrackCart(level, pos);
			Containers.dropContents(level, pos, attachments);
			if (stoveMode == StoveMode.POT) {
				ItemStack potDrop = new ItemStack(SpiceFeature.COOKING_POT_ITEM);
				if (potState.getStage() == PotStage.WATER && potState.isEmpty()) {
					if (potState.isBoilingWater()) {
						CookingPotItem.setHasBoilingWater(potDrop, true);
					} else {
						CookingPotItem.setHasWater(potDrop, true);
					}
				}
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, potDrop);
				for (ItemStack drop : potState.drainAll()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, drop);
				}
			} else if (stoveMode == StoveMode.PAN) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, new ItemStack(SpiceFeature.FRYING_PAN_ITEM));
				for (ItemStack drop : panState.drainAll()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, drop);
				}
			} else if (stoveMode == StoveMode.ROAST) {
				for (int i = 0; i < MAX_ROAST_SLOTS; i++) {
					if (roastTypes[i] > 0) {
						Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
								FirewoodPileBlockEntity.toResultStack(roastTypes[i], roastTicks[i]));
						roastTypes[i] = 0;
						roastTicks[i] = 0;
					}
				}
			}
			stoveMode = StoveMode.NONE;
			if (boardItemCode > 0) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, getCuttingBoardItemStack());
				boardItemCode = 0;
			}
			if (boardType > 0) {
				ItemStack boardDrop = switch (boardType) {
					case 1 -> new ItemStack(SpiceFeature.WOODEN_CUTTING_BOARD_ITEM);
					case 2 -> new ItemStack(SpiceFeature.ROUND_WOODEN_CUTTING_BOARD_ITEM);
					case 3 -> new ItemStack(SpiceFeature.PLASTIC_CUTTING_BOARD_ITEM);
					default -> ItemStack.EMPTY;
				};
				if (!boardDrop.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, boardDrop);
				}
				boardType = 0;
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
