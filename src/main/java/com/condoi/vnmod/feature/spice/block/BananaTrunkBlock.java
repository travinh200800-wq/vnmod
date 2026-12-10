package com.condoi.vnmod.feature.spice.block;
import net.minecraft.server.level.ServerPlayer;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Slender herbaceous Banana Pseudostem (Thân giả Cây Chuối):
 * - Non-full-cube 6x6 plant stalk (NOT a thick woody log!)
 * - Auto vanishes when broken unless mined with Silk Touch (Mềm Mại)
 * - When mature and rooted in valid soil, naturally sprouts baby Cây Chuối Con (mầm chuối)
 *   around its base on valid soils (just like real banana clumps!).
 */
public class BananaTrunkBlock extends RotatedPillarBlock {
	private static final VoxelShape SHAPE_Y = Block.box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);
	private static final VoxelShape SHAPE_X = Block.box(0.0, 5.0, 5.0, 16.0, 11.0, 11.0);
	private static final VoxelShape SHAPE_Z = Block.box(5.0, 5.0, 0.0, 11.0, 11.0, 16.0);

	public BananaTrunkBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		Direction.Axis axis = state.getValue(AXIS);
		if (axis == Direction.Axis.X) return SHAPE_X;
		if (axis == Direction.Axis.Z) return SHAPE_Z;
		return SHAPE_Y;
	}

	//? if >=26.3 {
	@Override
	public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
		//?} else {
	/*@Override
	public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
	*///?}
		if (!level.isClientSide() && !ModRegistry.isCreative(player) && BananaLeavesBlock.hasSilkTouch(level, tool)) {
			Block.popResource(level, pos, new ItemStack(SpiceFeature.BANANA_TRUNK_ITEM, 1));
		}
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return state.getValue(AXIS) == Direction.Axis.Y;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(14) != 0) {
			return;
		}
		if (!BananaSaplingBlock.isValidBananaSoil(level.getBlockState(pos.below()))) {
			return;
		}
		if (!level.getBlockState(pos.above()).is(SpiceFeature.BANANA_TRUNK)) {
			return;
		}
		boolean hasCrown = false;
		for (int dy = 2; dy <= 5; dy++) {
			BlockState up = level.getBlockState(pos.above(dy));
			if (up.is(SpiceFeature.BANANA_LEAVES)) {
				hasCrown = true;
				break;
			}
			if (!up.is(SpiceFeature.BANANA_TRUNK)) {
				break;
			}
		}
		if (!hasCrown) {
			return;
		}

		int nearbyShoots = 0;
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
					if (level.getBlockState(pos.offset(dx, dy, dz)).is(SpiceFeature.BANANA_SAPLING)) {
						nearbyShoots++;
						if (nearbyShoots >= 3) {
							return;
						}
					}
				}
			}
		}

		for (int tries = 0; tries < 6; tries++) {
			int dx = random.nextInt(5) - 2;
			int dz = random.nextInt(5) - 2;
			if (dx == 0 && dz == 0) continue;
			for (int dy = 1; dy >= -1; dy--) {
				BlockPos candidate = pos.offset(dx, dy, dz);
				if (level.getBlockState(candidate).isAir()
						&& BananaSaplingBlock.isValidBananaSoil(level.getBlockState(candidate.below()))) {
					level.setBlock(candidate, SpiceFeature.BANANA_SAPLING.defaultBlockState(), Block.UPDATE_ALL);
					return;
				}
			}
		}
	}
}
