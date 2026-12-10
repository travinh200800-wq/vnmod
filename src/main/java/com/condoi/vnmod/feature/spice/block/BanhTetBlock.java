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
 * Đòn Bánh Tét 3D đặt ra thế giới — 10 trạng thái (cuts=0..9) cho 10 lần cắt.
 * Mỗi lần chuột phải (tay không hoặc cầm dao) cắt ra 1 Khoanh Bánh Tét và để lộ vỏ lá chuối quanh bánh.
 */
public class BanhTetBlock extends Block {

	public static final int MAX_CUTS = 9;
	public static final int TOTAL_SLICES = 10;

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final IntegerProperty CUTS = IntegerProperty.create("cuts", 0, MAX_CUTS);

	private static final VoxelShape SHAPE_NS = Block.box(1.0, 0.0, 4.2, 15.0, 6.4, 11.8);
	private static final VoxelShape SHAPE_EW = Block.box(4.2, 0.0, 1.0, 11.8, 6.4, 15.0);

	public BanhTetBlock(Properties properties) {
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
		Direction facing = state.getValue(FACING);
		return (facing == Direction.EAST || facing == Direction.WEST) ? SHAPE_EW : SHAPE_NS;
	}

	private static boolean isKnife(ItemStack stack) {
		return stack.is(SpiceFeature.CLEAVER_KNIFE)
				|| stack.is(SpiceFeature.SLICING_KNIFE)
				|| stack.is(SpiceFeature.SMALL_KITCHEN_KNIFE)
				|| stack.is(SpiceFeature.PEELER_KNIFE);
	}

	private InteractionResult sliceBanhTet(BlockState state, Level level, BlockPos pos, Player player) {
		if (!level.isClientSide()) {
			int cuts = state.getValue(CUTS);
			ModRegistry.giveItem(player, new ItemStack(SpiceFeature.BANH_TET_SLICE));
			level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.7f, 1.35f + cuts * 0.04f);

			if (cuts >= MAX_CUTS) {
				level.removeBlock(pos, false);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.banh_tet_finished"), true);
				}
			} else {
				int nextCuts = cuts + 1;
				level.setBlock(pos, state.setValue(CUTS, nextCuts), Block.UPDATE_ALL);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable(
							"message.vnmod.banh_tet_cut_progress", nextCuts, TOTAL_SLICES), true);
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
			return sliceBanhTet(state, level, pos, player);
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
			sliceBanhTet(state, level, pos, player);
			return ItemInteractionResult.SUCCESS;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
	) {
		return sliceBanhTet(state, level, pos, player);
	}
}
