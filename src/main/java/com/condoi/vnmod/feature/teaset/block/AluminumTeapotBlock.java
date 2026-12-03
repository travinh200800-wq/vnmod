package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.teaset.TeaEffects;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.blockentity.AluminumTeapotBlockEntity;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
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
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Traditional aluminum teapot (ấm trà nhôm).
 * Place on top of a lit campfire with water inside, then add dried tea leaves to brew hot tea!
 * Shift+Right-Click quickly picks up the teapot preserving its water/brewed tea state.
 */
public class AluminumTeapotBlock extends HorizontalDirectionalBlock implements EntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<AluminumTeapotBlock> CODEC = simpleCodec(AluminumTeapotBlock::new);

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	*///?}
	public static final BooleanProperty FILLED = BooleanProperty.create("filled");
	private static final VoxelShape SHAPE = Block.box(4.7, 0.0, 4.7, 11.3, 7.2, 11.3);

	public AluminumTeapotBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(FILLED, false));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		boolean filled = AluminumTeapotItem.getServings(context.getItemInHand()) > 0;
		return defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(FILLED, filled);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (level.getBlockEntity(pos) instanceof AluminumTeapotBlockEntity potBe) {
			potBe.loadFromStack(stack);
			boolean filled = potBe.getServings() > 0;
			if (state.getValue(FILLED) != filled) {
				level.setBlock(pos, state.setValue(FILLED, filled), Block.UPDATE_ALL);
			}
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FILLED);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AluminumTeapotBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
			Level level,
			BlockState state,
			BlockEntityType<T> blockEntityType
	) {
		if (!level.isClientSide() && blockEntityType == TeaSetFeature.ALUMINUM_TEAPOT_BE) {
			return (lvl, pos, st, be) -> AluminumTeapotBlockEntity.serverTick(lvl, pos, st, (AluminumTeapotBlockEntity) be);
		}
		return null;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (CookingPotBlockEntity.isHeated(level, pos) && random.nextInt(3) == 0) {
			level.addParticle(
					ParticleTypes.CAMPFIRE_COSY_SMOKE,
					pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.15,
					pos.getY() + 0.45,
					pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.15,
					0.0, 0.03, 0.0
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
		if (!(level.getBlockEntity(pos) instanceof AluminumTeapotBlockEntity potBe)) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			return pickUpTeapot(level, pos, player, potBe);
		}

		// Fill water into placed teapot using 40L Water Jug (costs 2)
		if (stack.is(TeaSetFeature.WATER_JUG_20L.asItem()) && !potBe.hasWater() && !potBe.hasBoilingWater() && potBe.getServings() <= 0) {
			if (WaterJugItem.getWater(stack) < WaterJugItem.TEAPOT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							WaterJugItem.TEAPOT_COST, WaterJugItem.getWater(stack)));
				}
				return InteractionResult.SUCCESS;
			}
			if (!level.isClientSide()) {
				potBe.setHasWater(true);
				if (!ModRegistry.isCreative(player)) {
					WaterJugItem.setWater(stack, WaterJugItem.getWater(stack) - WaterJugItem.TEAPOT_COST);
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		// Transfer cold or boiling water to/from a held Cooking Pot
		if (stack.is(SpiceFeature.COOKING_POT_ITEM)) {
			if (!potBe.hasWater() && !potBe.hasBoilingWater() && potBe.getServings() <= 0) {
				if (CookingPotItem.hasBoilingWater(stack)) {
					if (!level.isClientSide()) {
						CookingPotItem.setHasBoilingWater(stack, false);
						potBe.setHasBoilingWater(true);
						level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.poured_to_teapot_boiling"));
					}
					return InteractionResult.SUCCESS;
				}
				if (CookingPotItem.hasWater(stack)) {
					if (!level.isClientSide()) {
						CookingPotItem.setHasWater(stack, false);
						potBe.setHasWater(true);
						level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.05f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.poured_to_teapot"));
					}
					return InteractionResult.SUCCESS;
				}
			} else if (CookingPotItem.isEmpty(stack) && potBe.getServings() <= 0) {
				if (potBe.hasBoilingWater()) {
					if (!level.isClientSide()) {
						potBe.setHasBoilingWater(false);
						CookingPotItem.setHasBoilingWater(stack, true);
						level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.15f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.boiling_water_filled"));
					}
					return InteractionResult.SUCCESS;
				}
				if (potBe.hasWater()) {
					if (!level.isClientSide()) {
						potBe.setHasWater(false);
						CookingPotItem.setHasWater(stack, true);
						level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.05f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
					}
					return InteractionResult.SUCCESS;
				}
			}
		}

		// Fill water into placed teapot using Water Bottle
		if (stack.is(Items.POTION) && !potBe.hasWater() && !potBe.hasBoilingWater() && potBe.getServings() <= 0) {
			if (!level.isClientSide()) {
				potBe.setHasWater(true);
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
					ModRegistry.giveItem(player, new ItemStack(Items.GLASS_BOTTLE));
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		// Transfer boiling water to/from held Thermos Flask
		if (stack.is(TeaSetFeature.THERMOS_FLASK.asItem())) {
			if (potBe.hasBoilingWater() && ThermosFlaskItem.getCharges(stack) < ThermosFlaskItem.MAX_CHARGES) {
				if (!level.isClientSide()) {
					ThermosFlaskItem.setCharges(stack, ThermosFlaskItem.MAX_CHARGES);
					potBe.setHasBoilingWater(false);
					level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.filled",
							ThermosFlaskItem.MAX_CHARGES, ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
			if (!potBe.hasWater() && !potBe.hasBoilingWater() && potBe.getServings() <= 0) {
				if (ThermosFlaskItem.getCharges(stack) > 0) {
					if (!level.isClientSide() && ThermosFlaskItem.tryConsumeOne(stack)) {
						potBe.setHasBoilingWater(true);
						level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.2f);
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

		// Brew tea: instant if water is already boiled, otherwise 5 seconds on a lit campfire
		if (stack.is(TeaSetFeature.DRIED_TEA_LEAVES)) {
			if (potBe.isBrewing()) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.teapot.brewing_progress",
							potBe.getBrewPercent()));
				}
				return InteractionResult.CONSUME;
			}
			if (potBe.getServings() > 0) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.teapot.already_full"));
				}
				return InteractionResult.CONSUME;
			}
			if (potBe.hasBoilingWater()) {
				if (!level.isClientSide()) {
					if (!ModRegistry.isCreative(player)) {
						stack.shrink(1);
					}
					potBe.setServings(AluminumTeapotItem.MAX_SERVINGS);
					level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.85f, 1.15f);
					if (level instanceof ServerLevel serverLevel) {
						TeaEffects.emitBrewSteam(serverLevel, Vec3.atCenterOf(pos).add(0.0, 0.35, 0.0));
					}
					sendActionBar(player, Component.translatable("message.vnmod.teapot.instant_brewed",
							AluminumTeapotItem.MAX_SERVINGS, AluminumTeapotItem.MAX_SERVINGS));
				}
				return InteractionResult.SUCCESS;
			}
			if (!potBe.hasWater()) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.teapot.need_water"));
				}
				return InteractionResult.CONSUME;
			}
			if (!CookingPotBlockEntity.isHeated(level, pos)) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.teapot.need_campfire"));
				}
				return InteractionResult.CONSUME;
			}

			if (!level.isClientSide()) {
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
				}
				potBe.startBrewing();
				level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.brewing_started"));
			}
			return InteractionResult.SUCCESS;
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
		if (!(level.getBlockEntity(pos) instanceof AluminumTeapotBlockEntity potBe)) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			return pickUpTeapot(level, pos, player, potBe);
		}

		if (potBe.isBrewing()) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.teapot.brewing_progress",
						potBe.getBrewPercent()));
			}
			return InteractionResult.SUCCESS;
		}

		if (potBe.hasBoilingWater()) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_boiled"));
			}
			return InteractionResult.SUCCESS;
		}

		if (potBe.isHeatingWater()) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.teapot.boiling_progress",
						potBe.getBrewPercent()));
			}
			return InteractionResult.SUCCESS;
		}

		if (potBe.getServings() <= 0) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			TeaEffects.drinkCup(level, player);
			potBe.setServings(potBe.getServings() - 1);
		}
		return InteractionResult.SUCCESS;
	}

	private static InteractionResult pickUpTeapot(Level level, BlockPos pos, Player player, AluminumTeapotBlockEntity potBe) {
		if (!level.isClientSide()) {
			ItemStack picked = potBe.toItemStack();
			level.removeBlock(pos, false);
			ModRegistry.giveItem(player, picked);
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
		}
		return InteractionResult.SUCCESS;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
