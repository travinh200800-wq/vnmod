package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
 * Hanging 3D Banana Bunch (Quầy Chuối treo cạnh thân trên dưới tán Cây Chuối):
 * - age=0: Quầy Chuối Xanh
 * - age=1: Quầy Chuối Chín Vàng (right-click or break to harvest Quầy Chuối!)
 */
public class BananaBunchBlock extends Block {
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 1);
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	private static final VoxelShape SHAPE = Block.box(3.5, 0.5, 3.5, 12.5, 16.0, 12.5);

	public BananaBunchBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction clicked = context.getClickedFace();
		Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
		return this.defaultBlockState().setValue(FACING, facing);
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

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return state.getValue(AGE) < 1;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		boolean supported = level.getBlockState(pos.above()).is(SpiceFeature.BANANA_LEAVES)
				|| level.getBlockState(pos.north()).is(SpiceFeature.BANANA_TRUNK)
				|| level.getBlockState(pos.south()).is(SpiceFeature.BANANA_TRUNK)
				|| level.getBlockState(pos.east()).is(SpiceFeature.BANANA_TRUNK)
				|| level.getBlockState(pos.west()).is(SpiceFeature.BANANA_TRUNK);
		if (!supported) {
			level.destroyBlock(pos, true);
			return;
		}
		if (state.getValue(AGE) < 1 && random.nextInt(5) == 0) {
			level.setBlock(pos, state.setValue(AGE, 1), Block.UPDATE_ALL);
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL) && state.getValue(AGE) < 1) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				sl.levelEvent(1505, pos, 0);
				sl.setBlock(pos, state.setValue(AGE, 1), Block.UPDATE_ALL);
			}
			return InteractionResult.SUCCESS;
		}
		harvestBunch(level, pos, player);
		return InteractionResult.SUCCESS;
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL) && state.getValue(AGE) < 1) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				sl.levelEvent(1505, pos, 0);
				sl.setBlock(pos, state.setValue(AGE, 1), Block.UPDATE_ALL);
			}
			return ItemInteractionResult.SUCCESS;
		}
		harvestBunch(level, pos, player);
		return ItemInteractionResult.SUCCESS;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		harvestBunch(level, pos, player);
		return InteractionResult.SUCCESS;
	}

	private static void harvestBunch(Level level, BlockPos pos, Player player) {
		if (!level.isClientSide()) {
			ModRegistry.giveItem(player, new ItemStack(SpiceFeature.BANANA_BUNCH_ITEM, 1));
			level.removeBlock(pos, false);
			level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.9f, 0.9f);
		}
	}
}
