package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if >=1.21.2 {
import net.minecraft.world.level.ScheduledTickAccess;
//?} else {
/*import net.minecraft.world.level.LevelAccessor;
*///?}

/**
 * Nấm Mèo (Mộc Nhĩ / Wood Ear Mushroom) growing horizontally on the side of any wooden log (BlockTags.LOGS).
 * - 4 stages (age 0..3), supports Bone Meal directly via useItemOn (compatible with all 50 MC 1.21-26.3 targets),
 *   and regrows from age 1 when right-click harvested at maturity!
 */
public class WoodEarMushroomBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	public static final int MAX_AGE = 3;

	private static final VoxelShape SHAPE_NORTH = Block.box(2.0, 2.0, 0.0, 14.0, 14.0, 6.0);
	private static final VoxelShape SHAPE_SOUTH = Block.box(2.0, 2.0, 10.0, 14.0, 14.0, 16.0);
	private static final VoxelShape SHAPE_WEST = Block.box(0.0, 2.0, 2.0, 6.0, 14.0, 14.0);
	private static final VoxelShape SHAPE_EAST = Block.box(10.0, 2.0, 2.0, 16.0, 14.0, 14.0);
	private static final VoxelShape SHAPE_DOWN = Block.box(2.0, 0.0, 2.0, 14.0, 6.0, 14.0);
	private static final VoxelShape SHAPE_UP = Block.box(2.0, 10.0, 2.0, 14.0, 16.0, 14.0);

	public WoodEarMushroomBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(AGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, AGE);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return state.getValue(AGE) < MAX_AGE;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int age = state.getValue(AGE);
		if (age < MAX_AGE && random.nextInt(4) == 0) {
			level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
		}
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		Direction facing = state.getValue(FACING);
		return level.getBlockState(pos.relative(facing)).is(BlockTags.LOGS);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = this.defaultBlockState();
		LevelReader level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		// Prefer the exact log face the player clicked (side, top, or bottom!)
		Direction clickedSupport = context.getClickedFace().getOpposite();
		BlockState direct = state.setValue(FACING, clickedSupport);
		if (direct.canSurvive(level, pos)) {
			return direct;
		}
		for (Direction dir : context.getNearestLookingDirections()) {
			BlockState candidate = state.setValue(FACING, dir);
			if (candidate.canSurvive(level, pos)) {
				return candidate;
			}
		}
		return null;
	}

	//? if >=1.21.2 {
	@Override
	protected BlockState updateShape(
			BlockState state,
			LevelReader level,
			ScheduledTickAccess scheduledTickAccess,
			BlockPos pos,
			Direction direction,
			BlockPos neighborPos,
			BlockState neighborState,
			RandomSource random
	) {
		if (direction == state.getValue(FACING) && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
	}
	//?} else {
	/*@Override
	protected BlockState updateShape(
			BlockState state,
			Direction direction,
			BlockState neighborState,
			LevelAccessor level,
			BlockPos pos,
			BlockPos neighborPos
	) {
		if (direction == state.getValue(FACING) && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}
	*///?}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case SOUTH -> SHAPE_SOUTH;
			case WEST -> SHAPE_WEST;
			case EAST -> SHAPE_EAST;
			case DOWN -> SHAPE_DOWN;
			case UP -> SHAPE_UP;
			default -> SHAPE_NORTH;
		};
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
		return handleItemUse(stack, state, level, pos, player)
				? InteractionResult.SUCCESS
				: super.useItemOn(stack, state, level, pos, player, hand, hitResult);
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
		return handleItemUse(stack, state, level, pos, player)
				? ItemInteractionResult.SUCCESS
				: ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	private boolean handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
		int age = state.getValue(AGE);
		if (stack.is(Items.BONE_MEAL) && age < MAX_AGE) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.HAPPY_VILLAGER,
							pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
							6, 0.25, 0.25, 0.25, 0.02);
				}
			}
			return true;
		}
		return false;
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (state.getValue(AGE) < MAX_AGE) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			int count = 2 + level.getRandom().nextInt(3); // 2-4 fresh wood ear mushrooms
			popResource(level, pos, new ItemStack(SpiceFeature.WOOD_EAR_MUSHROOM, count));
			level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.9f, 0.9f + level.getRandom().nextFloat() * 0.2f);
			BlockState regrown = state.setValue(AGE, 1);
			level.setBlock(pos, regrown, Block.UPDATE_CLIENTS);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, regrown));
		}
		return InteractionResult.SUCCESS;
	}
}
