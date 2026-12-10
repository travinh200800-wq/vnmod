package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bánh Chưng 3D Miền Bắc đặt ra thế giới — 8 trạng thái (cuts=0..7) cho 8 lần cắt.
 * Mỗi lần chuột phải (tay không hoặc cầm dao) cắt ra 1 Miếng Bánh Chưng và lộ vỏ lá dong quanh bánh.
 */
public class BanhChungBlock extends Block {

	public static final int MAX_CUTS = 7;
	public static final int TOTAL_PIECES = 8;

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final IntegerProperty CUTS = IntegerProperty.create("cuts", 0, MAX_CUTS);

	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 4.6, 14.0);

	public BanhChungBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(CUTS, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, CUTS);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	private static boolean isKnife(ItemStack stack) {
		return stack.is(SpiceFeature.CLEAVER_KNIFE)
				|| stack.is(SpiceFeature.SLICING_KNIFE)
				|| stack.is(SpiceFeature.SMALL_KITCHEN_KNIFE)
				|| stack.is(SpiceFeature.PEELER_KNIFE);
	}

	private InteractionResult sliceBanhChung(BlockState state, Level level, BlockPos pos, Player player) {
		if (!level.isClientSide()) {
			int cuts = state.getValue(CUTS);
			ModRegistry.giveItem(player, new ItemStack(SpiceFeature.BANH_CHUNG_PIECE));
			level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.7f, 1.3f + cuts * 0.05f);

			if (cuts >= MAX_CUTS) {
				level.removeBlock(pos, false);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.banh_chung_finished"), true);
				}
			} else {
				int nextCuts = cuts + 1;
				level.setBlock(pos, state.setValue(CUTS, nextCuts), Block.UPDATE_ALL);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable(
							"message.vnmod.banh_chung_cut_progress", nextCuts, TOTAL_PIECES), true);
				}
			}
		}
		return InteractionResult.SUCCESS;
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit
	) {
		if (stack.isEmpty() || isKnife(stack)) {
			return sliceBanhChung(state, level, pos, player);
		}
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit
	) {
		if (stack.isEmpty() || isKnife(stack)) {
			sliceBanhChung(state, level, pos, player);
			return ItemInteractionResult.SUCCESS;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
	) {
		return sliceBanhChung(state, level, pos, player);
	}
}
