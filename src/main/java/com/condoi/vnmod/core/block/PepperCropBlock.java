package com.condoi.vnmod.core.block;

import com.condoi.vnmod.core.VnModHarvestConfig;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Unified Vietnamese Pepper Vine (Cây Hồ Tiêu) with 7 stages (age 0..6):
 * - age 0..3: climbing vine growth & young buds (regrows back to age 2 after harvest)
 * - age 4: Tiêu Xanh (chín non)
 * - age 5: Tiêu Đỏ (chín)
 * - age 6: Tiêu Đen (chín quá)
 * Holding Bone Meal always fertilizes up to age 6 instead of accidentally harvesting at age 4 or 5!
 */
public class PepperCropBlock extends CropBlock {
	public static final int MAX_AGE = 6;
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, MAX_AGE);
	private static final int REGROW_AGE = 2;

	private final Supplier<Item> seedSupplier;
	private final Supplier<Item> greenSupplier;
	private final Supplier<Item> redSupplier;
	private final Supplier<Item> blackSupplier;
	private final VoxelShape[] shapes;

	public PepperCropBlock(
			Properties properties,
			Supplier<Item> seedSupplier,
			Supplier<Item> greenSupplier,
			Supplier<Item> redSupplier,
			Supplier<Item> blackSupplier,
			VoxelShape[] shapes
	) {
		super(properties);
		this.seedSupplier = seedSupplier;
		this.greenSupplier = greenSupplier;
		this.redSupplier = redSupplier;
		this.blackSupplier = blackSupplier;
		this.shapes = shapes;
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
		// Advance 1 stage per bonemeal so players can stop cleanly at Green (4), Red (5), or Black (6).
		return 1;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return shapes[Math.min(getAge(state), shapes.length - 1)];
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
		// Skip harvest and pass directly to BoneMealItem when fertilizing before max age (6)
		if (stack.is(Items.BONE_MEAL) && !isMaxAge(state)) {
			return InteractionResult.PASS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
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
		if (stack.is(Items.BONE_MEAL) && !isMaxAge(state)) {
			return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		int age = getAge(state);
		if (age < 4) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			RandomSource random = level.getRandom();
			Item drop;
			VnModHarvestConfig.DropEntry cfg;
			if (age == 4) {
				drop = greenSupplier.get();
				cfg = VnModHarvestConfig.get("pepper_crop_green");
			} else if (age == 5) {
				drop = redSupplier.get();
				cfg = VnModHarvestConfig.get("pepper_crop_red");
			} else {
				drop = blackSupplier.get();
				cfg = VnModHarvestConfig.get("pepper_crop_black");
			}

			popResource(level, pos, new ItemStack(drop, cfg.rollPrimary(random)));
			if (random.nextFloat() < cfg.seedChance) {
				popResource(level, pos, new ItemStack(seedSupplier.get(), 1));
			}

			level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0f, 0.9f + random.nextFloat() * 0.2f);
			BlockState regrown = getStateForAge(REGROW_AGE);
			level.setBlock(pos, regrown, Block.UPDATE_CLIENTS);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, regrown));
		}

		return InteractionResult.SUCCESS;
	}
}
