package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.block.VnCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
//? if >=1.21.2 {
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
//?} else {
/*import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Vietnamese Wetland Paddy Rice (Cây Lúa Nước):
 * - Implements {@link SimpleWaterloggedBlock}: plant directly into 1-block shallow water over
 *   Mud, Dirt, Farmland, or Clay for authentic flooded Vietnamese rice paddies!
 * - Grows 2x faster when waterlogged in shallow paddy water; still survives on wet Farmland/Mud.
 * - Right-click ripe Stage 4 rice to harvest Rice Panicles + Rice Seeds while preserving waterlogging!
 */
public class RiceCropBlock extends VnCropBlock implements SimpleWaterloggedBlock {
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	private final Supplier<Item> seedSupplier;
	private final Supplier<Item> panicleSupplier;

	public RiceCropBlock(
			Properties properties,
			Supplier<Item> seedSupplier,
			Supplier<Item> panicleSupplier,
			VoxelShape[] shapes
	) {
		super(properties, seedSupplier, panicleSupplier, shapes);
		this.seedSupplier = seedSupplier;
		this.panicleSupplier = panicleSupplier;
		registerDefaultState(this.stateDefinition.any()
				.setValue(AGE, 0)
				.setValue(WATERLOGGED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(WATERLOGGED);
	}

	public static boolean isPaddySoil(BlockState floor) {
		return floor.is(Blocks.MUD)
				|| floor.is(Blocks.FARMLAND)
				|| floor.is(Blocks.CLAY)
				|| floor.is(BlockTags.DIRT);
	}

	@Override
	protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
		return isPaddySoil(floor);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
		boolean inWater = fluid.getType() == Fluids.WATER && fluid.isSource();
		return defaultBlockState().setValue(WATERLOGGED, inWater);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		if (!state.getValue(WATERLOGGED)) {
			return false;
		}
		BlockPos below = pos.below();
		BlockState floor = level.getBlockState(below);
		// Strictly waterlogged in shallow 1-block water over paddy soil (Mud/Dirt/Farmland/Clay)!
		return isPaddySoil(floor) && level.getFluidState(pos.above()).isEmpty();
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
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
		if (state.getValue(WATERLOGGED)) {
			scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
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
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}
	*///?}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getRawBrightness(pos, 0) < 9) {
			return;
		}
		int age = getAge(state);
		if (age >= getMaxAge()) {
			return;
		}
		boolean flooded = state.getValue(WATERLOGGED);
		// Flooded paddy water grows 2x faster than dry mud/farmland!
		int chance = flooded ? 3 : 7;
		if (random.nextInt(chance) == 0) {
			level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
		}
	}

	@Override
	public void growCrops(Level level, BlockPos pos, BlockState state) {
		int nextAge = Math.min(getMaxAge(), getAge(state) + getBonemealAgeIncrease(level));
		level.setBlock(pos, state.setValue(AGE, nextAge), Block.UPDATE_CLIENTS);
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!isMaxAge(state)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			RandomSource random = level.getRandom();
			int panicles = 2 + random.nextInt(2); // 2..3 Bông Lúa
			int seeds = 1 + random.nextInt(2);    // 1..2 Hạt Thóc
			popResource(level, pos, new ItemStack(panicleSupplier.get(), panicles));
			popResource(level, pos, new ItemStack(seedSupplier.get(), seeds));
			level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0f, 0.95f + random.nextFloat() * 0.2f);
			// Preserve WATERLOGGED state when resetting to Stage 1!
			BlockState regrown = state.setValue(AGE, 1);
			level.setBlock(pos, regrown, Block.UPDATE_CLIENTS);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, regrown));
		}
		return InteractionResult.SUCCESS;
	}
}
