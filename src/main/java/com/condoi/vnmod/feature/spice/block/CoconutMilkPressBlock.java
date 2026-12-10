package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.blockentity.CoconutMilkPressBlockEntity;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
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
import net.minecraft.world.item.Items;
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
 * Thau Vắt Nước Cốt Dừa 3D (Traditional Coconut Milk Straining Basin & Cloth):
 * 1) Add Grated Coconut (Cơm Dừa Nạo) -> stage=FILLED
 * 2) Pour Water Bucket (or Water Bottle) -> stage=SOAKED
 * 3) Right-click 3 times with empty hand to squeeze cloth -> stage=SQUEEZED + yields Coconut Pulp (Bã Dừa)
 * 4) Scoop creamy Coconut Milk into an empty Glass Jar (Hũ Thủy Tinh -> Hũ Nước Cốt Dừa)!
 */
public class CoconutMilkPressBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<CoconutMilkPressBlock> CODEC = simpleCodec(CoconutMilkPressBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum MilkPressStage implements StringRepresentable {
		EMPTY("empty"),
		FILLED("filled"),
		SOAKED("soaked"),
		SQUEEZED("squeezed");

		private final String name;
		MilkPressStage(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<MilkPressStage> STAGE = EnumProperty.create("stage", MilkPressStage.class);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 9.0, 14.0);

	public CoconutMilkPressBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(STAGE, MilkPressStage.EMPTY));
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
		return new CoconutMilkPressBlockEntity(pos, state);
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
		if (!(level.getBlockEntity(pos) instanceof CoconutMilkPressBlockEntity be)) {
			return InteractionResult.PASS;
		}
		MilkPressStage stage = state.getValue(STAGE);

		// Step 1: Add grated coconut
		if (stage == MilkPressStage.EMPTY && stack.is(SpiceFeature.GRATED_COCONUT)) {
			if (!level.isClientSide() && be.tryAddGratedCoconut()) {
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.coconut_press_add_water"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// Step 2: Pour water (Water Bucket or Water Bottle)
		if (stage == MilkPressStage.FILLED && (stack.is(Items.WATER_BUCKET) || stack.is(Items.POTION))) {
			if (!level.isClientSide() && be.tryAddWater()) {
				if (!ModRegistry.isCreative(player)) {
					if (stack.is(Items.WATER_BUCKET)) {
						player.setItemInHand(hand, new ItemStack(Items.BUCKET));
					} else {
						stack.shrink(1);
						ModRegistry.giveItem(player, new ItemStack(Items.GLASS_BOTTLE));
					}
				}
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.85f, 1.1f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.coconut_press_squeeze"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// Step 3: Squeeze cloth 3 times with empty hand
		if (stage == MilkPressStage.SOAKED && stack.isEmpty()) {
			if (!level.isClientSide()) {
				boolean finished = be.advanceSqueeze();
				level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.65f, 1.35f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.FALLING_WATER,
							pos.getX() + 0.5, pos.getY() + 0.42, pos.getZ() + 0.5,
							6, 0.16, 0.06, 0.16, 0.01);
				}
				if (finished) {
					ModRegistry.giveItem(player, new ItemStack(SpiceFeature.COCONUT_PULP, 1));
					level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.25f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.coconut_press_ready"), true);
					}
				} else if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.coconut_press_progress",
							be.getSqueezeCount(), CoconutMilkPressBlockEntity.REQUIRED_SQUEEZES), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// Step 4: Scoop coconut milk into empty Glass Jar
		if (stage == MilkPressStage.SQUEEZED && stack.is(SpiceFeature.GLASS_JAR_ITEM)
				&& KitchenJarItem.getContents(stack) == JarContents.EMPTY) {
			if (!level.isClientSide() && be.tryScoopCoconutMilk()) {
				ItemStack filledJar = KitchenJarItem.createCoconutMilkJar(KitchenJarItem.COCONUT_MILK_MAX_USES);
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
				}
				ModRegistry.giveItem(player, filledJar);
				level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.9f, 1.05f);
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide() && player instanceof ServerPlayer sp) {
			String key = switch (stage) {
				case EMPTY -> "message.vnmod.coconut_press_empty";
				case FILLED -> "message.vnmod.coconut_press_add_water";
				case SOAKED -> "message.vnmod.coconut_press_squeeze";
				case SQUEEZED -> "message.vnmod.coconut_press_ready";
			};
			sp.sendSystemMessage(Component.translatable(key), true);
		}
		return InteractionResult.SUCCESS;
	}
}
