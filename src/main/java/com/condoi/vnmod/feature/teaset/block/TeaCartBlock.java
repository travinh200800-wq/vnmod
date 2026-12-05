package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock;
import com.condoi.vnmod.feature.spice.block.FryingPanBlock;
import com.condoi.vnmod.feature.spice.block.CookingPotBlock.PotStage;
import com.condoi.vnmod.feature.spice.blockentity.FirewoodPileBlockEntity;
import com.condoi.vnmod.feature.spice.item.BastingBrushItem;
import com.condoi.vnmod.feature.spice.item.KitchenKnifeItem;
import com.condoi.vnmod.feature.teaset.TeaEffects;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.blockentity.TeaBoxBlockEntity;
import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.TeacupItem;
import com.condoi.vnmod.feature.teaset.item.ThermosFlaskItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * 2-block Vietnamese sidewalk iced-tea cart (Xe Đẩy Trà Đá Vỉa Hè 2 Block) supporting full visual &
 * interactive states: facing direction, left/right halves, lit/unlit charcoal stove, attached teapot
 * (none/empty/filled), tin tea box, under-shelf tray, and up to 4 showcase cups.
 */
public class TeaCartBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<TeaCartBlock> CODEC = simpleCodec(TeaCartBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}
	public enum CartPart implements StringRepresentable {
		LEFT("left"),
		RIGHT("right");

		private final String name;

		CartPart(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public enum TeapotState implements StringRepresentable {
		NONE("none"),
		EMPTY("empty"),
		FILLED("filled");

		private final String name;

		TeapotState(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<CartPart> PART = EnumProperty.create("part", CartPart.class);
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final EnumProperty<TeapotState> TEAPOT = EnumProperty.create("teapot", TeapotState.class);
	public static final BooleanProperty HAS_TEA_BOX = BooleanProperty.create("has_tea_box");
	public static final BooleanProperty HAS_TRAY = BooleanProperty.create("has_tray");

	private static final Map<Direction, VoxelShape> LEFT_OUTLINE_SHAPES = new EnumMap<>(Direction.class);
	private static final Map<Direction, VoxelShape> RIGHT_OUTLINE_SHAPES = new EnumMap<>(Direction.class);
	private static final Map<Direction, VoxelShape> LEFT_COLLISION_SHAPES = new EnumMap<>(Direction.class);
	private static final Map<Direction, VoxelShape> RIGHT_COLLISION_SHAPES = new EnumMap<>(Direction.class);

	static {
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			VoxelShape leftCounter = rotateBox(0.5, 0.0, 1.0, 16.0, 15.0, 15.0, dir);
			VoxelShape leftCabinetOutline = rotateBox(12.1, 15.0, 1.5, 16.0, 26.5, 8.5, dir);
			VoxelShape leftCabinetCollision = rotateBox(12.1, 15.0, 1.5, 16.0, 24.0, 8.5, dir);
			VoxelShape stove = rotateBox(2.5, 15.0, 4.7, 8.2, 19.4, 11.3, dir);
			LEFT_OUTLINE_SHAPES.put(dir, Shapes.or(leftCounter, leftCabinetOutline, stove));
			LEFT_COLLISION_SHAPES.put(dir, Shapes.or(leftCounter, leftCabinetCollision, stove));

			VoxelShape rightCounter = rotateBox(0.0, 0.0, 1.0, 15.4, 15.0, 15.0, dir);
			VoxelShape rightCabinetOutline = rotateBox(0.0, 15.0, 1.5, 10.9, 26.5, 8.5, dir);
			VoxelShape rightCabinetCollision = rotateBox(0.0, 15.0, 1.5, 10.9, 24.0, 8.5, dir);
			RIGHT_OUTLINE_SHAPES.put(dir, Shapes.or(rightCounter, rightCabinetOutline));
			RIGHT_COLLISION_SHAPES.put(dir, Shapes.or(rightCounter, rightCabinetCollision));
		}
	}

	public TeaCartBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(PART, CartPart.LEFT)
				.setValue(LIT, false)
				.setValue(TEAPOT, TeapotState.NONE)
				.setValue(HAS_TEA_BOX, false)
				.setValue(HAS_TRAY, false));
	}

	public static Direction getRightDirection(Direction facing) {
		return facing.getClockWise();
	}

	public static BlockPos getOtherHalfPos(BlockPos pos, BlockState state) {
		Direction rightDir = getRightDirection(state.getValue(FACING));
		return state.getValue(PART) == CartPart.LEFT ? pos.relative(rightDir) : pos.relative(rightDir.getOpposite());
	}

	public static BlockPos getMainPos(BlockPos pos, BlockState state) {
		return state.getValue(PART) == CartPart.RIGHT ? getOtherHalfPos(pos, state) : pos;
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
		return defaultBlockState().setValue(FACING, facing).setValue(PART, CartPart.LEFT);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide()) {
			if (placer instanceof Player && level.getBlockEntity(pos) instanceof TeaCartBlockEntity cart) {
				cart.markPlayerOwned();
			}
			if (state.getValue(PART) == CartPart.LEFT) {
				BlockPos rightPos = pos.relative(getRightDirection(state.getValue(FACING)));
				if (level.getBlockState(rightPos).canBeReplaced()) {
					level.setBlock(rightPos, state.setValue(PART, CartPart.RIGHT), Block.UPDATE_ALL);
				}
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
		CartPart flippedPart = state.getValue(PART) == CartPart.LEFT ? CartPart.RIGHT : CartPart.LEFT;
		return state.setValue(FACING, mirroredFacing).setValue(PART, flippedPart);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()) {
			BlockPos otherPos = getOtherHalfPos(pos, state);
			BlockState otherState = level.getBlockState(otherPos);
			if (otherState.is(this) && otherState.getValue(PART) != state.getValue(PART)) {
				if (state.getValue(PART) == CartPart.RIGHT) {
					if (!ModRegistry.isCreative(player) && level.getBlockEntity(otherPos) instanceof TeaCartBlockEntity cart) {
						Block.popResource(level, pos, cart.toDropStack());
					}
					level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
				} else {
					level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
				}
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TeaCartBlockEntity cartBe) {
			cartBe.preRemoveSideEffects(pos, state);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PART, LIT, TEAPOT, HAS_TEA_BOX, HAS_TRAY);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.getValue(PART) == CartPart.LEFT ? new TeaCartBlockEntity(pos, state) : null;
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
			Level level,
			BlockState state,
			BlockEntityType<T> blockEntityType
	) {
		return !level.isClientSide() && state.getValue(PART) == CartPart.LEFT
				? createTickerHelper(blockEntityType, TeaSetFeature.TEA_CART_BE, TeaCartBlockEntity::serverTick)
				: null;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		Direction facing = state.getValue(FACING);
		return state.getValue(PART) == CartPart.RIGHT
				? RIGHT_OUTLINE_SHAPES.getOrDefault(facing, RIGHT_OUTLINE_SHAPES.get(Direction.NORTH))
				: LEFT_OUTLINE_SHAPES.getOrDefault(facing, LEFT_OUTLINE_SHAPES.get(Direction.NORTH));
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		Direction facing = state.getValue(FACING);
		return state.getValue(PART) == CartPart.RIGHT
				? RIGHT_COLLISION_SHAPES.getOrDefault(facing, RIGHT_COLLISION_SHAPES.get(Direction.NORTH))
				: LEFT_COLLISION_SHAPES.getOrDefault(facing, LEFT_COLLISION_SHAPES.get(Direction.NORTH));
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(PART) != CartPart.LEFT || !state.getValue(LIT)) {
			return;
		}
		Direction facing = state.getValue(FACING);
		Vec3 stovePos = getStoveParticlePos(pos, facing);

		if (random.nextInt(2) == 0) {
			level.addParticle(
					ParticleTypes.SMOKE,
					stovePos.x + (random.nextDouble() - 0.5) * 0.14,
					stovePos.y + 0.04,
					stovePos.z + (random.nextDouble() - 0.5) * 0.14,
					0.0, 0.025, 0.0
			);
		}
		if (random.nextInt(4) == 0) {
			level.addParticle(
					ParticleTypes.FLAME,
					stovePos.x + (random.nextDouble() - 0.5) * 0.12,
					stovePos.y,
					stovePos.z + (random.nextDouble() - 0.5) * 0.12,
					0.0, 0.01, 0.0
			);
		}
		if (state.getValue(TEAPOT) == TeapotState.FILLED && random.nextInt(3) == 0) {
			level.addParticle(
					ParticleTypes.CAMPFIRE_COSY_SMOKE,
					stovePos.x,
					stovePos.y + 0.35,
					stovePos.z,
					0.0, 0.025, 0.0
			);
		}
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
		BlockPos mainPos = getMainPos(pos, state);
		BlockState mainState = mainPos.equals(pos) ? state : level.getBlockState(mainPos);
		if (!(level.getBlockEntity(mainPos) instanceof TeaCartBlockEntity cart)) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			cart.markPlayerOwned();
		}

		if (player.isShiftKeyDown()) {
			return tryTakeAttachment(level, mainPos, player, cart);
		}

		boolean consume = !ModRegistry.isCreative(player);

		// 1. Light or extinguish charcoal stove
		if (!mainState.getValue(LIT)) {
			boolean isIgniter = stack.is(Items.FLINT_AND_STEEL)
					|| stack.is(TeaSetFeature.MATCHBOX)
					|| stack.is(TeaSetFeature.GAS_LIGHTER);
			boolean isFuelIgniter = stack.is(Items.FIRE_CHARGE) || stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
			if (isIgniter || isFuelIgniter) {
				if (!level.isClientSide()) {
					setLitState(level, mainPos, mainState, true);
					if (isIgniter) {
						ModRegistry.hurtAndBreak(stack, 1, player, hand);
						level.playSound(null, mainPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.9f, 1.0f);
					} else {
						if (consume) {
							stack.shrink(1);
						}
						level.playSound(null, mainPos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.7f, 1.15f);
					}
					sendActionBar(player, Component.translatable("message.vnmod.tea_cart.stove_lit"));
				}
				return InteractionResult.SUCCESS;
			}
		} else if (stack.is(ItemTags.SHOVELS)
				|| (stack.is(Items.WATER_BUCKET)
						&& !(cart.hasCookingPot() && cart.getPotState().getStage() == PotStage.EMPTY))) {
			if (!level.isClientSide()) {
				setLitState(level, mainPos, mainState, false);
				level.playSound(null, mainPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 1.0f);
				sendActionBar(player, Component.translatable("message.vnmod.tea_cart.stove_extinguished"));
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Cooking Pot or direct 2-slot sweet potato roasting on the cart stove
		if (stack.is(SpiceFeature.FRYING_PAN_ITEM)) {
			if (!level.isClientSide()) {
				if (cart.tryPlaceFryingPan(stack, consume)) {
					level.playSound(null, mainPos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.tea_cart.pan_placed"));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.tea_cart.stove_busy"));
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (cart.hasFryingPan()) {
			InteractionResult panResult = FryingPanBlock.handlePanItemUse(
					cart.getPanState(), level, mainPos, stack, player, hand, cart::syncCartState);
			if (panResult != InteractionResult.PASS) {
				return panResult;
			}
		}

		if (stack.is(SpiceFeature.COOKING_POT.asItem())) {
			if (!level.isClientSide()) {
				if (cart.tryPlaceCookingPot(stack, consume)) {
					level.playSound(null, mainPos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.tea_cart.pot_placed"));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.tea_cart.stove_busy"));
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (cart.hasCookingPot()) {
			InteractionResult potResult = CookingPotBlock.handlePotItemUse(
					cart.getPotState(),
					level,
					mainPos,
					mainState.getValue(LIT),
					stack,
					player,
					hand,
					ignoredStage -> cart.syncCartState(),
					cart::syncCartState
			);
			if (potResult != InteractionResult.PASS) {
				return potResult;
			}
		}

		// 2b. Cutting Board on the Push Cart front prep counter!
		if (TeaCartBlockEntity.getCuttingBoardCode(stack) > 0) {
			if (!level.isClientSide() && cart.tryPlaceCuttingBoard(stack, consume)) {
				level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
				sendActionBar(player, Component.translatable("message.vnmod.tea_cart.board_placed"));
			}
			return InteractionResult.SUCCESS;
		}

		if (cart.canChopOnBoard() && stack.getItem() instanceof KitchenKnifeItem) {
			if (!level.isClientSide()) {
				var extras = cart.chopOnBoard();
				for (ItemStack extra : extras) {
					ModRegistry.giveItem(player, extra);
				}
				ModRegistry.hurtAndBreak(stack, 1, player, hand);
				level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.85f, 1.35f);
				level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.45f, 1.3f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(extras.isEmpty() ? ParticleTypes.COMPOSTER : ParticleTypes.CRIT,
							pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 6, 0.14, 0.05, 0.14, 0.02);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (cart.canBrushBoardCorn() && stack.is(SpiceFeature.BASTING_BRUSH) && BastingBrushItem.isCoated(stack)
				&& (state.getValue(PART) == CartPart.RIGHT || !cart.hasBrushableRoastCorn())) {
			if (!level.isClientSide() && cart.tryBrushBoardCorn()) {
				if (consume) {
					BastingBrushItem.consumeUse(stack);
				}
				level.playSound(null, pos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.BLOCKS, 0.75f, 1.25f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 6, 0.14, 0.05, 0.14, 0.02);
				}
				sendActionBar(player, Component.translatable("message.vnmod.brush.applied_corn"));
			}
			return InteractionResult.SUCCESS;
		}

		if (cart.hasCuttingBoard() && cart.getBoardItemCode() == 0
				&& (stack.is(SpiceFeature.SCALLION) || stack.is(Items.PORKCHOP)
				|| (stack.is(SpiceFeature.ROASTED_CORN) && state.getValue(PART) == CartPart.RIGHT))) {
			if (!level.isClientSide() && cart.tryPlaceOnBoard(stack, consume)) {
				level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);
			}
			return InteractionResult.SUCCESS;
		}

		if (stack.is(SpiceFeature.BASTING_BRUSH) && BastingBrushItem.isCoated(stack) && cart.hasBrushableRoastCorn()) {
			if (!level.isClientSide() && cart.tryBrushRoastCorn()) {
				if (consume) {
					BastingBrushItem.consumeUse(stack);
				}
				level.playSound(null, mainPos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.BLOCKS, 0.75f, 1.25f);
				level.playSound(null, mainPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25f, 1.55f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER, mainPos.getX() + 0.5, mainPos.getY() + 1.05, mainPos.getZ() + 0.5, 6, 0.16, 0.06, 0.16, 0.02);
					sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mainPos.getX() + 0.5, mainPos.getY() + 1.1, mainPos.getZ() + 0.5, 4, 0.14, 0.08, 0.14, 0.02);
				}
				sendActionBar(player, Component.translatable("message.vnmod.brush.applied_firewood"));
			}
			return InteractionResult.SUCCESS;
		}

		if (FirewoodPileBlockEntity.getTypeCode(stack) > 0) {
			if (cart.hasTeapot()) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.tea_cart.stove_busy"));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide()) {
				if (cart.tryPlaceRoastPotato(stack, consume)) {
					level.playSound(null, mainPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.65f, 1.2f);
					String key = mainState.getValue(LIT)
							? "message.vnmod.tea_cart.roast_added"
							: "message.vnmod.tea_cart.roast_need_heat";
					sendActionBar(player, Component.translatable(key,
							cart.getRoastCount(), TeaCartBlockEntity.MAX_ROAST_SLOTS));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.tea_cart.roast_full",
							TeaCartBlockEntity.MAX_ROAST_SLOTS));
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 3. Attach teapot / fill water (Jug, Bottle) / transfer thermos boiling water
		if (stack.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			if (!level.isClientSide()) {
				if (cart.tryPlaceTeapot(stack, consume)) {
					level.playSound(null, mainPos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
					return InteractionResult.SUCCESS;
				}
				if (cart.isStoveOccupied()) {
					sendActionBar(player, Component.translatable("message.vnmod.tea_cart.stove_busy"));
				}
			}
			return InteractionResult.CONSUME;
		}

		if (stack.is(TeaSetFeature.WATER_JUG_20L.asItem()) && cart.hasTeapot()
				&& !cart.hasWaterInTeapot() && !cart.hasBoilingWaterInTeapot() && !cart.hasBrewedTea()) {
			if (WaterJugItem.getWater(stack) < WaterJugItem.TEAPOT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							WaterJugItem.TEAPOT_COST, WaterJugItem.getWater(stack)));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide() && (!consume || WaterJugItem.tryConsume(stack, WaterJugItem.TEAPOT_COST))
					&& cart.tryFillTeapotWater()) {
				level.playSound(null, mainPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		if (stack.is(Items.POTION) && cart.hasTeapot() && !cart.hasWaterInTeapot() && !cart.hasBoilingWaterInTeapot() && !cart.hasBrewedTea()) {
			if (!level.isClientSide() && cart.tryFillTeapotWater()) {
				if (consume) {
					stack.shrink(1);
					ModRegistry.giveItem(player, new ItemStack(Items.GLASS_BOTTLE));
				}
				level.playSound(null, mainPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		if (stack.is(TeaSetFeature.THERMOS_FLASK.asItem()) && cart.hasTeapot()) {
			if (cart.hasBoilingWaterInTeapot() && ThermosFlaskItem.getCharges(stack) < ThermosFlaskItem.MAX_CHARGES) {
				if (!level.isClientSide() && cart.tryDrainBoilingWaterToThermos()) {
					ThermosFlaskItem.setCharges(stack, ThermosFlaskItem.MAX_CHARGES);
					level.playSound(null, mainPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.filled",
							ThermosFlaskItem.MAX_CHARGES, ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
			if (!cart.hasWaterInTeapot() && !cart.hasBoilingWaterInTeapot() && !cart.hasBrewedTea()) {
				if (ThermosFlaskItem.getCharges(stack) > 0) {
					if (!level.isClientSide() && cart.tryFillTeapotBoilingWater() && ThermosFlaskItem.tryConsumeOne(stack)) {
						level.playSound(null, mainPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.2f);
						sendActionBar(player, Component.translatable("message.vnmod.thermos.poured_to_pot",
								ThermosFlaskItem.getCharges(stack), ThermosFlaskItem.MAX_CHARGES));
					}
					return InteractionResult.SUCCESS;
				}
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.thermos.empty"));
				}
				return InteractionResult.CONSUME;
			}
		}

		// 3. Dried tea leaves: instant brew if boiling water ready, 5s brew if cold water + lit, otherwise store in tea box
		if (stack.is(TeaSetFeature.DRIED_TEA_LEAVES)) {
			if (cart.hasBoilingWaterInTeapot()) {
				if (!level.isClientSide() && cart.tryBrewTeapot()) {
					if (consume) {
						stack.shrink(1);
					}
					level.playSound(null, mainPos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.85f, 1.15f);
					if (level instanceof ServerLevel serverLevel) {
						TeaEffects.emitBrewSteam(serverLevel, getStoveParticlePos(mainPos, mainState.getValue(FACING)).add(0, 0.3, 0));
					}
					sendActionBar(player, Component.translatable("message.vnmod.teapot.instant_brewed",
							AluminumTeapotItem.MAX_SERVINGS, AluminumTeapotItem.MAX_SERVINGS));
				}
				return InteractionResult.SUCCESS;
			}

			if (cart.hasTeapot() && cart.hasWaterInTeapot() && !cart.hasBrewedTea() && !cart.isBrewingTea()) {
				if (!mainState.getValue(LIT)) {
					if (!level.isClientSide()) {
						sendActionBar(player, Component.translatable("message.vnmod.tea_cart.need_lit"));
					}
					return InteractionResult.CONSUME;
				}
				if (!level.isClientSide() && cart.startBrewingTeapot()) {
					if (consume) {
						stack.shrink(1);
					}
					level.playSound(null, mainPos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.teapot.brewing_started"));
				}
				return InteractionResult.SUCCESS;
			}

			if (cart.hasTeaBox()) {
				if (!level.isClientSide()) {
					int inserted = cart.tryInsertTeaLeavesIntoBox(stack, consume);
					if (inserted > 0) {
						level.playSound(null, mainPos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.75f, 1.15f);
						sendActionBar(player, Component.translatable("message.vnmod.tea_box.inserted",
								inserted, cart.getTeaBoxTotalCount(), TeaBoxBlockEntity.MAX_CAPACITY));
					} else {
						sendActionBar(player, Component.translatable("message.vnmod.tea_box.full",
								cart.getTeaBoxTotalCount(), TeaBoxBlockEntity.MAX_CAPACITY));
					}
				}
				return InteractionResult.SUCCESS;
			}

			if (cart.isBrewingTea()) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.teapot.brewing_progress",
							cart.getBrewPercent()));
				}
				return InteractionResult.CONSUME;
			}

			if (cart.hasTeapot() && !cart.hasBrewedTea() && !cart.hasWaterInTeapot()) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.teapot.need_water"));
				}
				return InteractionResult.CONSUME;
			}
		}

		// 4. Attach tin tea box
		if (stack.is(TeaSetFeature.TEA_BOX.asItem())) {
			if (!level.isClientSide() && cart.tryPlaceTeaBox(stack, consume)) {
				level.playSound(null, mainPos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		// 5. Attach under-shelf tea tray (tray only, no free cups)
		if (stack.is(TeaSetFeature.TEA_TRAY.asItem())) {
			if (!level.isClientSide() && cart.tryPlaceTray(stack, consume)) {
				level.playSound(null, mainPos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		// 6. Mix ingredients into showcase glass cups, or place up to 4 real teacups / glass cups
		if (cart.tryMixGlass(level, mainPos, player, hand, stack)) {
			return InteractionResult.SUCCESS;
		}

		if (stack.is(TeaSetFeature.TEACUP.asItem()) || stack.is(TeaSetFeature.GLASS_CUP.asItem())) {
			if (!level.isClientSide()) {
				if (cart.tryPlaceCup(stack, consume)) {
					level.playSound(null, mainPos, SoundEvents.DECORATED_POT_STEP, SoundSource.BLOCKS, 0.8f, 1.35f);
					return InteractionResult.SUCCESS;
				}
				if (stack.is(TeaSetFeature.TEACUP.asItem()) && !TeacupItem.isFilled(stack)
						&& cart.hasBrewedTea() && cart.consumeTeapotServing()) {
					if (consume) {
						stack.shrink(1);
					}
					ModRegistry.giveItem(player, TeacupItem.createFilledCup());
					level.playSound(null, mainPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.25f);
					return InteractionResult.SUCCESS;
				}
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
		BlockPos mainPos = getMainPos(pos, state);
		if (!(level.getBlockEntity(mainPos) instanceof TeaCartBlockEntity cart)) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			cart.markPlayerOwned();
		}

		if (player.isShiftKeyDown()) {
			return tryTakeAttachment(level, mainPos, player, cart);
		}

		if (!level.isClientSide()) {
			// 1. Pour brewed tea into empty showcase cups (1 serving per cup)
			if (cart.hasBrewedTea() && cart.hasAnyEmptyCup() && cart.tryPourCups()) {
				level.playSound(null, mainPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.25f);
				return InteractionResult.SUCCESS;
			}

			// 2. Take 1 filled cup from the showcase
			ItemStack filledCup = cart.tryTakeFilledCup();
			if (!filledCup.isEmpty()) {
				ModRegistry.giveItem(player, filledCup);
				level.playSound(null, mainPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.2f);
				return InteractionResult.SUCCESS;
			}

			// 3. If brewed tea is ready and there are no cups in showcase, drink 1 sip directly
			if (cart.hasBrewedTea() && !cart.hasAnyCup() && cart.consumeTeapotServing()) {
				TeaEffects.drinkCup(level, player);
				return InteractionResult.SUCCESS;
			}

			// 4. Interact with Cooking Pot or roasting potatoes on the cart charcoal stove
			boolean lit = state.getValue(LIT);
			if (cart.hasFryingPan()) {
				InteractionResult panRes = FryingPanBlock.handlePanEmptyHandUse(
						cart.getPanState(), level, mainPos, player, cart::syncCartState);
				if (panRes != InteractionResult.PASS) {
					return panRes;
				}
			}

			if (cart.hasCookingPot()) {
				InteractionResult potRes = CookingPotBlock.handlePotEmptyHandUse(
						cart.getPotState(),
						level,
						mainPos,
						lit,
						player,
						true,
						ignoredStage -> cart.syncCartState(),
						cart::syncCartState
				);
				if (potRes != InteractionResult.PASS) {
					return potRes;
				}
			}

			if (cart.getRoastCount() > 0) {
				ItemStack roasted = cart.tryTakeRoastPotato(lit);
				if (!roasted.isEmpty()) {
					ModRegistry.giveItem(player, roasted);
					level.playSound(null, mainPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.65f, 1.15f);
					return InteractionResult.SUCCESS;
				}
				sendActionBar(player, Component.translatable("message.vnmod.tea_cart.roast_progress",
						cart.getMaxRoastPercent()));
				return InteractionResult.SUCCESS;
			}

			// 4b. Take item off the Cutting Board on the cart counter
			if (cart.hasCuttingBoard() && cart.getBoardItemCode() > 0) {
				ItemStack boardItem = cart.tryTakeBoardItem();
				if (!boardItem.isEmpty()) {
					ModRegistry.giveItem(player, boardItem);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.65f, 1.15f);
					return InteractionResult.SUCCESS;
				}
			}

			// 5. Take an empty cup out of the showcase
			ItemStack emptyCup = cart.tryTakeCup();
			if (!emptyCup.isEmpty()) {
				ModRegistry.giveItem(player, emptyCup);
				level.playSound(null, mainPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.15f);
				return InteractionResult.SUCCESS;
			}

			// 5. Take 1 stack of dried tea leaves from the attached tea box
			if (cart.hasTeaBox()) {
				ItemStack taken = cart.tryTakeTeaLeafStackFromBox();
				if (!taken.isEmpty()) {
					ModRegistry.giveItem(player, taken);
					level.playSound(null, mainPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.tea_box.taken",
							taken.getCount(), cart.getTeaBoxTotalCount(), TeaBoxBlockEntity.MAX_CAPACITY));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.tea_box.empty"));
				}
				return InteractionResult.SUCCESS;
			}

			if (cart.isBrewingTea()) {
				sendActionBar(player, Component.translatable("message.vnmod.teapot.brewing_progress",
						cart.getBrewPercent()));
				return InteractionResult.SUCCESS;
			}

			if (cart.hasBoilingWaterInTeapot()) {
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_boiled"));
				return InteractionResult.SUCCESS;
			}

			if (cart.isHeatingWater()) {
				sendActionBar(player, Component.translatable("message.vnmod.teapot.boiling_progress",
						cart.getBrewPercent()));
				return InteractionResult.SUCCESS;
			}

			if (cart.hasTeapot() && !cart.hasWaterInTeapot()) {
				sendActionBar(player, Component.translatable("message.vnmod.teapot.need_water"));
				return InteractionResult.SUCCESS;
			}

			if (cart.getTotalCupsSold() > 0 || cart.isPlayerOwned()) {
				sendActionBar(player, Component.translatable("message.vnmod.tea_cart.business_stats",
						cart.getTeapotServings(), cart.getTotalCupsSold(), cart.getTotalEmeraldsEarned()));
				return InteractionResult.SUCCESS;
			}
		}

		return InteractionResult.SUCCESS;
	}

	private static void setLitState(Level level, BlockPos mainPos, BlockState mainState, boolean lit) {
		level.setBlock(mainPos, mainState.setValue(LIT, lit), Block.UPDATE_ALL);
		BlockPos rightPos = getOtherHalfPos(mainPos, mainState);
		BlockState rightState = level.getBlockState(rightPos);
		if (rightState.is(TeaSetFeature.TEA_CART) && rightState.getValue(PART) == CartPart.RIGHT) {
			level.setBlock(rightPos, rightState.setValue(LIT, lit), Block.UPDATE_ALL);
		}
	}

	private static InteractionResult tryTakeAttachment(Level level, BlockPos pos, Player player, TeaCartBlockEntity cart) {
		if (!level.isClientSide()) {
			ItemStack taken = cart.tryTakeTeapot();
			if (taken.isEmpty()) {
				taken = cart.tryTakeCookingPotOrPotato();
			}
			if (taken.isEmpty()) {
				taken = cart.tryTakeFryingPanOrFood();
			}
			if (taken.isEmpty()) {
				taken = cart.tryTakeRoastPotato(false);
			}
			if (taken.isEmpty()) {
				taken = cart.tryTakeCup();
			}
			if (taken.isEmpty()) {
				taken = cart.tryTakeTeaBox();
			}
			if (taken.isEmpty()) {
				taken = cart.tryTakeCuttingBoard();
			}
			if (taken.isEmpty()) {
				taken = cart.tryTakeTray();
			}
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.SUCCESS;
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

	public static Vec3 getStoveParticlePos(BlockPos mainPos, Direction facing) {
		double dx = -2.5 / 16.0;
		double dz = 0.0;
		double rx = switch (facing) {
			case EAST -> -dz;
			case SOUTH -> -dx;
			case WEST -> dz;
			default -> dx;
		};
		double rz = switch (facing) {
			case EAST -> dx;
			case SOUTH -> -dz;
			case WEST -> -dx;
			default -> dz;
		};
		return new Vec3(mainPos.getX() + 0.5 + rx, mainPos.getY() + 19.1 / 16.0, mainPos.getZ() + 0.5 + rz);
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
