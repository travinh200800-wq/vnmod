package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.FirewoodPileBlockEntity;
import com.condoi.vnmod.feature.spice.item.BastingBrushItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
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
import net.minecraft.tags.ItemTags;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vietnamese Firewood & Ember Roasting Pile (Đống Củi / Bếp Than Vùi Khoai):
 * - Ignitable with Flint & Steel, Fire Charge, Gas Lighter (Bật Lửa), or Matchbox (Diêm)!
 * - Gradual burn-down: BURNING_HIGH -> BURNING_LOW -> EMBERS_HIGH -> EMBERS_LOW -> ASH.
 * - Can be stoked/refueled anytime (even on ASH!) with Sticks or Coal/Charcoal.
 * - Supports placing a Cooking Pot directly on top to boil food!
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
		BURNING_HIGH("burning_high"),
		BURNING_LOW("burning_low"),
		EMBERS_HIGH("embers_high"),
		EMBERS_LOW("embers_low"),
		ASH("ash");

		private final String name;

		PileStage(String name) {
			this.name = name;
		}

		public boolean isHot() {
			return this == BURNING_HIGH || this == BURNING_LOW || this == EMBERS_HIGH || this == EMBERS_LOW;
		}

		public boolean isWood() {
			return this == WOOD_1 || this == WOOD_2 || this == WOOD_3 || this == WOOD_4;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<PileStage> STAGE = EnumProperty.create("stage", PileStage.class);

	private static final VoxelShape SHAPE_LOW = Block.box(1.5, 0.0, 1.5, 14.5, 3.5, 14.5);
	private static final VoxelShape SHAPE_MED = Block.box(1.5, 0.0, 1.5, 14.5, 6.0, 14.5);
	private static final VoxelShape SHAPE_HIGH = Block.box(1.5, 0.0, 1.5, 14.5, 9.0, 14.5);

	public FirewoodPileBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(STAGE, PileStage.WOOD_1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(STAGE)) {
			case WOOD_1, EMBERS_HIGH, EMBERS_LOW, ASH, COAL_PILE -> SHAPE_LOW;
			case WOOD_2, WOOD_3, BURNING_LOW -> SHAPE_MED;
			case WOOD_4, BURNING_HIGH -> SHAPE_HIGH;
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
		if (!level.getBlockState(placePos).canBeReplaced()) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			PileStage initialStage = isStick ? PileStage.WOOD_1 : PileStage.COAL_PILE;
			level.setBlock(placePos, SpiceFeature.FIREWOOD_PILE.defaultBlockState().setValue(STAGE, initialStage), Block.UPDATE_ALL);
			if (!ModRegistry.isCreative(player)) stack.shrink(1);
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
		// Allow placing Cooking Pot directly on top of the firewood/ember pile!
		if (stack.is(SpiceFeature.COOKING_POT_ITEM)) {
			return InteractionResult.PASS;
		}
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
		if (stack.is(SpiceFeature.COOKING_POT_ITEM)) {
			return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		}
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

		// 1. Stack sticks/logs (WOOD_1..3 -> WOOD_4) OR stoke/refuel embers back into burning firewood, or ASH!
		boolean isLog = stack.is(ItemTags.LOGS_THAT_BURN);
		if (stack.is(Items.STICK) || isLog) {
			PileStage nextWood = switch (stage) {
				case ASH    -> isLog ? PileStage.WOOD_4 : PileStage.WOOD_1;
				case WOOD_1 -> isLog ? PileStage.WOOD_4 : PileStage.WOOD_2;
				case WOOD_2 -> isLog ? PileStage.WOOD_4 : PileStage.WOOD_3;
				case WOOD_3 -> PileStage.WOOD_4;
				default -> null;
			};
			if (nextWood != null) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(STAGE, nextWood), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.9f, 1.05f);
				}
				return InteractionResult.SUCCESS;
			}
			if (stage.isHot() && level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
				if (!level.isClientSide()) {
					if (isLog) {
						level.setBlock(pos, state.setValue(STAGE, PileStage.BURNING_HIGH), Block.UPDATE_ALL);
						be.setStageTicks(FirewoodPileBlockEntity.BURN_HIGH_TICKS);
					} else if (stage == PileStage.EMBERS_LOW) {
						level.setBlock(pos, state.setValue(STAGE, PileStage.BURNING_LOW), Block.UPDATE_ALL);
						be.setStageTicks(FirewoodPileBlockEntity.BURN_LOW_TICKS);
					} else if (stage == PileStage.EMBERS_HIGH || stage == PileStage.BURNING_LOW) {
						level.setBlock(pos, state.setValue(STAGE, PileStage.BURNING_HIGH), Block.UPDATE_ALL);
						be.setStageTicks(FirewoodPileBlockEntity.BURN_HIGH_TICKS);
					} else {
						be.addStageTicks(600, FirewoodPileBlockEntity.BURN_HIGH_TICKS * 2);
					}
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.9f, 1.15f);
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 2. Add coal/charcoal to stoke embers or revive ASH -> COAL_PILE
		if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
			if (stage == PileStage.ASH) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(STAGE, PileStage.COAL_PILE), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.9f, 1.0f);
				}
				return InteractionResult.SUCCESS;
			}
			if (stage.isHot() && level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
				if (!level.isClientSide()) {
					if (stage == PileStage.EMBERS_LOW) {
						level.setBlock(pos, state.setValue(STAGE, PileStage.EMBERS_HIGH), Block.UPDATE_ALL);
						be.setStageTicks(FirewoodPileBlockEntity.EMBER_HIGH_TICKS);
					} else if (stage == PileStage.EMBERS_HIGH) {
						be.addStageTicks(1200, FirewoodPileBlockEntity.EMBER_HIGH_TICKS * 2);
					} else {
						be.addStageTicks(600, FirewoodPileBlockEntity.BURN_HIGH_TICKS * 2);
					}
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 3. Ignite with Flint & Steel, Fire Charge, Gas Lighter (Bật Lửa), or Matchbox (Bao Diêm)!
		boolean isDurableIgnifer = stack.is(Items.FLINT_AND_STEEL)
				|| (TeaSetFeature.GAS_LIGHTER != null && stack.is(TeaSetFeature.GAS_LIGHTER))
				|| (TeaSetFeature.MATCHBOX != null && stack.is(TeaSetFeature.MATCHBOX));
		boolean isCharge = stack.is(Items.FIRE_CHARGE);
		if (isDurableIgnifer || isCharge) {
			if (stage.isWood() || stage == PileStage.COAL_PILE) {
				if (!level.isClientSide()) {
					PileStage litStage = stage == PileStage.COAL_PILE ? PileStage.EMBERS_HIGH : PileStage.BURNING_HIGH;
					int litTicks = stage == PileStage.COAL_PILE
							? FirewoodPileBlockEntity.EMBER_HIGH_TICKS
							: FirewoodPileBlockEntity.BURN_HIGH_TICKS;
					level.setBlock(pos, state.setValue(STAGE, litStage), Block.UPDATE_ALL);
					if (level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
						be.setStageTicks(litTicks);
					}
					if (isDurableIgnifer) {
						if (stack.isDamageableItem()) {
							ModRegistry.hurtAndBreak(stack, 1, player, hand);
						} else if (!ModRegistry.isCreative(player)) {
							stack.shrink(1);
						}
					} else if (!ModRegistry.isCreative(player)) {
						stack.shrink(1);
					}
					level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 3b. Brush scallion oil directly onto corn roasting/roasted on the fire or coals!
		if (stack.is(SpiceFeature.BASTING_BRUSH) && BastingBrushItem.isCoated(stack)
				&& level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be && be.hasBrushableCorn()) {
			if (!level.isClientSide() && be.tryBrushCorn()) {
				if (!ModRegistry.isCreative(player)) {
					BastingBrushItem.consumeUse(stack);
				}
				level.playSound(null, pos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.BLOCKS, 0.75f, 1.25f);
				level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25f, 1.55f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 6, 0.16, 0.06, 0.16, 0.02);
					sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.38, pos.getZ() + 0.5, 4, 0.14, 0.08, 0.14, 0.02);
				}
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.brush.applied_firewood"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 4. Bury raw sweet potatoes / corn (or roasted corn to warm & brush) into COAL_PILE or any hot fire/ember stage (up to 4!)
		if (FirewoodPileBlockEntity.getTypeCode(stack) > 0 && (stage == PileStage.COAL_PILE || stage.isHot())) {
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
				if (be.tryBuryPotato(stack)) {
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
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
		if (level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be && be.hasAnyPotato()) {
			if (!level.isClientSide()) {
				ItemStack pulled = be.tryPullOnePotato();
				if (!pulled.isEmpty()) {
					ModRegistry.giveItem(player, pulled);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.1f);
				}
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()) {
			boolean dropLoot = !ModRegistry.isCreative(player);
			if (level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
				for (ItemStack drop : be.drainAllPotatoes()) {
					if (dropLoot) {
						popResource(level, pos, drop);
					}
				}
			}
			if (dropLoot) {
				switch (state.getValue(STAGE)) {
					case WOOD_1 -> popResource(level, pos, new ItemStack(Items.STICK, 1));
					case WOOD_2 -> popResource(level, pos, new ItemStack(Items.STICK, 2));
					case WOOD_3 -> popResource(level, pos, new ItemStack(Items.STICK, 3));
					case WOOD_4 -> popResource(level, pos, new ItemStack(Items.STICK, 4));
					case COAL_PILE, EMBERS_HIGH, EMBERS_LOW -> popResource(level, pos, new ItemStack(Items.CHARCOAL, 1));
					default -> {}
				}
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FirewoodPileBlockEntity be) {
			be.preRemoveSideEffects(pos, state);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		PileStage stage = state.getValue(STAGE);
		double cx = pos.getX() + 0.5;
		double cy = pos.getY() + 0.25;
		double cz = pos.getZ() + 0.5;

		if (stage == PileStage.BURNING_HIGH || stage == PileStage.BURNING_LOW) {
			if (random.nextInt(5) == 0) {
				level.playLocalSound(cx, cy, cz, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
						0.6f + random.nextFloat() * 0.4f, 0.9f + random.nextFloat() * 0.3f, false);
			}
			level.addParticle(ParticleTypes.FLAME,
					cx + (random.nextDouble() - 0.5) * 0.35, cy + (stage == PileStage.BURNING_HIGH ? 0.18 : 0.08),
					cz + (random.nextDouble() - 0.5) * 0.35, 0.0, 0.03, 0.0);
			if (random.nextInt(2) == 0) {
				level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
						cx + (random.nextDouble() - 0.5) * 0.3, cy + 0.32, cz + (random.nextDouble() - 0.5) * 0.3,
						0.0, 0.045, 0.0);
			}
		} else if (stage == PileStage.EMBERS_HIGH || stage == PileStage.EMBERS_LOW) {
			if (random.nextInt(stage == PileStage.EMBERS_HIGH ? 4 : 8) == 0) {
				level.addParticle(ParticleTypes.SMOKE,
					cx + (random.nextDouble() - 0.5) * 0.4, cy, cz + (random.nextDouble() - 0.5) * 0.4,
					0.0, 0.02, 0.0);
			}
			if (stage == PileStage.EMBERS_HIGH && random.nextInt(14) == 0) {
				level.addParticle(ParticleTypes.LAVA, cx, cy, cz, 0.0, 0.0, 0.0);
			}
		}
	}
}
