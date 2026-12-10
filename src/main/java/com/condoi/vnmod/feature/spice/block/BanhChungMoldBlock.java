package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Khuôn Gỗ Gói Bánh Chưng 3D (Miền Bắc — gói trực tiếp không dùng bàn chế tạo):
 * 1) Lá Dong (dong_leaf) -> stage=LEAF
 * 2) Gạo Trắng (white_rice) -> stage=RICE
 * 3) Đậu Xanh (mung_bean) -> stage=BEAN
 * 4) Thịt Nạc / Mỡ Heo -> gói gập lá buộc lạt chữ thập ra Bánh Chưng Sống (raw_banh_chung)!
 */
public class BanhChungMoldBlock extends Block {

	public enum MoldStage implements StringRepresentable {
		EMPTY("empty"),
		LEAF("leaf"),
		RICE("rice"),
		BEAN("bean");

		private final String name;
		MoldStage(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<MoldStage> STAGE = EnumProperty.create("stage", MoldStage.class);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 4.5, 14.0);

	public BanhChungMoldBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(STAGE, MoldStage.EMPTY));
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
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	private static InteractionResult handleInteract(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
		MoldStage stage = state.getValue(STAGE);

		if (stage == MoldStage.EMPTY && stack.is(SpiceFeature.DONG_LEAF)) {
			if (!level.isClientSide()) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.setBlock(pos, state.setValue(STAGE, MoldStage.LEAF), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.8f, 1.0f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.banh_chung_mold_rice"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (stage == MoldStage.LEAF && stack.is(SpiceFeature.GLUTINOUS_RICE)) {
			if (!level.isClientSide()) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.setBlock(pos, state.setValue(STAGE, MoldStage.RICE), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.75f, 1.15f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.banh_chung_mold_bean"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (stage == MoldStage.RICE && stack.is(SpiceFeature.MUNG_BEAN)) {
			if (!level.isClientSide()) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.setBlock(pos, state.setValue(STAGE, MoldStage.BEAN), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.75f, 1.0f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.banh_chung_mold_meat"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (stage == MoldStage.BEAN && (stack.is(SpiceFeature.PORK_FAT) || stack.is(SpiceFeature.LEAN_PORK))) {
			if (!level.isClientSide()) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.setBlock(pos, state.setValue(STAGE, MoldStage.EMPTY), Block.UPDATE_ALL);
				ModRegistry.giveItem(player, new ItemStack(SpiceFeature.RAW_BANH_CHUNG));
				level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.9f, 1.1f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.banh_chung_mold_done"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (stack.isEmpty() && !level.isClientSide() && player instanceof ServerPlayer sp) {
			String hint = switch (stage) {
				case EMPTY -> "message.vnmod.banh_chung_mold_leaf";
				case LEAF -> "message.vnmod.banh_chung_mold_rice";
				case RICE -> "message.vnmod.banh_chung_mold_bean";
				case BEAN -> "message.vnmod.banh_chung_mold_meat";
			};
			sp.sendSystemMessage(Component.translatable(hint), true);
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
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
}
