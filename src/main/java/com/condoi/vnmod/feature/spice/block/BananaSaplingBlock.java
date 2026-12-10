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
 * Cây Chuối Con — grows into a mature Vietnamese Banana Plant:
 * - 2-3 block slender green pseudostem + 3D tropical crown + hanging Quầy Chuối.
 * - Upon maturing, sprouts 1-2 baby shoots (mầm chuối) around its base on valid soil.
 */
public class BananaSaplingBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(2.5, 0.0, 2.5, 13.5, 13.0, 13.5);

	public BananaSaplingBlock(Properties properties) {
		super(properties);
	}

	public static boolean isValidBananaSoil(BlockState below) {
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
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return isValidBananaSoil(level.getBlockState(pos.below()));
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(7) == 0 && level.getMaxLocalRawBrightness(pos.above()) >= 9) {
			growBananaTree(level, pos, random);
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
					growBananaTree(sl, pos, sl.getRandom());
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
					growBananaTree(sl, pos, sl.getRandom());
				}
			}
			return ItemInteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	*///?}

	public static void growBananaTree(ServerLevel level, BlockPos basePos, RandomSource random) {
		int trunkH = 2 + random.nextInt(2); // 2-3 blocks slender pseudostem + 3D crown
		BlockState trunk = SpiceFeature.BANANA_TRUNK.defaultBlockState();
		BlockState crown = SpiceFeature.BANANA_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1);

		for (int y = 0; y < trunkH; y++) {
			level.setBlock(basePos.above(y), trunk, Block.UPDATE_ALL);
		}

		BlockPos top = basePos.above(trunkH);
		if (level.getBlockState(top).isAir()) {
			level.setBlock(top, crown, Block.UPDATE_ALL);
		}

		Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
		Direction chosen = dirs[random.nextInt(dirs.length)];
		BlockPos hangPos = basePos.above(trunkH - 1).relative(chosen);
		if (level.getBlockState(hangPos).isAir() && level.getBlockState(hangPos.below()).isAir()) {
			level.setBlock(hangPos, SpiceFeature.BANANA_BUNCH.defaultBlockState()
					.setValue(BananaBunchBlock.AGE, 1)
					.setValue(BananaBunchBlock.FACING, chosen), Block.UPDATE_ALL);
		}

		// Sprout 1-2 baby banana shoots (mầm chuối) around the base on valid soil!
		int targetShoots = 1 + random.nextInt(2);
		int spawned = 0;
		for (int tries = 0; tries < 10 && spawned < targetShoots; tries++) {
			int dx = random.nextInt(5) - 2;
			int dz = random.nextInt(5) - 2;
			if (dx == 0 && dz == 0) continue;
			for (int dy = 1; dy >= -1; dy--) {
				BlockPos candidate = basePos.offset(dx, dy, dz);
				if (level.getBlockState(candidate).isAir()
						&& isValidBananaSoil(level.getBlockState(candidate.below()))) {
					level.setBlock(candidate, SpiceFeature.BANANA_SAPLING.defaultBlockState(), Block.UPDATE_ALL);
					spawned++;
					break;
				}
			}
		}
	}
}
