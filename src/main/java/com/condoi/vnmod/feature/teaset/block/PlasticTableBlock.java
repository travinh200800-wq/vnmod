package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.blockentity.PlateBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.PlasticTableBlockEntity;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * 2-block red plastic sidewalk table (Bàn Nhựa Đỏ 2 Block) with full per-half hitboxes and FACING rotation.
 * Each half holds either a full Tea Tray (with teapot + cups/glasses) or direct tabletop items
 * (Plate with seeds/glass, 20L Water Jug, Thermos, Bamboo Pipe, Tobacco Jar, Tea Box, Teapot, and drinks).
 */
public class PlasticTableBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<PlasticTableBlock> CODEC = simpleCodec(PlasticTableBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}
	public enum TablePart implements StringRepresentable {
		LEFT("left"),
		RIGHT("right");

		private final String name;

		TablePart(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<TablePart> PART = EnumProperty.create("part", TablePart.class);

	private static final Map<Direction, VoxelShape> SHAPE_LEFT = new EnumMap<>(Direction.class);
	private static final Map<Direction, VoxelShape> SHAPE_RIGHT = new EnumMap<>(Direction.class);

	static {
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			SHAPE_LEFT.put(dir, Shapes.or(
					rotateBox(1.0, 14.5, 0.0, 16.0, 16.0, 16.0, dir),
					rotateBox(1.7, 0.0, 0.0, 16.0, 14.5, 16.0, dir)
			));
			SHAPE_RIGHT.put(dir, Shapes.or(
					rotateBox(0.0, 14.5, 0.0, 15.0, 16.0, 16.0, dir),
					rotateBox(0.0, 0.0, 0.0, 14.3, 14.5, 16.0, dir)
			));
		}
	}

	private static final VoxelShape TRAY_ADDON = Block.box(0.5, 16.0, 0.5, 15.5, 17.2, 15.5);
	private static final VoxelShape TEAPOT_ADDON = Block.box(5.5, 16.0, 5.5, 10.5, 23.7, 10.5);
	private static final VoxelShape JUG_ADDON = Block.box(3.5, 16.0, 3.5, 12.5, 31.0, 12.5);

	public PlasticTableBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(PART, TablePart.LEFT));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PART);
	}

	public static Direction getRightDirection(Direction facing) {
		return facing.getClockWise();
	}

	public static BlockPos getOtherHalfPos(BlockPos pos, BlockState state) {
		Direction rightDir = getRightDirection(state.getValue(FACING));
		return state.getValue(PART) == TablePart.LEFT ? pos.relative(rightDir) : pos.relative(rightDir.getOpposite());
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction facing = context.getHorizontalDirection().getOpposite();
		BlockPos pos = context.getClickedPos();
		BlockPos rightPos = pos.relative(getRightDirection(facing));
		Level level = context.getLevel();
		if (!level.getWorldBorder().isWithinBounds(rightPos)
				|| !level.getBlockState(rightPos).canBeReplaced(context)) {
			return null;
		}
		return defaultBlockState().setValue(FACING, facing).setValue(PART, TablePart.LEFT);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide() && state.getValue(PART) == TablePart.LEFT) {
			BlockPos rightPos = pos.relative(getRightDirection(state.getValue(FACING)));
			if (level.getBlockState(rightPos).canBeReplaced()) {
				level.setBlock(rightPos, state.setValue(PART, TablePart.RIGHT), Block.UPDATE_ALL);
			}
		}
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		if (mirror == Mirror.NONE) {
			return state;
		}
		Direction mirroredFacing = mirror.mirror(state.getValue(FACING));
		TablePart flippedPart = state.getValue(PART) == TablePart.LEFT ? TablePart.RIGHT : TablePart.LEFT;
		return state.setValue(FACING, mirroredFacing).setValue(PART, flippedPart);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()) {
			BlockPos otherPos = getOtherHalfPos(pos, state);
			BlockState otherState = level.getBlockState(otherPos);
			if (otherState.is(this) && otherState.getValue(PART) != state.getValue(PART)) {
				if (state.getValue(PART) == TablePart.RIGHT && !ModRegistry.isCreative(player)) {
					Block.popResource(level, pos, new ItemStack(TeaSetFeature.PLASTIC_TABLE_RED));
				}
				level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PlasticTableBlockEntity tableBe) {
			tableBe.preRemoveSideEffects(pos, state);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PlasticTableBlockEntity(pos, state);
	}

	private static VoxelShape rotateBox(
			double x1,
			double y1,
			double z1,
			double x2,
			double y2,
			double z2,
			Direction facing
	) {
		return switch (facing) {
			case EAST -> Block.box(16.0 - z2, y1, x1, 16.0 - z1, y2, x2);
			case SOUTH -> Block.box(16.0 - x2, y1, 16.0 - z2, 16.0 - x1, y2, 16.0 - z1);
			case WEST -> Block.box(z1, y1, 16.0 - x2, z2, y2, 16.0 - x1);
			default -> Block.box(x1, y1, z1, x2, y2, z2);
		};
	}

	private static VoxelShape baseHalfShape(BlockState state) {
		Direction facing = state.getValue(FACING);
		boolean left = state.getValue(PART) == TablePart.LEFT;
		return (left ? SHAPE_LEFT : SHAPE_RIGHT).getOrDefault(facing, SHAPE_LEFT.get(Direction.NORTH));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		VoxelShape base = baseHalfShape(state);
		if (level.getBlockEntity(pos) instanceof PlasticTableBlockEntity table) {
			if (table.hasWaterJugProp()) {
				return Shapes.or(base, JUG_ADDON);
			}
			if (table.hasTray()) {
				return table.hasTeapot() ? Shapes.or(base, TRAY_ADDON, TEAPOT_ADDON) : Shapes.or(base, TRAY_ADDON);
			}
		}
		return base;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return baseHalfShape(state);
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
		return handleItemUse(stack, state, level, pos, player, hand, hitResult);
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
		return ModRegistry.toItemInteraction(handleItemUse(stack, state, level, pos, player, hand, hitResult));
	}
	*///?}

	private InteractionResult handleItemUse(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof PlasticTableBlockEntity table)) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			return tryTakeFromTable(level, pos, player, table);
		}

		boolean consume = !ModRegistry.isCreative(player);

		// 1. Place Tea Tray
		if (stack.is(TeaSetFeature.TEA_TRAY.asItem())) {
			if (!level.isClientSide() && table.tryPlaceTray(stack, consume)) {
				level.playSound(null, pos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		// 2. If table half holds a 20L Water Jug prop, allow filling held glass cups or refilling jug
		if (table.hasWaterJugProp()) {
			ItemStack jug = table.getPropStack();
			if (stack.is(TeaSetFeature.GLASS_CUP.asItem()) && GlassCupItem.getLiquid(stack) == GlassLiquid.NONE) {
				if (WaterJugItem.getWater(jug) <= 0) {
					if (!level.isClientSide()) {
						sendActionBar(player, Component.translatable("message.vnmod.water_jug.empty"));
					}
					return InteractionResult.CONSUME;
				}
				if (!level.isClientSide() && WaterJugItem.tryConsume(jug, 1)) {
					table.syncTableState();
					ItemStack filled = GlassCupItem.createStack(GlassCupItem.getIceUses(stack), GlassLiquid.WATER);
					if (consume) {
						if (stack.getCount() == 1) {
							player.setItemInHand(hand, filled);
						} else {
							stack.shrink(1);
							ModRegistry.giveItem(player, filled);
						}
					} else {
						ModRegistry.giveItem(player, filled);
					}
					level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.25f);
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.poured_glass",
							WaterJugItem.getWater(jug), WaterJugItem.MAX_WATER));
				}
				return InteractionResult.SUCCESS;
			}
			if (stack.is(Items.WATER_BUCKET) && WaterJugItem.getWater(jug) < WaterJugItem.MAX_WATER) {
				if (!level.isClientSide()) {
					WaterJugItem.setWater(jug, Math.min(WaterJugItem.MAX_WATER, WaterJugItem.getWater(jug) + 25));
					table.syncTableState();
					if (consume) {
						player.setItemInHand(hand, new ItemStack(Items.BUCKET));
					}
					level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.refilled",
							WaterJugItem.getWater(jug), WaterJugItem.MAX_WATER));
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 3. Mix ingredients into glass cups sitting on the tray, plate, or direct tabletop
		if (table.tryMixGlass(level, pos, player, hand, stack)) {
			return InteractionResult.SUCCESS;
		}

		// 4. Add sunflower seeds to a Plate sitting on the table
		if (stack.is(TeaSetFeature.SUNFLOWER_SEEDS) && table.hasPlateProp()) {
			if (!level.isClientSide()) {
				int added = table.tryAddPlateSeeds(stack, consume);
				if (added > 0) {
					level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.65f, 1.3f);
					sendActionBar(player, Component.translatable("message.vnmod.plate.added",
							table.getPlateSeedCount(), PlateBlockEntity.MAX_SEEDS));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.plate.full",
							table.getPlateSeedCount(), PlateBlockEntity.MAX_SEEDS));
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 5. Place Teapot (either onto Tray, or directly on the table when no prop yet)
		if (stack.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			if (!level.isClientSide() && table.tryPlaceTeapot(stack, consume)) {
				level.playSound(null, pos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		// 6. Place Teacup or Glass Cup
		if (stack.is(TeaSetFeature.TEACUP.asItem()) || stack.is(TeaSetFeature.GLASS_CUP.asItem())) {
			if (!level.isClientSide() && table.tryPlaceCup(stack, consume)) {
				level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.7f, 1.35f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		// 7. Place any decorative/utility prop (Plate, Water Jug 20L, Thermos, Tea Box, Tobacco Jar, Bamboo Pipe)
		if (PlasticTableBlockEntity.isPlaceableProp(stack)) {
			if (!level.isClientSide() && table.tryPlaceProp(stack, consume)) {
				level.playSound(null, pos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 0.75f, 1.1f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof PlasticTableBlockEntity table)) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			return tryTakeFromTable(level, pos, player, table);
		}

		if (!table.hasTray() && !table.hasProp() && table.getCupCount() <= 0) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			if (table.hasBrewedTea() && table.hasAnyEmptyCup() && table.tryPourCups()) {
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.25f);
				return InteractionResult.SUCCESS;
			}

			ItemStack filledCup = table.tryTakeFilledCup();
			if (!filledCup.isEmpty()) {
				ModRegistry.giveItem(player, filledCup);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.2f);
				return InteractionResult.SUCCESS;
			}

			ItemStack anyCup = table.tryTakeCup();
			if (!anyCup.isEmpty()) {
				ModRegistry.giveItem(player, anyCup);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.15f);
				return InteractionResult.SUCCESS;
			}

			if (table.hasPlateSeeds() && table.tryEatOnePlateSeed()) {
				player.getFoodData().eat(1, 0.2f);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.7f, 1.15f + level.getRandom().nextFloat() * 0.2f);
				sendActionBar(player, Component.translatable("message.vnmod.plate.snacked",
						table.getPlateSeedCount(), PlateBlockEntity.MAX_SEEDS));
				return InteractionResult.SUCCESS;
			}

			if (table.hasWaterJugProp()) {
				ItemStack jug = table.getPropStack();
				sendActionBar(player, Component.translatable("message.vnmod.water_jug.status",
						WaterJugItem.getWater(jug), WaterJugItem.MAX_WATER));
				return InteractionResult.SUCCESS;
			}
		}

		return InteractionResult.SUCCESS;
	}

	private static InteractionResult tryTakeFromTable(Level level, BlockPos pos, Player player, PlasticTableBlockEntity table) {
		if (!level.isClientSide()) {
			// Shift + Right-Click fast-grabs the teapot first so players can quickly refill or boil tea
			ItemStack taken = table.tryTakeTeapot();
			if (taken.isEmpty()) {
				taken = table.tryTakeCup();
			}
			if (taken.isEmpty()) {
				taken = table.tryTakeTray();
			}
			if (taken.isEmpty()) {
				taken = table.tryTakePlateExtraOrProp();
			}
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 1.1f);
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.SUCCESS;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
