package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.FirewoodPileBlockEntity;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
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
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vietnamese Firewood & Ember Roasting Pile (Đống Củi / Bếp Than Vùi Khoai):
 * - Shift+Right-Click ground with Stick -> place firewood pile; Right-Click with Stick up to 4 layers.
 * - Shift+Right-Click ground with Coal/Charcoal -> place coal mound directly.
 * - Light with Flint & Steel or Fire Charge -> wood burns into hot embers; coal ignites into hot embers.
 * - Right-Click with any raw sweet potato to bury up to 4 tubers -> roasted after 15s, burnt black after 30s!
 */
public class FirewoodPileBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<FirewoodPileBlock> CODEC = simpleCodec(FirewoodPileBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum PileStage implements StringRepresentable {
		WOOD_1("wood_1"),
		WOOD_2("wood_2"),
		WOOD_3("wood_3"),
		WOOD_4("wood_4"),
		COAL_PILE("coal_pile"),
		BURNING("burning"),
		EMBERS("embers"),
		ASH("ash");

		private final String name;

		PileStage(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<PileStage> STAGE = EnumProperty.create("stage", PileStage.class);
	public static final BooleanProperty HAS_POTATO = BooleanProperty.create("has_potato");

	private static final VoxelShape SHAPE_LOW = Block.box(1.5, 0.0, 1.5, 14.5, 3.5, 14.5);
	private static final VoxelShape SHAPE_MED = Block.box(1.5, 0.0, 1.5, 14.5, 6.0, 14.5);
	private static final VoxelShape SHAPE_HIGH = Block.box(1.5, 0.0, 1.5, 14.5, 9.0, 14.5);

	public FirewoodPileBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(STAGE, PileStage.WOOD_1)
				.setValue(HAS_POTATO, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE, HAS_POTATO);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(STAGE)) {
			case WOOD_1, EMBERS, ASH, COAL_PILE -> SHAPE_LOW;
			case WOOD_2, WOOD_3 -> SHAPE_MED;
			case WOOD_4, BURNING -> SHAPE_HIGH;
		};
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FirewoodPileBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
			Level level,
			BlockState state,
			BlockEntityType<T> blockEntityType
	) {
		return !level.isClientSide()
				? createTickerHelper(blockEntityType, SpiceFeature.FIREWOOD_PILE_BE, FirewoodPileBlockEntity::serverTick)
				: null;
	}

	/**
	 * Hooked in UseBlockCallback: Shift + Right-Click top of a solid block with Stick or Coal/Charcoal
	 * to build a firewood bundle or coal roasting mound right on the ground!
	 */
	public static InteractionResult handleRightClickPlace(
			Player player,
			Level level,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (player.isSpectator() || !player.isShiftKeyDown() || hitResult.getDirection() != Direction.UP) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		boolean isStick = stack.is(Items.STICK);
		boolean isCoal = stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
		if (!isStick && !isCoal) {
			return InteractionResult.PASS;
		}

		BlockPos clicked = hitResult.getBlockPos();
		BlockState clickedState = level.getBlockState(clicked);
		if (clickedState.is(SpiceFeature.FIREWOOD_PILE)) {
			return InteractionResult.PASS;
		}
		if (!clickedState.isFaceSturdy(level, clicked, Direction.UP)) {
			return InteractionResult.PASS;
		}

		BlockPos placePos = clicked.above();
		BlockState targetState = level.getBlockState(placePos);
		if (!targetState.canBeReplaced()) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			PileStage initialStage = isStick ? PileStage.WOOD_1 : PileStage.COAL_PILE;
			level.setBlock(placePos, SpiceFeature.FIREWOOD_PILE.defaultBlockState()
					.setValue(STAGE, initialStage)
					.setValue(HAS_POTATO, false), Block.UPDATE_ALL);
			if (!ModRegistry.isCreative(player)) {
				stack.shrink(1);
			}
			level.playSound(null, placePos,
					isStick ? SoundEvents.WOOD_PLACE : SoundEvents.GRAVEL_PLACE,
					SoundSource.BLOCKS, 0.9f, 1.0f);
		}
		return InteractionResult.SUCCESS;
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
		InteractionResult res = handleItemUse(stack, state, level, pos, player, hand);
		if (res != InteractionResult.PASS) {
			return res;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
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
		InteractionResult res = handleItemUse(stack, state, level, pos, player, hand);
		if (res != InteractionResult.PASS) {
			return ModRegistry.toItemInteraction(res);
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}
	*///?}

	private InteractionResult handleItemUse(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand
	) {
		PileStage stage = state.getValue(STAGE);

		// 1. Stack more sticks onto firewood pile (WOOD_1 -> WOOD_4)
		if (stack.is(Items.STICK)) {
			PileStage next = switch (stage) {
				case WOOD_1 -> PileStage.WOOD_2;
				case WOOD_2 -> PileStage.WOOD_3;
				case WOOD_3 -> PileStage.WOOD_4;
				default -> null;
			};
			if (next != null) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(STAGE, next), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.9f, 1.05f);
				}
				return InteractionResult.SUCCESS;
			}
			if (stage == PileStage.EMBERS && level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
				if (!level.isClientSide()) {
					be.addEmberTicks(600);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.9f, 1.1f);
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 2. Add coal/charcoal to refuel embers or revive ash
		if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
			if (stage == PileStage.EMBERS && level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
				if (!level.isClientSide()) {
					be.addEmberTicks(1200);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
				}
				return InteractionResult.SUCCESS;
			}
			if (stage == PileStage.ASH) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(STAGE, PileStage.COAL_PILE), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.9f, 1.0f);
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 3. Ignite firewood pile (BURNING -> EMBERS) or coal mound (-> EMBERS directly!)
		boolean isFlint = stack.is(Items.FLINT_AND_STEEL);
		boolean isCharge = stack.is(Items.FIRE_CHARGE);
		if (isFlint || isCharge) {
			if (stage == PileStage.WOOD_1 || stage == PileStage.WOOD_2 || stage == PileStage.WOOD_3 || stage == PileStage.WOOD_4) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(STAGE, PileStage.BURNING), Block.UPDATE_ALL);
					if (level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
						be.setStageTicks(FirewoodPileBlockEntity.BURN_TO_EMBERS_TICKS);
					}
					if (isFlint) {
						ModRegistry.hurtAndBreak(stack, 1, player, hand);
					} else if (!ModRegistry.isCreative(player)) {
						stack.shrink(1);
					}
					level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
				}
				return InteractionResult.SUCCESS;
			}
			if (stage == PileStage.COAL_PILE) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(STAGE, PileStage.EMBERS), Block.UPDATE_ALL);
					if (level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
						be.setStageTicks(FirewoodPileBlockEntity.EMBER_DURATION_TICKS);
					}
					if (isFlint) {
						ModRegistry.hurtAndBreak(stack, 1, player, hand);
					} else if (!ModRegistry.isCreative(player)) {
						stack.shrink(1);
					}
					level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 4. Bury raw sweet potatoes into COAL_PILE, BURNING, or EMBERS (up to 4!)
		if (FirewoodPileBlockEntity.getTypeCode(stack) > 0
				&& (stage == PileStage.COAL_PILE || stage == PileStage.BURNING || stage == PileStage.EMBERS)) {
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
				if (be.tryBuryPotato(stack)) {
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					if (!state.getValue(HAS_POTATO)) {
						level.setBlock(pos, state.setValue(HAS_POTATO, true), Block.UPDATE_ALL);
					}
					level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.firewood.buried",
								be.getPotatoCount(), FirewoodPileBlockEntity.MAX_POTATOES), true);
					}
				} else if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.firewood.full"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!state.getValue(HAS_POTATO)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
			ItemStack pulled = be.tryPullOnePotato();
			if (!pulled.isEmpty()) {
				ModRegistry.giveItem(player, pulled);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.1f);
				if (!be.hasAnyPotato()) {
					level.setBlock(pos, state.setValue(HAS_POTATO, false), Block.UPDATE_ALL);
				}
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && !ModRegistry.isCreative(player)) {
			if (level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
				for (ItemStack drop : be.drainAllPotatoes()) {
					popResource(level, pos, drop);
				}
			}
			PileStage st = state.getValue(STAGE);
			switch (st) {
				case WOOD_1 -> popResource(level, pos, new ItemStack(Items.STICK, 1));
				case WOOD_2 -> popResource(level, pos, new ItemStack(Items.STICK, 2));
				case WOOD_3 -> popResource(level, pos, new ItemStack(Items.STICK, 3));
				case WOOD_4 -> popResource(level, pos, new ItemStack(Items.STICK, 4));
				case COAL_PILE, EMBERS -> popResource(level, pos, new ItemStack(Items.CHARCOAL, 1));
				default -> {}
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		PileStage stage = state.getValue(STAGE);
		double cx = pos.getX() + 0.5;
		double cy = pos.getY() + 0.25;
		double cz = pos.getZ() + 0.5;

		if (stage == PileStage.BURNING) {
			if (random.nextInt(5) == 0) {
				level.playLocalSound(cx, cy, cz, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
						0.6f + random.nextFloat() * 0.4f, 0.9f + random.nextFloat() * 0.3f, false);
			}
			level.addParticle(ParticleTypes.FLAME,
					cx + (random.nextDouble() - 0.5) * 0.4, cy + 0.15, cz + (random.nextDouble() - 0.5) * 0.4,
					0.0, 0.03, 0.0);
			if (random.nextInt(2) == 0) {
				level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						cx + (random.nextDouble() - 0.5) * 0.3, cy + 0.35, cz + (random.nextDouble() - 0.5) * 0.3,
						0.0, 0.05, 0.0);
			}
		} else if (stage == PileStage.EMBERS) {
			if (random.nextInt(4) == 0) {
				level.addParticle(ParticleTypes.SMOKE,
					cx + (random.nextDouble() - 0.5) * 0.45, cy, cz + (random.nextDouble() - 0.5) * 0.45,
					0.0, 0.02, 0.0);
			}
			if (random.nextInt(14) == 0) {
				level.addParticle(ParticleTypes.LAVA, cx, cy, cz, 0.0, 0.0, 0.0);
			}
		}
	}
}
