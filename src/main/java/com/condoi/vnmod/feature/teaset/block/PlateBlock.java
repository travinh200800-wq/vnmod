package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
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
	public static final BooleanProperty FILLED = BooleanProperty.create("filled");
	private static final VoxelShape SHAPE_EMPTY = Block.box(4.2, 0.0, 4.2, 11.8, 0.9, 11.8);
	private static final VoxelShape SHAPE_FILLED = Block.box(4.2, 0.0, 4.2, 11.8, 1.9, 11.8);
	private static final VoxelShape SHAPE_WITH_GLASS = Block.box(4.2, 0.0, 4.2, 11.8, 4.9, 11.8);

	public PlateBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FILLED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FILLED);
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
