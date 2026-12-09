package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.condoi.vnmod.feature.teaset.blockentity.PlateBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Ceramic snack plate (Đĩa Hướng Dương) holding up to 16 roasted sunflower seeds for sharing at tea tables.
 */
public class PlateBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<PlateBlock> CODEC = simpleCodec(PlateBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}
	public enum MangoSliceType implements StringRepresentable {
		NONE("none"),
		GREEN("green"),
		RIPE("ripe");
		private final String n;
		MangoSliceType(String n) { this.n = n; }
		@Override public String getSerializedName() { return n; }
	}
	public enum SaltDipType implements StringRepresentable {
		NONE("none"),
		CHILI_SALT("chili_salt"),
		SHRIMP_CHILI_SALT("shrimp_chili_salt");
		private final String n;
		SaltDipType(String n) { this.n = n; }
		@Override public String getSerializedName() { return n; }
	}
	public static final BooleanProperty FILLED = BooleanProperty.create("filled");
	public static final EnumProperty<MangoSliceType> MANGO = EnumProperty.create("mango", MangoSliceType.class);
	public static final IntegerProperty MANGO_COUNT = IntegerProperty.create("mango_count", 0, 4);
	public static final EnumProperty<SaltDipType> SALT_DIP = EnumProperty.create("salt_dip", SaltDipType.class);
	private static final VoxelShape SHAPE_EMPTY = Block.box(4.2, 0.0, 4.2, 11.8, 0.9, 11.8);
	private static final VoxelShape SHAPE_FILLED = Block.box(4.2, 0.0, 4.2, 11.8, 1.9, 11.8);
	private static final VoxelShape SHAPE_WITH_GLASS = Block.box(4.2, 0.0, 4.2, 11.8, 4.9, 11.8);

	public PlateBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FILLED, false).setValue(MANGO, MangoSliceType.NONE).setValue(MANGO_COUNT, 0).setValue(SALT_DIP, SaltDipType.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FILLED, MANGO, MANGO_COUNT, SALT_DIP);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PlateBlockEntity(pos, state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (level.getBlockEntity(pos) instanceof PlateBlockEntity plateBe && plateBe.hasGlassCup()) {
			return SHAPE_WITH_GLASS;
		}
		return state.getValue(FILLED) ? SHAPE_FILLED : SHAPE_EMPTY;
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		return handleItemUse(stack, state, level, pos, player, hand, hitResult);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		return ModRegistry.toItemInteraction(handleItemUse(stack, state, level, pos, player, hand, hitResult));
	}
	*///?}

	private InteractionResult handleItemUse(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof PlateBlockEntity plateBe)) {
			return InteractionResult.PASS;
		}

		if (plateBe.hasGlassCup() && plateBe.tryMixGlassCup(level, pos, player, hand, stack)) {
			return InteractionResult.SUCCESS;
		}

		// Serve Green/Ripe Mango Slices (up to 4) + Chili Salt / Shrimp Chili Salt dip on Ceramic Plate (Đĩa Sứ)!
		if (!state.getValue(FILLED) && !plateBe.hasGlassCup()) {
			MangoSliceType curType = state.getValue(MANGO);
			int curCount = state.getValue(MANGO_COUNT);
			if (stack.is(SpiceFeature.SLICED_GREEN_MANGO) && (curType == MangoSliceType.NONE || curType == MangoSliceType.GREEN) && curCount < 4) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(MANGO, MangoSliceType.GREEN).setValue(MANGO_COUNT, curCount + 1), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7f, 1.2f);
				}
				return InteractionResult.SUCCESS;
			}
			if (stack.is(SpiceFeature.SLICED_RIPE_MANGO) && (curType == MangoSliceType.NONE || curType == MangoSliceType.RIPE) && curCount < 4) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(MANGO, MangoSliceType.RIPE).setValue(MANGO_COUNT, curCount + 1), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7f, 1.2f);
				}
				return InteractionResult.SUCCESS;
			}
			// Add Chili Salt or Shrimp Chili Salt dip (from item or Glass Jar!)
			if (state.getValue(SALT_DIP) == SaltDipType.NONE) {
				boolean isChiliSalt = stack.is(SpiceFeature.CHILI_SALT)
						|| (stack.is(SpiceFeature.GLASS_JAR_ITEM) && KitchenJarItem.getContents(stack) == JarContents.CHILI_SALT && KitchenJarItem.getUses(stack) > 0);
				boolean isShrimpSalt = stack.is(SpiceFeature.SHRIMP_CHILI_SALT)
						|| (stack.is(SpiceFeature.GLASS_JAR_ITEM) && KitchenJarItem.getContents(stack) == JarContents.SHRIMP_CHILI_SALT && KitchenJarItem.getUses(stack) > 0);
				if (isChiliSalt || isShrimpSalt) {
					if (!level.isClientSide()) {
						SaltDipType dip = isShrimpSalt ? SaltDipType.SHRIMP_CHILI_SALT : SaltDipType.CHILI_SALT;
						level.setBlock(pos, state.setValue(SALT_DIP, dip), Block.UPDATE_ALL);
						if (!ModRegistry.isCreative(player)) {
							if (stack.is(SpiceFeature.GLASS_JAR_ITEM)) KitchenJarItem.consumeUses(stack, player, hand, 1);
							else stack.shrink(1);
						}
						level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.3f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable(isShrimpSalt ? "message.vnmod.plate.added_shrimp_salt" : "message.vnmod.plate.added_chili_salt"), true);
						}
					}
					return InteractionResult.SUCCESS;
				}
			}
		}

		if (stack.is(TeaSetFeature.GLASS_CUP.asItem())) {
			if (!level.isClientSide() && plateBe.tryPlaceGlassCup(stack, !ModRegistry.isCreative(player))) {
				level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		if (stack.is(TeaSetFeature.SUNFLOWER_SEEDS) && !plateBe.hasGlassCup()) {
			if (!level.isClientSide()) {
				int added = plateBe.tryAddSeeds(stack, !ModRegistry.isCreative(player));
				if (added > 0) {
					level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.65f, 1.3f);
					sendActionBar(player, Component.translatable("message.vnmod.plate.added",
							plateBe.getSeedCount(), PlateBlockEntity.MAX_SEEDS));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.plate.full",
							plateBe.getSeedCount(), PlateBlockEntity.MAX_SEEDS));
				}
			}
			return InteractionResult.SUCCESS;
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		int mCount = state.getValue(MANGO_COUNT);
		if (mCount > 0) {
			if (!level.isClientSide() && player.canEat(false)) {
				SaltDipType dip = state.getValue(SALT_DIP);
				boolean ripe = state.getValue(MANGO) == MangoSliceType.RIPE;
				int food = (ripe ? 3 : 2) + (dip == SaltDipType.SHRIMP_CHILI_SALT ? 3 : (dip == SaltDipType.CHILI_SALT ? 2 : 0));
				float sat = 0.4f + (dip != SaltDipType.NONE ? 0.3f : 0.0f);
				player.getFoodData().eat(food, sat);
				int rem = mCount - 1;
				BlockState next = state.setValue(MANGO_COUNT, rem);
				if (rem <= 0) {
					next = next.setValue(MANGO, MangoSliceType.NONE).setValue(SALT_DIP, SaltDipType.NONE);
				}
				level.setBlock(pos, next, Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.7f, 1.15f);
				if (player instanceof ServerPlayer sp && dip != SaltDipType.NONE) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.plate.ate_mango_dip"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (!(level.getBlockEntity(pos) instanceof PlateBlockEntity plateBe) || !plateBe.hasAnyContent()) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			if (player.isShiftKeyDown()) {
				ItemStack taken = plateBe.hasGlassCup() ? plateBe.tryTakeGlassCup() : plateBe.tryTakeAll();
				if (!taken.isEmpty()) {
					ModRegistry.giveItem(player, taken);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.2f);
				}
				return InteractionResult.SUCCESS;
			}

			if (plateBe.hasGlassCup()) {
				if (plateBe.tryDrinkGlassCup(level, player)) {
					return InteractionResult.SUCCESS;
				}
				ItemStack taken = plateBe.tryTakeGlassCup();
				if (!taken.isEmpty()) {
					ModRegistry.giveItem(player, taken);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.2f);
				}
				return InteractionResult.SUCCESS;
			}

			if (plateBe.tryEatOne()) {
				player.getFoodData().eat(1, 0.2f);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.7f, 1.15f + level.getRandom().nextFloat() * 0.2f);
				sendActionBar(player, Component.translatable("message.vnmod.plate.snacked",
						plateBe.getSeedCount(), PlateBlockEntity.MAX_SEEDS));
			}
		}

		return InteractionResult.SUCCESS;
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PlateBlockEntity plateBe) {
			plateBe.preRemoveSideEffects(pos, state);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
