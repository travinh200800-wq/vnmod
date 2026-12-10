package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MangoSaplingBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

	public MangoSaplingBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		return below.is(BlockTags.DIRT)
				|| below.is(Blocks.GRASS_BLOCK)
				|| below.is(Blocks.DIRT)
				|| below.is(Blocks.COARSE_DIRT)
				|| below.is(Blocks.PODZOL)
				|| below.is(Blocks.ROOTED_DIRT)
				|| below.is(Blocks.MYCELIUM)
				|| below.is(Blocks.MUD)
				|| below.is(Blocks.MUDDY_MANGROVE_ROOTS)
				|| below.is(Blocks.MOSS_BLOCK)
				|| below.is(Blocks.FARMLAND)
				|| below.is(Blocks.CLAY);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(7) == 0 && level.getMaxLocalRawBrightness(pos.above()) >= 9) {
			growMangoTree(level, pos, random);
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL)) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				sl.levelEvent(1505, pos, 0);
				if (sl.getRandom().nextInt(2) == 0) {
					growMangoTree(sl, pos, sl.getRandom());
				}
			}
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL)) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				sl.levelEvent(1505, pos, 0);
				if (sl.getRandom().nextInt(2) == 0) {
					growMangoTree(sl, pos, sl.getRandom());
				}
			}
			return ItemInteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	*///?}

	/**
	 * Grows a realistic spreading, multi-branched Vietnamese Mango Tree (Cây Xoài phân nhánh tán rộng)!
	 */
	public static void growMangoTree(ServerLevel level, BlockPos basePos, RandomSource random) {
		int trunkH = 4 + random.nextInt(2); // 4-5 blocks main trunk
		BlockState logY = SpiceFeature.MANGO_LOG.defaultBlockState();
		BlockState logX = logY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
		BlockState logZ = logY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
		BlockState leaves = SpiceFeature.MANGO_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 2);

		// 1. Sturdy main trunk
		for (int y = 0; y < trunkH; y++) {
			level.setBlock(basePos.above(y), logY, Block.UPDATE_ALL);
		}

		// 2. 4 Diagonal spreading branches splitting outward from upper trunk!
		BlockPos fork = basePos.above(trunkH - 1);
		int[][] branchDirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		for (int[] d : branchDirs) {
			int dx = d[0];
			int dz = d[1];
			BlockState bLog = dx != 0 ? logX : logZ;
			int len = 2 + random.nextInt(2); // 2-3 blocks outward
			BlockPos cur = fork;
			for (int step = 1; step <= len; step++) {
				cur = cur.offset(dx, step == 1 ? 1 : (random.nextBoolean() ? 1 : 0), dz);
				level.setBlock(cur, step == len ? logY : bLog, Block.UPDATE_ALL);
				// Add a lush leaf cluster around each branch tip!
				placeLeafCluster(level, cur, step == len ? 2 : 1, leaves, random);
			}
		}

		// 3. Full central dome crown on top of fork
		placeLeafCluster(level, fork.above(2), 2, leaves, random);
		placeLeafCluster(level, fork.above(3), 1, leaves, random);

		// 4. Hang 6-10 3D mangoes naturally underneath outer branch leaves!
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) continue;
				for (int dy = trunkH - 1; dy <= trunkH + 2; dy++) {
					BlockPos leafPos = basePos.offset(dx, dy, dz);
					BlockPos hangPos = leafPos.below();
					if (level.getBlockState(leafPos).is(SpiceFeature.MANGO_LEAVES)
							&& level.getBlockState(hangPos).isAir()
							&& level.getBlockState(hangPos.below()).isAir()
							&& random.nextInt(10) == 0) {
						int age = 1 + random.nextInt(2);
						level.setBlock(hangPos, SpiceFeature.MANGO_FRUIT.defaultBlockState().setValue(MangoFruitBlock.AGE, age), Block.UPDATE_ALL);
					}
				}
			}
		}
	}

	private static void placeLeafCluster(ServerLevel level, BlockPos center, int radius, BlockState leaves, RandomSource random) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
					int distSq = dx * dx + dz * dz + dy * dy * 2;
					if (distSq > radius * radius + 1) continue;
					if (distSq == radius * radius + 1 && random.nextBoolean()) continue;
					BlockPos p = center.offset(dx, dy, dz);
					if (level.getBlockState(p).isAir()) {
						level.setBlock(p, leaves, Block.UPDATE_ALL);
					}
				}
			}
		}
	}
}
