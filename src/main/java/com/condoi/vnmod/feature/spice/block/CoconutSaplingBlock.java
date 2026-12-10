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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mầm Dừa (Coconut Sapling) — grows on sand, dirt, grass, or mud into a tall woody Coconut Palm
 * with a curved wooden trunk, multi-block arching palm canopy (25+ leaf blocks), and hanging coconuts.
 */
public class CoconutSaplingBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(3.5, 0.0, 3.5, 12.5, 11.0, 12.5);

	public CoconutSaplingBlock(Properties properties) {
		super(properties);
	}

	public static boolean isValidCoconutSoil(BlockState below) {
		return below.is(BlockTags.SAND)
				|| below.is(BlockTags.DIRT)
				|| below.is(Blocks.SAND)
				|| below.is(Blocks.RED_SAND)
				|| below.is(Blocks.GRASS_BLOCK)
				|| below.is(Blocks.DIRT)
				|| below.is(Blocks.COARSE_DIRT)
				|| below.is(Blocks.PODZOL)
				|| below.is(Blocks.ROOTED_DIRT)
				|| below.is(Blocks.MUD)
				|| below.is(Blocks.MUDDY_MANGROVE_ROOTS)
				|| below.is(Blocks.MOSS_BLOCK)
				|| below.is(Blocks.CLAY);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return isValidCoconutSoil(level.getBlockState(pos.below()));
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(7) == 0 && level.getMaxLocalRawBrightness(pos.above()) >= 9) {
			growCoconutTree(level, pos, random);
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
					growCoconutTree(sl, pos, sl.getRandom());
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
					growCoconutTree(sl, pos, sl.getRandom());
				}
			}
			return ItemInteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	*///?}

	private static void placeLeafIfAir(ServerLevel level, BlockPos pos, BlockState leaf) {
		if (level.getBlockState(pos).isAir()) {
			level.setBlock(pos, leaf, Block.UPDATE_ALL);
		}
	}

	public static void growCoconutTree(ServerLevel level, BlockPos basePos, RandomSource random) {
		int trunkH = 6 + random.nextInt(3); // 6-8 blocks tall woody coconut trunk
		Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
		Direction leanDir = dirs[random.nextInt(dirs.length)];
		int lean1 = 3;
		int lean2 = trunkH - 2;

		BlockState trunk = SpiceFeature.COCONUT_LOG.defaultBlockState();
		BlockState leaf1 = SpiceFeature.COCONUT_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1);
		BlockState leaf2 = SpiceFeature.COCONUT_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 2);

		BlockPos topTrunkPos = basePos;
		for (int y = 0; y < trunkH; y++) {
			BlockPos cur = basePos.above(y);
			if (y >= lean1) cur = cur.relative(leanDir);
			if (y >= lean2) cur = cur.relative(leanDir);
			if (y == 0 || level.getBlockState(cur).isAir() || level.getBlockState(cur).is(SpiceFeature.COCONUT_SAPLING)) {
				level.setBlock(cur, trunk, Block.UPDATE_ALL);
				topTrunkPos = cur;
			} else {
				break;
			}
		}

		// Multi-block arching palm canopy (central hub + 4 long cardinal fronds + 4 diagonal fronds)
		BlockPos crownCenter = topTrunkPos.above();
		placeLeafIfAir(level, crownCenter, leaf1);
		placeLeafIfAir(level, crownCenter.above(), leaf1);

		// 4 cardinal arching palm branches (rise at dist 1, extend at dist 2, droop at dist 3-4)
		for (Direction d : dirs) {
			placeLeafIfAir(level, crownCenter.relative(d, 1), leaf1);
			placeLeafIfAir(level, crownCenter.relative(d, 1).above(), leaf2);
			placeLeafIfAir(level, crownCenter.relative(d, 2), leaf2);
			placeLeafIfAir(level, crownCenter.relative(d, 3), leaf2);
			placeLeafIfAir(level, crownCenter.relative(d, 3).below(), leaf2);
			placeLeafIfAir(level, crownCenter.relative(d, 4).below(), leaf2);
		}

		// 4 diagonal arching palm branches
		int[][] diags = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
		for (int[] dg : diags) {
			int dx = dg[0], dz = dg[1];
			placeLeafIfAir(level, crownCenter.offset(dx, 0, dz), leaf1);
			placeLeafIfAir(level, crownCenter.offset(dx * 2, 0, dz * 2), leaf2);
			placeLeafIfAir(level, crownCenter.offset(dx * 2, -1, dz * 2), leaf2);
			placeLeafIfAir(level, crownCenter.offset(dx * 3, -1, dz * 3), leaf2);
		}

		// Hang 2-3 coconut clusters right under the crown around the top log
		int clusters = 2 + random.nextInt(2);
		int placed = 0;
		int startIdx = random.nextInt(4);
		for (int i = 0; i < 4 && placed < clusters; i++) {
			Direction d = dirs[(startIdx + i) % 4];
			BlockPos hangPos = topTrunkPos.relative(d);
			if (level.getBlockState(hangPos).isAir()) {
				level.setBlock(hangPos, SpiceFeature.COCONUT_FRUIT.defaultBlockState()
						.setValue(CoconutFruitBlock.AGE, random.nextInt(3))
						.setValue(CoconutFruitBlock.COUNT, 1 + random.nextInt(3))
						.setValue(CoconutFruitBlock.FACING, d), Block.UPDATE_ALL);
				placed++;
			}
		}
	}
}
