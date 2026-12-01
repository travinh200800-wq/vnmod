package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.blockentity.TeaTrayBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Interactive aluminum tea tray (khay trà) holding 1 teapot and up to 8 cups.
 * Uses a single blockstate while {@link TeaTrayBlockEntity} manages and syncs all cup/teapot visuals.
 */
public class TeaTrayBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<TeaTrayBlock> CODEC = simpleCodec(TeaTrayBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}
	private static final VoxelShape SHAPE_EMPTY = Block.box(0.5, 0.0, 0.5, 15.5, 1.2, 15.5);
	private static final VoxelShape SHAPE_WITH_CUPS = Block.box(0.5, 0.0, 0.5, 15.5, 2.6, 15.5);
	private static final VoxelShape SHAPE_WITH_TEAPOT = Shapes.or(
			SHAPE_EMPTY,
			Block.box(5.5, 1.2, 5.5, 10.5, 7.8, 10.5)
	);

	public TeaTrayBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TeaTrayBlockEntity(pos, state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray) {
			if (tray.hasTeapot()) {
				return SHAPE_WITH_TEAPOT;
			}
			if (tray.getCupCount() > 0) {
				return SHAPE_WITH_CUPS;
			}
		}
		return SHAPE_EMPTY;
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
		if (!(level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray)) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			return tryTakeFromTray(level, pos, player, tray, true);
		}

		boolean consume = !ModRegistry.isCreative(player);
		if (tray.tryMixGlass(level, pos, player, hand, stack)) {
			return InteractionResult.SUCCESS;
		}

		if (stack.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			if (!level.isClientSide() && tray.tryPlaceTeapot(stack, consume)) {
				level.playSound(null, pos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		if (stack.is(TeaSetFeature.TEACUP.asItem()) || stack.is(TeaSetFeature.GLASS_CUP.asItem())) {
			if (!level.isClientSide() && tray.tryPlaceCup(stack, consume)) {
				level.playSound(null, pos, SoundEvents.DECORATED_POT_STEP, SoundSource.BLOCKS, 0.8f, 1.35f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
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
		if (!(level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray)) {
			return InteractionResult.PASS;
		}

		if (!tray.hasTeapot() && tray.getCupCount() <= 0) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			return tryTakeFromTray(level, pos, player, tray, true);
		}

		if (!level.isClientSide()) {
			if (tray.hasBrewedTeapot() && tray.hasAnyEmptyCup() && tray.tryPourCups()) {
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.25f);
				return InteractionResult.SUCCESS;
			}

			ItemStack filledCup = tray.tryTakeFilledCup();
			if (!filledCup.isEmpty()) {
				ModRegistry.giveItem(player, filledCup);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.2f);
				return InteractionResult.SUCCESS;
			}

			ItemStack anyCup = tray.tryTakeCup();
			if (!anyCup.isEmpty()) {
				ModRegistry.giveItem(player, anyCup);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.15f);
				return InteractionResult.SUCCESS;
			}
		}

		return InteractionResult.SUCCESS;
	}

	private static InteractionResult tryTakeFromTray(
			Level level,
			BlockPos pos,
			Player player,
			TeaTrayBlockEntity tray,
			boolean teapotFirst
	) {
		if (!level.isClientSide()) {
			ItemStack taken = teapotFirst ? tray.tryTakeTeapot() : tray.tryTakeCup();
			if (taken.isEmpty()) {
				taken = teapotFirst ? tray.tryTakeCup() : tray.tryTakeTeapot();
			}
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 1.1f);
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.SUCCESS;
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray) {
			tray.preRemoveSideEffects(pos, state);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	//? if >=1.21.9 {
	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		return getAnalogOutput(level, pos);
	}
	//?} else {
	/*@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
		return getAnalogOutput(level, pos);
	}
	*///?}

	private static int getAnalogOutput(Level level, BlockPos pos) {
		if (level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray) {
			return tray.getCupCount() + (tray.hasTeapot() ? 1 : 0);
		}
		return 0;
	}
}
