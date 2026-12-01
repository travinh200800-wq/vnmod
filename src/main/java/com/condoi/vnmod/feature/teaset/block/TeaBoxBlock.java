package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.blockentity.TeaBoxBlockEntity;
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
 * Shulker-like tin tea box (hộp trà) storing up to 10 stacks of dried tea leaves with no GUI.
 * Right-click to open/insert/take stacks; Shift+Right-Click to close lid; preserves contents when broken.
 */
public class TeaBoxBlock extends HorizontalDirectionalBlock implements EntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<TeaBoxBlock> CODEC = simpleCodec(TeaBoxBlock::new);

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	*///?}
	public static final BooleanProperty OPEN = BooleanProperty.create("open");
	private static final VoxelShape SHAPE_CLOSED = Block.box(5.4, 0.0, 5.4, 10.6, 7.75, 10.6);
	private static final VoxelShape SHAPE_OPEN = Block.box(5.4, 0.0, 5.4, 10.6, 6.45, 10.6);

	public TeaBoxBlock(Properties properties) {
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
		return new TeaBoxBlockEntity(pos, state);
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
		if (!(level.getBlockEntity(pos) instanceof TeaBoxBlockEntity boxBe)) {
			return InteractionResult.PASS;
		}

		if (stack.is(TeaSetFeature.DRIED_TEA_LEAVES)) {
			if (!level.isClientSide()) {
				if (!state.getValue(OPEN)) {
					level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
					level.playSound(null, pos, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.6f, 1.3f);
				}
				int inserted = boxBe.tryInsert(stack, !ModRegistry.isCreative(player));
				if (inserted > 0) {
					level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.75f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.tea_box.inserted",
							inserted, boxBe.getTotalCount(), TeaBoxBlockEntity.MAX_CAPACITY));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.tea_box.full",
							boxBe.getTotalCount(), TeaBoxBlockEntity.MAX_CAPACITY));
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
		if (!(level.getBlockEntity(pos) instanceof TeaBoxBlockEntity boxBe)) {
			return InteractionResult.PASS;
		}

		boolean isOpen = state.getValue(OPEN);

		if (player.isShiftKeyDown()) {
			if (isOpen) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_ALL);
					level.playSound(null, pos, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.6f, 1.3f);
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		}

		if (!isOpen) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.6f, 1.3f);
				sendActionBar(player, Component.translatable("message.vnmod.tea_box.status",
						boxBe.getTotalCount(), TeaBoxBlockEntity.MAX_CAPACITY));
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide()) {
			ItemStack taken = boxBe.tryTakeStack();
			if (!taken.isEmpty()) {
				int count = taken.getCount();
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 0.75f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.tea_box.taken",
						count, boxBe.getTotalCount(), TeaBoxBlockEntity.MAX_CAPACITY));
			} else {
				sendActionBar(player, Component.translatable("message.vnmod.tea_box.empty"));
			}
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && player.isCreative() && level.getBlockEntity(pos) instanceof TeaBoxBlockEntity boxBe && !boxBe.isEmpty()) {
			ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, boxBe.toItemStack());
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
		if (level.getBlockEntity(pos) instanceof TeaBoxBlockEntity boxBe) {
			return Math.round((boxBe.getTotalCount() / (float) TeaBoxBlockEntity.MAX_CAPACITY) * 15.0f);
		}
		return 0;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
