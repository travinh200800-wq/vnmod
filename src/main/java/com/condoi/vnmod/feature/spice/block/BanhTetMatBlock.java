package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.blockentity.BanhTetMatBlockEntity;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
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
 * Chiếu Gói Bánh Tét 3D (In-world Vietnamese Bánh Tét Wrapping Mat — zero crafting table!):
 * 1) Lá Chuối (banana_leaf) -> stage=LEAF
 * 2) Gạo Trắng (white_rice) -> stage=RICE
 * 3) Lá Dứa (pandan_leaf) hoặc Hũ Nước Cốt Dừa (coconut_milk) -> stage=PANDAN_RICE
 * 4) Đậu Xanh (mung_bean) -> stage=FILLING
 * 5) Thịt Nạc / Mỡ Heo / Quả Chuối -> gói xong ra Bánh Tét Sống (raw_banh_tet)!
 */
public class BanhTetMatBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<BanhTetMatBlock> CODEC = simpleCodec(BanhTetMatBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum MatStage implements StringRepresentable {
		EMPTY("empty"),
		LEAF("leaf"),
		RICE("rice"),
		PANDAN_RICE("pandan_rice"),
		FILLING("filling");

		private final String name;
		MatStage(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<MatStage> STAGE = EnumProperty.create("stage", MatStage.class);
	private static final VoxelShape SHAPE = Block.box(0.5, 0.0, 0.5, 15.5, 2.5, 15.5);

	public BanhTetMatBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(STAGE, MatStage.EMPTY));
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
		return new BanhTetMatBlockEntity(pos, state);
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return handleInteract(stack, state, level, pos, player, hand);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		InteractionResult res = handleInteract(stack, state, level, pos, player, hand);
		return res.consumesAction() ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		return handleInteract(ItemStack.EMPTY, state, level, pos, player, InteractionHand.MAIN_HAND);
	}

	private static InteractionResult handleInteract(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (!(level.getBlockEntity(pos) instanceof BanhTetMatBlockEntity be)) {
			return InteractionResult.PASS;
		}
		MatStage stage = state.getValue(STAGE);

		// Step 1: Lay Banana Leaf
		if (stage == MatStage.EMPTY && stack.is(SpiceFeature.BANANA_LEAF)) {
			if (!level.isClientSide() && be.advanceTo(MatStage.LEAF)) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.85f, 1.1f);
				sendMsg(player, "message.vnmod.banh_tet_mat_add_rice");
			}
			return InteractionResult.SUCCESS;
		}

		// Step 2: Spread White Rice
		if (stage == MatStage.LEAF && stack.is(SpiceFeature.GLUTINOUS_RICE)) {
			if (!level.isClientSide() && be.advanceTo(MatStage.RICE)) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.8f, 1.2f);
				sendMsg(player, "message.vnmod.banh_tet_mat_add_pandan");
			}
			return InteractionResult.SUCCESS;
		}

		// Step 3: Infuse with Pandan Leaf OR Coconut Milk Jar
		boolean isPandan = stack.is(SpiceFeature.PANDAN_LEAF);
		boolean isCocoMilk = stack.is(SpiceFeature.GLASS_JAR_ITEM)
				&& KitchenJarItem.getContents(stack) == JarContents.COCONUT_MILK
				&& KitchenJarItem.getUses(stack) > 0;
		if (stage == MatStage.RICE && (isPandan || isCocoMilk)) {
			if (!level.isClientSide() && be.advanceTo(MatStage.PANDAN_RICE)) {
				if (!ModRegistry.isCreative(player)) {
					if (isPandan) {
						stack.shrink(1);
					} else {
						KitchenJarItem.consumeUses(stack, player, hand, 1);
					}
				}
				level.playSound(null, pos, isPandan ? SoundEvents.GRASS_PLACE : SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendMsg(player, "message.vnmod.banh_tet_mat_add_bean");
			}
			return InteractionResult.SUCCESS;
		}

		// Step 4: Add Mung Bean filling
		if (stage == MatStage.PANDAN_RICE && stack.is(SpiceFeature.MUNG_BEAN)) {
			if (!level.isClientSide() && be.advanceTo(MatStage.FILLING)) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
				sendMsg(player, "message.vnmod.banh_tet_mat_add_core");
			}
			return InteractionResult.SUCCESS;
		}

		// Step 5: Add Pork Fat / Lean Pork / Banana -> roll & tie into Raw Bánh Tét!
		if (stage == MatStage.FILLING && (stack.is(SpiceFeature.PORK_FAT) || stack.is(SpiceFeature.LEAN_PORK) || stack.is(SpiceFeature.BANANA))) {
			if (!level.isClientSide() && be.advanceTo(MatStage.EMPTY)) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				ModRegistry.giveItem(player, new ItemStack(SpiceFeature.RAW_BANH_TET, 1));
				level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.9f, 1.2f);
				level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.25f);
				sendMsg(player, "message.vnmod.banh_tet_mat_done");
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide()) {
			String key = switch (stage) {
				case EMPTY -> "message.vnmod.banh_tet_mat_empty";
				case LEAF -> "message.vnmod.banh_tet_mat_add_rice";
				case RICE -> "message.vnmod.banh_tet_mat_add_pandan";
				case PANDAN_RICE -> "message.vnmod.banh_tet_mat_add_bean";
				case FILLING -> "message.vnmod.banh_tet_mat_add_core";
			};
			sendMsg(player, key);
		}
		return InteractionResult.SUCCESS;
	}

	private static void sendMsg(Player player, String key) {
		if (player instanceof ServerPlayer sp) {
			sp.sendSystemMessage(Component.translatable(key), true);
		}
	}
}
