package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.blockentity.CuttingBoardBlockEntity;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.item.BastingBrushItem;
import com.condoi.vnmod.feature.spice.item.KitchenKnifeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vietnamese kitchen Cutting Board (Thớt Gỗ, Thớt Gỗ Tròn & Thớt Nhựa):
 * Supports placing Scallions and chopping them with any Kitchen Knife into Chopped Scallions!
 */
public class CuttingBoardBlock extends Block implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

	private final double heightPx;
	private final VoxelShape shapeNS;
	private final VoxelShape shapeEW;

	public CuttingBoardBlock(Properties properties, double heightPx) {
		super(properties);
		this.heightPx = heightPx;
		this.shapeNS = Block.box(1.5, 0.0, 2.5, 14.5, heightPx, 13.5);
		this.shapeEW = Block.box(2.5, 0.0, 1.5, 13.5, heightPx, 14.5);
		registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	public double getHeightPx() {
		return heightPx;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CuttingBoardBlockEntity(pos, state);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
		Direction facing = state.getValue(FACING);
		return (facing == Direction.EAST || facing == Direction.WEST) ? shapeEW : shapeNS;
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
		return handleItemUse(stack, level, pos, player, hand);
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
		return ModRegistry.toItemInteraction(handleItemUse(stack, level, pos, player, hand));
	}
	*///?}

	private InteractionResult handleItemUse(ItemStack stack, Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (!(level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity be)) {
			return ModRegistry.tryWithEmptyHand();
		}

		// 1. Place choppable ingredient (Scallion) onto empty board
		if (be.isEmpty() && CuttingBoardBlockEntity.isPlaceable(stack)) {
			if (!level.isClientSide() && be.tryPlace(stack)) {
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Chop / butcher with any Kitchen Knife!
		if (be.canChop() && stack.getItem() instanceof KitchenKnifeItem) {
			if (!level.isClientSide()) {
				var extras = be.chop();
				for (ItemStack extra : extras) {
					ModRegistry.giveItem(player, extra);
				}
				ModRegistry.hurtAndBreak(stack, 1, player, hand);
				level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.85f, 1.35f);
				level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.45f, 1.3f);
				if (level instanceof ServerLevel serverLevel) {
					serverLevel.sendParticles(extras.isEmpty() ? ParticleTypes.COMPOSTER : ParticleTypes.CRIT,
							pos.getX() + 0.5, pos.getY() + (heightPx + 1.2) / 16.0, pos.getZ() + 0.5,
							6, 0.16, 0.05, 0.16, 0.02);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 3. Brush Scallion Oil onto Roasted Corn placed on the board!
		if (be.canBrushCorn() && stack.is(SpiceFeature.BASTING_BRUSH) && BastingBrushItem.isCoated(stack)) {
			if (!level.isClientSide() && be.tryBrushCorn()) {
				if (!ModRegistry.isCreative(player)) {
					BastingBrushItem.consumeUse(stack);
				}
				level.playSound(null, pos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.BLOCKS, 0.75f, 1.25f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER,
							pos.getX() + 0.5, pos.getY() + (heightPx + 1.4) / 16.0, pos.getZ() + 0.5,
							6, 0.14, 0.05, 0.14, 0.02);
				}
			}
			return InteractionResult.SUCCESS;
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity be) || be.isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			ItemStack taken = be.takeItem();
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.65f, 1.15f);
			}
		}
		return InteractionResult.SUCCESS;
	}

	//? if >=1.21.5 {
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity be && !be.isEmpty()) {
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, be.takeItem());
		}
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}
	//?} else {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity be && !be.isEmpty()) {
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, be.takeItem());
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
