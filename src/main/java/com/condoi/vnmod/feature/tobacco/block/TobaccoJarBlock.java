package com.condoi.vnmod.feature.tobacco.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.tobacco.blockentity.TobaccoJarBlockEntity;
import com.condoi.vnmod.feature.tobacco.item.BambooPipeItem;
import com.condoi.vnmod.feature.tobacco.item.RusticTobaccoPouchItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Traditional Vietnamese ceramic tobacco jar (Hũ Thuốc Lào) for storing up to 8 stacks (512) of
 * shredded rustic tobacco without a GUI. Supports direct loading into a Bamboo Pipe and pouch transfers.
 */
public class TobaccoJarBlock extends HorizontalDirectionalBlock implements EntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<TobaccoJarBlock> CODEC = simpleCodec(TobaccoJarBlock::new);

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	*///?}
	public static final BooleanProperty OPEN = BooleanProperty.create("open");
	private static final VoxelShape SHAPE_CLOSED = Block.box(5.0, 0.0, 5.0, 11.0, 7.2, 11.0);
	private static final VoxelShape SHAPE_OPEN = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

	public TobaccoJarBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(OPEN, false));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(OPEN, false);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, OPEN);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TobaccoJarBlockEntity(pos, state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(OPEN) ? SHAPE_OPEN : SHAPE_CLOSED;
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
		if (!(level.getBlockEntity(pos) instanceof TobaccoJarBlockEntity jarBe)) {
			return InteractionResult.PASS;
		}

		// 1. Insert loose shredded rustic tobacco
		if (stack.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED)) {
			if (!level.isClientSide()) {
				openLidIfNeeded(level, pos, state);
				int inserted = jarBe.tryInsert(stack, !ModRegistry.isCreative(player));
				if (inserted > 0) {
					level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.75f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.inserted",
							inserted, jarBe.getTotalCount(), TobaccoJarBlockEntity.MAX_CAPACITY));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.full",
							jarBe.getTotalCount(), TobaccoJarBlockEntity.MAX_CAPACITY));
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Transfer between Rustic Tobacco Pouch and Jar
		if (stack.is(TobaccoFeature.RUSTIC_TOBACCO_POUCH)) {
			if (!level.isClientSide()) {
				openLidIfNeeded(level, pos, state);
				int pouchStored = RusticTobaccoPouchItem.getStored(stack);
				if (pouchStored > 0) {
					int inserted = jarBe.tryInsertCount(pouchStored);
					if (inserted > 0) {
						if (!ModRegistry.isCreative(player)) {
							RusticTobaccoPouchItem.setStored(stack, pouchStored - inserted);
						}
						level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.75f, 1.15f);
						sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.inserted",
								inserted, jarBe.getTotalCount(), TobaccoJarBlockEntity.MAX_CAPACITY));
					} else {
						sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.full",
								jarBe.getTotalCount(), TobaccoJarBlockEntity.MAX_CAPACITY));
					}
				} else {
					int taken = jarBe.tryTakeUpTo(RusticTobaccoPouchItem.MAX_CAPACITY);
					if (taken > 0) {
						RusticTobaccoPouchItem.setStored(stack, taken);
						level.playSound(null, pos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 0.75f, 1.15f);
						sendActionBar(player, Component.translatable("message.vnmod.pouch.packed",
								taken, taken, RusticTobaccoPouchItem.MAX_CAPACITY));
					} else {
						sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.empty"));
					}
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 3. Load held Bamboo Pipe directly from the jar
		if (stack.is(TobaccoFeature.BAMBOO_PIPE) && !BambooPipeItem.isLoaded(stack)) {
			if (!level.isClientSide()) {
				if (ModRegistry.isCreative(player) || jarBe.tryConsumeOne()) {
					openLidIfNeeded(level, pos, state);
					BambooPipeItem.setLoaded(stack, true);
					level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.8f, 1.1f);
					sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.loaded_pipe",
							jarBe.getTotalCount(), TobaccoJarBlockEntity.MAX_CAPACITY));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.empty"));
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
		if (!(level.getBlockEntity(pos) instanceof TobaccoJarBlockEntity jarBe)) {
			return InteractionResult.PASS;
		}

		boolean isOpen = state.getValue(OPEN);

		if (player.isShiftKeyDown()) {
			if (isOpen) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_ALL);
					level.playSound(null, pos, SoundEvents.DECORATED_POT_STEP, SoundSource.BLOCKS, 0.7f, 1.0f);
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		}

		if (!isOpen) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.DECORATED_POT_HIT, SoundSource.BLOCKS, 0.7f, 1.2f);
				sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.status",
						jarBe.getTotalCount(), TobaccoJarBlockEntity.MAX_CAPACITY));
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide()) {
			ItemStack taken = jarBe.tryTakeStack();
			if (!taken.isEmpty()) {
				int count = taken.getCount();
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 0.75f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.taken",
						count, jarBe.getTotalCount(), TobaccoJarBlockEntity.MAX_CAPACITY));
			} else {
				sendActionBar(player, Component.translatable("message.vnmod.tobacco_jar.empty"));
			}
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()
				&& player.isCreative()
				&& level.getBlockEntity(pos) instanceof TobaccoJarBlockEntity jarBe
				&& !jarBe.isEmpty()) {
			ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, jarBe.toItemStack());
			drop.setDefaultPickUpDelay();
			level.addFreshEntity(drop);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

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
		if (level.getBlockEntity(pos) instanceof TobaccoJarBlockEntity jarBe) {
			return Math.round((jarBe.getTotalCount() / (float) TobaccoJarBlockEntity.MAX_CAPACITY) * 15.0f);
		}
		return 0;
	}

	private static void openLidIfNeeded(Level level, BlockPos pos, BlockState state) {
		if (!state.getValue(OPEN)) {
			level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.DECORATED_POT_HIT, SoundSource.BLOCKS, 0.65f, 1.2f);
		}
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
