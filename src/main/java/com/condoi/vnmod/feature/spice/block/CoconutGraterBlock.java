package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.CoconutGraterBlockEntity;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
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
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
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
 * Bàn Nạo Dừa 3D (Traditional Vietnamese Wooden Coconut Grater Stool):
 * - Right-click with Halved Coconut (3 clicks) to grate coconut flesh onto the catch tray -> yields Coconut Shell.
 * - Right-click to collect Grated Coconut (Cơm Dừa Nạo) from the tray.
 */
public class CoconutGraterBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<CoconutGraterBlock> CODEC = simpleCodec(CoconutGraterBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum GraterStage implements StringRepresentable {
		EMPTY("empty"),
		GRATING("grating"),
		READY("ready");

		private final String name;
		GraterStage(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<GraterStage> STAGE = EnumProperty.create("stage", GraterStage.class);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 1.0, 14.0, 9.5, 15.0);

	public CoconutGraterBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(STAGE, GraterStage.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, STAGE);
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
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CoconutGraterBlockEntity(pos, state);
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return handleInteract(stack, state, level, pos, player);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		InteractionResult res = handleInteract(stack, state, level, pos, player);
		return res.consumesAction() ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		return handleInteract(ItemStack.EMPTY, state, level, pos, player);
	}

	private static InteractionResult handleInteract(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
		if (!(level.getBlockEntity(pos) instanceof CoconutGraterBlockEntity be)) {
			return InteractionResult.PASS;
		}
		GraterStage stage = state.getValue(STAGE);

		// Collect ready grated coconut
		if (stage == GraterStage.READY) {
			if (!level.isClientSide()) {
				ItemStack out = be.takeGratedCoconut();
				if (!out.isEmpty()) {
					ModRegistry.giveItem(player, out);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8f, 1.15f);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// Grate halved coconut (3 clicks)
		if (stack.is(SpiceFeature.HALVED_COCONUT)) {
			if (!level.isClientSide()) {
				boolean finished = be.advanceGrate();
				level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.7f, 1.45f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.SNOWFLAKE,
							pos.getX() + 0.5, pos.getY() + 0.52, pos.getZ() + 0.5,
							6, 0.14, 0.06, 0.14, 0.015);
				}
				if (finished) {
					if (!ModRegistry.isCreative(player)) {
						stack.shrink(1);
					}
					ModRegistry.giveItem(player, new ItemStack(SpiceFeature.COCONUT_SHELL, 1));
					level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.55f, 1.25f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.coconut_grater_ready"), true);
					}
				} else if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.coconut_grater_progress",
							be.getProgress(), CoconutGraterBlockEntity.REQUIRED_STROKES), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide() && player instanceof ServerPlayer sp) {
			sp.sendSystemMessage(Component.translatable("message.vnmod.coconut_grater_hint"), true);
		}
		return InteractionResult.SUCCESS;
	}
}
