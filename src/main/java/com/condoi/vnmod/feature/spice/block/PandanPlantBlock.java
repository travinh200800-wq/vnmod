package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cây Lá Dứa 3D (Vietnamese Fragrant Pandan Plant — Pandanus amaryllifolius):
 * - 3 growth stages (age 0..2), true 3D rosette of radiating sword-shaped pandan blades.
 * - Right-click when mature (age=2) harvests 2-4 Lá Dứa (pandan_leaf) and trims back to age=1!
 */
public class PandanPlantBlock extends Block {
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 2);
	private static final VoxelShape[] SHAPES = {
			Block.box(3.5, 0.0, 3.5, 12.5, 6.5, 12.5),
			Block.box(2.5, 0.0, 2.5, 13.5, 11.5, 13.5),
			Block.box(1.5, 0.0, 1.5, 14.5, 15.5, 14.5)
	};

	public PandanPlantBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AGE)];
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		return below.is(BlockTags.DIRT)
				|| below.is(BlockTags.SAND)
				|| below.is(Blocks.GRASS_BLOCK)
				|| below.is(Blocks.DIRT)
				|| below.is(Blocks.COARSE_DIRT)
				|| below.is(Blocks.PODZOL)
				|| below.is(Blocks.ROOTED_DIRT)
				|| below.is(Blocks.MUD)
				|| below.is(Blocks.MUDDY_MANGROVE_ROOTS)
				|| below.is(Blocks.MOSS_BLOCK)
				|| below.is(Blocks.FARMLAND)
				|| below.is(Blocks.CLAY);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return state.getValue(AGE) < 2;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int age = state.getValue(AGE);
		if (age < 2 && random.nextInt(5) == 0 && level.getRawBrightness(pos, 0) >= 8) {
			level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_ALL);
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL) && state.getValue(AGE) < 2) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				sl.levelEvent(1505, pos, 0);
				sl.setBlock(pos, state.setValue(AGE, Math.min(2, state.getValue(AGE) + 1)), Block.UPDATE_ALL);
			}
			return InteractionResult.SUCCESS;
		}
		if (state.getValue(AGE) >= 2) {
			harvestLeaves(state, level, pos);
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL) && state.getValue(AGE) < 2) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				sl.levelEvent(1505, pos, 0);
				sl.setBlock(pos, state.setValue(AGE, Math.min(2, state.getValue(AGE) + 1)), Block.UPDATE_ALL);
			}
			return ItemInteractionResult.SUCCESS;
		}
		if (state.getValue(AGE) >= 2) {
			harvestLeaves(state, level, pos);
			return ItemInteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(AGE) >= 2) {
			harvestLeaves(state, level, pos);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	private static void harvestLeaves(BlockState state, Level level, BlockPos pos) {
		if (!level.isClientSide()) {
			int count = 2 + level.getRandom().nextInt(3); // 2-4 lá dứa
			Block.popResource(level, pos, new ItemStack(SpiceFeature.PANDAN_LEAF, count));
			level.setBlock(pos, state.setValue(AGE, 1), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.9f, 1.1f);
		}
	}
}
