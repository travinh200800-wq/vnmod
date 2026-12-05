package com.condoi.vnmod.core.block;

import com.condoi.vnmod.core.VnModHarvestConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

/**
 * Shared 5-stage crop block (age 0..4) with configurable harvest yields (config/vnmod_harvest.json).
 */
public class VnCropBlock extends CropBlock {
	public static final int MAX_AGE = 4;
	public static final IntegerProperty AGE = BlockStateProperties.AGE_4;
	private static final int REGROW_AGE_AFTER_HARVEST = 1;
	private static final List<Block> REGISTERED_CROPS = new CopyOnWriteArrayList<>();

	private final Supplier<Item> seedSupplier;
	private final Supplier<Item> leafSupplier;
	private final VoxelShape[] shapes;

	public VnCropBlock(
			Properties properties,
			Supplier<Item> seedSupplier,
			Supplier<Item> leafSupplier,
			VoxelShape[] shapes
	) {
		super(properties);
		this.seedSupplier = seedSupplier;
		this.leafSupplier = leafSupplier;
		this.shapes = shapes;
		REGISTERED_CROPS.add(this);
	}

	public static List<Block> getAllRegisteredCrops() {
		return Collections.unmodifiableList(REGISTERED_CROPS);
	}

	@Override
	protected IntegerProperty getAgeProperty() {
		return AGE;
	}

	@Override
	public int getMaxAge() {
		return MAX_AGE;
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return seedSupplier.get();
	}

	@Override
	protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
		return floor.is(Blocks.FARMLAND);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos below = pos.below();
		BlockState floor = level.getBlockState(below);
		if (getAge(state) == 0) {
			return floor.is(Blocks.FARMLAND);
		}
		return floor.is(Blocks.FARMLAND) || floor.is(BlockTags.DIRT);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(3) != 0) {
			super.randomTick(state, level, pos, random);
		}
	}

	@Override
	protected int getBonemealAgeIncrease(Level level) {
		return Math.max(1, super.getBonemealAgeIncrease(level) / 2);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return shapes[Math.min(getAge(state), shapes.length - 1)];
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
			VnModHarvestConfig.DropEntry cfg = VnModHarvestConfig.get(this);
			int dropCount = cfg.rollPrimary(random);
			popResource(level, pos, new ItemStack(leafSupplier.get(), dropCount));
			if (random.nextFloat() < cfg.seedChance) {
				popResource(level, pos, new ItemStack(seedSupplier.get(), 1));
			}

			level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0f, 0.9f + random.nextFloat() * 0.2f);
			BlockState regrownState = getStateForAge(REGROW_AGE_AFTER_HARVEST);
			level.setBlock(pos, regrownState, Block.UPDATE_CLIENTS);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, regrownState));
		}

		return InteractionResult.SUCCESS;
	}
}
