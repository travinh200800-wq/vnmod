package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity.PotState;
import com.condoi.vnmod.feature.spice.blockentity.FirewoodPileBlockEntity;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.block.SqueezeBottleBlock.BottleContents;
import com.condoi.vnmod.feature.spice.item.SqueezeBottleItem;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.ThermosFlaskItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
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
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Consumer;

/**
 * Traditional Vietnamese Aluminum Cooking Pot (Nồi):
 * Fill with Water Bucket, 40L Jug (2 portions), Aluminum Teapot, or Rang Dong Thermos ->
 * boil plain water (5s) or add up to 4 sweet potatoes (12s) over Campfire, Fire, Magma,
 * lit Firewood Pile, or Tea Cart charcoal stove!
 */
public class CookingPotBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<CookingPotBlock> CODEC = simpleCodec(CookingPotBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum PotStage implements StringRepresentable {
		EMPTY("empty"),
		WATER("water"),
		BOILING("boiling"),
		READY("ready"),
		DRY_SALT("dry_salt"),
		SOY_MILK("soy_milk"),
		BROKEN_RICE("broken_rice"),
		CHILI_SAUCE("chili_sauce"),
		RICE_PAPER_READY("rice_paper_ready");

		private final String name;

		PotStage(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<PotStage> STAGE = EnumProperty.create("stage", PotStage.class);
	public static final BooleanProperty LID = BooleanProperty.create("lid");
	public static final BooleanProperty STEAMER = BooleanProperty.create("steamer");
	public static final BooleanProperty CLOTH = BooleanProperty.create("cloth");
	private static final VoxelShape SHAPE_STEAMER = Block.box(2.0, 0.0, 2.0, 14.0, 15.5, 14.0);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 8.0, 14.0);

	public CookingPotBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(STAGE, PotStage.EMPTY)
				.setValue(LID, true)
				.setValue(STEAMER, false)
				.setValue(CLOTH, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, STAGE, LID, STEAMER, CLOTH);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		boolean boiling = CookingPotItem.hasBoilingWater(stack);
		boolean water = CookingPotItem.hasWater(stack);
		if (boiling || water) {
			if (level.getBlockEntity(pos) instanceof CookingPotBlockEntity be) {
				be.getPotState().fillWater(boiling);
				be.setChanged();
			}
			level.setBlock(pos, state.setValue(STAGE, PotStage.WATER), Block.UPDATE_ALL);
		}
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
		return state.getValue(STEAMER) ? SHAPE_STEAMER : SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CookingPotBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
			Level level,
			BlockState state,
			BlockEntityType<T> blockEntityType
	) {
		return !level.isClientSide()
				? createTickerHelper(blockEntityType, SpiceFeature.COOKING_POT_BE, CookingPotBlockEntity::serverTick)
				: null;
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
		if (stack.is(SpiceFeature.STEAMER_ITEM)) {
			if (!state.getValue(STEAMER) && !state.getValue(CLOTH)) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(STEAMER, true).setValue(LID, false), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_PLACE, SoundSource.BLOCKS, 0.85f, 1.0f);
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.steamer_attached"));
				}
				return InteractionResult.SUCCESS;
			}
		}
		if (stack.is(SpiceFeature.STEAMER_CLOTH)) {
			if (!state.getValue(CLOTH) && !state.getValue(STEAMER)) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(CLOTH, true).setValue(LID, false), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.85f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.cloth_attached"));
				}
				return InteractionResult.SUCCESS;
			}
		}
		if (stack.is(SpiceFeature.RICE_FLOUR) && !state.getValue(CLOTH)) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.need_cloth"));
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(SpiceFeature.RAW_EGG_MEATLOAF) && !state.getValue(STEAMER)) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.need_steamer"));
			}
			return InteractionResult.SUCCESS;
		}
		if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity be)) {
			return InteractionResult.PASS;
		}
		PotState pot = be.getPotState();
		return handlePotItemUse(
				pot, level, pos, CookingPotBlockEntity.isHeated(level, pos),
				stack, player, hand,
				nextStage -> level.setBlock(pos, state.setValue(STAGE, nextStage).setValue(LID, false), Block.UPDATE_ALL),
				be::sync
		);
	}

	/**
	 * Shared pot item interaction logic used by both {@link CookingPotBlock} and a Cooking Pot seated on a {@code TeaCart}.
	 */
	public static InteractionResult handlePotItemUse(
			PotState pot,
			Level level,
			BlockPos soundPos,
			boolean heated,
			ItemStack stack,
			Player player,
			InteractionHand hand,
			Consumer<PotStage> onStageChange,
			Runnable onSync
	) {
		PotStage stage = pot.getStage();
		boolean consume = !ModRegistry.isCreative(player);

		// 1. Water Bucket -> fill empty pot with cold water; Empty Bucket <- scoop water back out
		if (stage == PotStage.EMPTY && stack.is(Items.WATER_BUCKET)) {
			if (!level.isClientSide()) {
				pot.fillWater(false);
				onStageChange.accept(pot.getStage());
				if (consume) {
					player.setItemInHand(hand, new ItemStack(Items.BUCKET));
				}
				level.playSound(null, soundPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
			}
			return InteractionResult.SUCCESS;
		}

		if (stage == PotStage.WATER && pot.isEmpty() && stack.is(Items.BUCKET)) {
			if (!level.isClientSide()) {
				pot.clearWater();
				onStageChange.accept(pot.getStage());
				if (consume) {
					if (stack.getCount() == 1) {
						player.setItemInHand(hand, new ItemStack(Items.WATER_BUCKET));
					} else {
						stack.shrink(1);
						ModRegistry.giveItem(player, new ItemStack(Items.WATER_BUCKET));
					}
				} else {
					ModRegistry.giveItem(player, new ItemStack(Items.WATER_BUCKET));
				}
				level.playSound(null, soundPos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
			}
			return InteractionResult.SUCCESS;
		}

		// 2. 40L Filtered Water Jug -> fill empty pot (costs 2 portions)
		if (stage == PotStage.EMPTY && stack.is(TeaSetFeature.WATER_JUG_20L.asItem())) {
			if (WaterJugItem.getWater(stack) < WaterJugItem.POT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							WaterJugItem.POT_COST, WaterJugItem.getWater(stack)));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide() && (!consume || WaterJugItem.tryConsume(stack, WaterJugItem.POT_COST))) {
				pot.fillWater(false);
				onStageChange.accept(pot.getStage());
				level.playSound(null, soundPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.85f, 1.05f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		// 3. Aluminum Teapot <-> Cooking Pot (cold or boiling water in both directions)
		if (stack.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			if (stage == PotStage.EMPTY) {
				if (AluminumTeapotItem.hasBoilingWater(stack)) {
					if (!level.isClientSide()) {
						AluminumTeapotItem.setHasBoilingWater(stack, false);
						pot.fillWater(true);
						onStageChange.accept(pot.getStage());
						level.playSound(null, soundPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.85f, 1.15f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.boiling_water_filled"));
					}
					return InteractionResult.SUCCESS;
				}
				if (AluminumTeapotItem.hasWater(stack)) {
					if (!level.isClientSide()) {
						AluminumTeapotItem.setHasWater(stack, false);
						pot.fillWater(false);
						onStageChange.accept(pot.getStage());
						level.playSound(null, soundPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.85f, 1.05f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
					}
					return InteractionResult.SUCCESS;
				}
			} else if (stage == PotStage.WATER && pot.isEmpty() && AluminumTeapotItem.isCompletelyEmpty(stack)) {
				if (!level.isClientSide()) {
					boolean boiled = pot.isBoilingWater();
					pot.clearWater();
					onStageChange.accept(pot.getStage());
					if (boiled) {
						AluminumTeapotItem.setHasBoilingWater(stack, true);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.poured_to_teapot_boiling"));
					} else {
						AluminumTeapotItem.setHasWater(stack, true);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.poured_to_teapot"));
					}
					level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85f, 1.15f);
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 4. Rang Dong Thermos Flask <-> Cooking Pot (boiling water in both directions)
		if (stack.is(TeaSetFeature.THERMOS_FLASK.asItem())) {
			if (stage == PotStage.WATER && pot.isEmpty() && pot.isBoilingWater()) {
				if (ThermosFlaskItem.getCharges(stack) < ThermosFlaskItem.MAX_CHARGES) {
					if (!level.isClientSide()) {
						pot.clearWater();
						onStageChange.accept(pot.getStage());
						ThermosFlaskItem.setCharges(stack, ThermosFlaskItem.MAX_CHARGES);
						level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85f, 1.15f);
						sendActionBar(player, Component.translatable("message.vnmod.thermos.filled",
								ThermosFlaskItem.MAX_CHARGES, ThermosFlaskItem.MAX_CHARGES));
					}
					return InteractionResult.SUCCESS;
				}
				return InteractionResult.PASS;
			}
			if (stage == PotStage.EMPTY || (stage == PotStage.WATER && pot.isEmpty() && !pot.isBoilingWater())) {
				if (ThermosFlaskItem.getCharges(stack) <= 0) {
					if (!level.isClientSide()) {
						sendActionBar(player, Component.translatable(
								stage == PotStage.EMPTY ? "message.vnmod.thermos.empty" : "message.vnmod.cooking_pot.not_boiling"));
					}
					return InteractionResult.CONSUME;
				}
				if (!level.isClientSide() && ThermosFlaskItem.tryConsumeOne(stack)) {
					pot.fillWater(true);
					onStageChange.accept(pot.getStage());
					level.playSound(null, soundPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.85f, 1.2f);
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.thermos_poured",
							ThermosFlaskItem.getCharges(stack), ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 4b. Scoop Hot Soy Milk from pot (GlassCup -> Hot Soy Milk Cup, empty GlassJar -> Soy Milk Jar!)
		if (stage == PotStage.SOY_MILK && !pot.isEmpty()) {
			if (stack.is(TeaSetFeature.GLASS_CUP.asItem()) && GlassCupItem.getLiquid(stack) == GlassLiquid.NONE) {
				if (!level.isClientSide()) {
					ItemStack taken = pot.tryTakeOne();
					if (!taken.isEmpty()) {
						if (consume) stack.shrink(1);
						ModRegistry.giveItem(player, GlassCupItem.createStack(0, GlassLiquid.HOT_SOY_MILK));
						level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.75f, 1.15f);
						if (stage != pot.getStage()) {
							onStageChange.accept(pot.getStage());
						} else {
							onSync.run();
						}
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.scooped_hot_soy_milk", pot.getItemCount()));
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (stack.is(SpiceFeature.GLASS_JAR_ITEM) && KitchenJarItem.getContents(stack) == JarContents.EMPTY) {
				if (!level.isClientSide()) {
					ItemStack taken = pot.tryTakeOne();
					if (!taken.isEmpty()) {
						if (consume) stack.shrink(1);
						ModRegistry.giveItem(player, KitchenJarItem.createSoyMilkJar(KitchenJarItem.SOY_MILK_MAX_USES));
						level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.0f);
						if (stage != pot.getStage()) {
							onStageChange.accept(pot.getStage());
						} else {
							onSync.run();
						}
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.scooped_soy_milk_jar", pot.getItemCount()));
					}
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 4c. Fill empty Squeeze Bottle (primary) or empty Glass Jar with Chili Sauce from pot!
		if (stage == PotStage.CHILI_SAUCE && !pot.isEmpty()) {
			if (stack.is(SpiceFeature.SQUEEZE_BOTTLE_ITEM) && SqueezeBottleItem.getContents(stack) == BottleContents.EMPTY) {
				if (!level.isClientSide()) {
					ItemStack taken = pot.tryTakeOne();
					if (!taken.isEmpty()) {
						if (consume) stack.shrink(1);
						ModRegistry.giveItem(player, SqueezeBottleItem.createChiliSauceBottle(SqueezeBottleItem.CHILI_SAUCE_MAX_USES));
						level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.05f);
						if (stage != pot.getStage()) {
							onStageChange.accept(pot.getStage());
						} else {
							onSync.run();
						}
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.scooped_chili_sauce_bottle", pot.getItemCount()));
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (stack.is(SpiceFeature.GLASS_JAR_ITEM) && KitchenJarItem.getContents(stack) == JarContents.EMPTY) {
				if (!level.isClientSide()) {
					ItemStack taken = pot.tryTakeOne();
					if (!taken.isEmpty()) {
						if (consume) stack.shrink(1);
						ModRegistry.giveItem(player, KitchenJarItem.createChiliSauceJar(KitchenJarItem.CHILI_SAUCE_MAX_USES));
						level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 0.95f);
						if (stage != pot.getStage()) {
							onStageChange.accept(pot.getStage());
						} else {
							onSync.run();
						}
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.scooped_chili_sauce_jar", pot.getItemCount()));
					}
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 4d. Add Chili Sauce seasonings (Minced Garlic, Sliced Tomato, Salt, Sugar) into Chili Sauce pot!
		if (stage == PotStage.BOILING && pot.getPrimaryCode() == 13 && !pot.isCooked()) {
			if (pot.tryAddChiliSeasoning(stack)) {
				if (!level.isClientSide()) {
					if (consume) stack.shrink(1);
					onSync.run();
					level.playSound(null, soundPos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.45f, 1.35f);
					if (pot.isChiliReadyToSimmer()) {
						sendActionBar(player, Component.translatable(heated
								? "message.vnmod.cooking_pot.chili_simmering"
								: "message.vnmod.cooking_pot.chili_need_heat"));
					} else {
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.chili_missing", pot.getMissingChiliText()));
					}
				}
				return InteractionResult.SUCCESS;
			}
		}

		// 4e. Optional: add Salt when boiling Raw Shrimp (code 15) for extra flavor & 2x Boiled Shrimp yield!
		if (stage == PotStage.BOILING && pot.getPrimaryCode() == 15 && !pot.isCooked() && stack.is(SpiceFeature.SALT) && !pot.isShrimpSalted()) {
			if (!level.isClientSide()) {
				pot.markShrimpSalted();
				if (consume) stack.shrink(1);
				onSync.run();
				level.playSound(null, soundPos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.45f, 1.4f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.shrimp_salted"));
			}
			return InteractionResult.SUCCESS;
		}

		// 5. Add raw sweet potato into pot with water
		if (CookingPotBlockEntity.getPotItemCode(stack) > 0) {
			if (stage == PotStage.EMPTY) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.need_water"));
				}
				return InteractionResult.SUCCESS;
			}
			if (stage == PotStage.WATER || stage == PotStage.BOILING) {
				if (!level.isClientSide()) {
					if (pot.tryAddPotato(stack)) {
						if (consume) stack.shrink(1);
						if (stage != pot.getStage()) {
							onStageChange.accept(pot.getStage());
						} else {
							onSync.run();
						}
						level.playSound(null, soundPos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.5f, 1.3f);
						if (pot.getPrimaryCode() == 13 && !pot.isChiliReadyToSimmer()) {
							sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.chili_missing", pot.getMissingChiliText()));
						} else {
							Component itemLabel = Component.translatable(CookingPotBlockEntity.getContentNameKey(pot.getPrimaryCode()));
							int cap = pot.getCurrentMaxCapacity();
							String key = heated ? "message.vnmod.cooking_pot.boiling" : "message.vnmod.cooking_pot.need_heat";
							sendActionBar(player, Component.translatable(key, itemLabel, pot.getItemCount(), cap));
						}
					} else {
						Component itemLabel = Component.translatable(CookingPotBlockEntity.getContentNameKey(pot.getPrimaryCode()));
						int cap = pot.getCurrentMaxCapacity();
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.full", pot.getItemCount(), cap, itemLabel));
					}
				}
				return InteractionResult.SUCCESS;
			}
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
		if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity be)) {
			return InteractionResult.PASS;
		}
		PotState pot = be.getPotState();
		boolean hasLid = state.getValue(LID);
		if (player.isShiftKeyDown()) {
			if (state.getValue(CLOTH) && pot.isEmpty()) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(CLOTH, false).setValue(LID, false), Block.UPDATE_ALL);
					ModRegistry.giveItem(player, new ItemStack(SpiceFeature.STEAMER_CLOTH));
					level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 0.8f, 1.1f);
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.cloth_removed"));
				}
				return InteractionResult.SUCCESS;
			}
			if (state.getValue(STEAMER) && pot.isEmpty() && !hasLid) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(STEAMER, false).setValue(LID, false), Block.UPDATE_ALL);
					ModRegistry.giveItem(player, new ItemStack(SpiceFeature.STEAMER_ITEM));
					level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_BREAK, SoundSource.BLOCKS, 0.8f, 1.1f);
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.steamer_removed"));
				}
				return InteractionResult.SUCCESS;
			}
			if (pot.getStage() == PotStage.EMPTY && pot.isEmpty() && !hasLid && !state.getValue(CLOTH)) {
				if (!level.isClientSide()) {
					ItemStack picked = be.toItemStack();
					level.removeBlock(pos, false);
					ModRegistry.giveItem(player, picked);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.1f);
				}
				return InteractionResult.SUCCESS;
			}
			if (!level.isClientSide()) {
				boolean nextLid = !hasLid;
				level.setBlock(pos, state.setValue(LID, nextLid), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.7f, nextLid ? 1.15f : 0.9f);
				sendActionBar(player, Component.translatable(nextLid ? "message.vnmod.cooking_pot.lid_closed" : "message.vnmod.cooking_pot.lid_opened"));
			}
			return InteractionResult.SUCCESS;
		}
		// Empty hand on a closed pot ALWAYS opens the lid cleanly
		if (hasLid) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(LID, false), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.7f, 0.9f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.lid_opened"));
			}
			return InteractionResult.SUCCESS;
		}
		// Empty hand on an open empty pot closes the lid cleanly
		if (pot.getStage() == PotStage.EMPTY && pot.isEmpty()) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(LID, true), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.7f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.lid_closed"));
			}
			return InteractionResult.SUCCESS;
		}
		if (pot.getStage() == PotStage.BOILING && !pot.isCooked()) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(LID, true), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.7f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.lid_closed"));
			}
			return InteractionResult.SUCCESS;
		}
		return handlePotEmptyHandUse(
				pot, level, pos, CookingPotBlockEntity.isHeated(level, pos),
				player, false,
				nextStage -> level.setBlock(pos, state.setValue(STAGE, nextStage).setValue(LID, false), Block.UPDATE_ALL),
				be::sync
		);
	}

	/**
	 * Shared empty-hand interaction for {@link CookingPotBlock} and a Cooking Pot seated on a {@code TeaCart}.
	 */
	public static InteractionResult handlePotEmptyHandUse(
			PotState pot,
			Level level,
			BlockPos soundPos,
			boolean heated,
			Player player,
			boolean showProgressWhenHeated,
			Consumer<PotStage> onStageChange,
			Runnable onSync
	) {
		PotStage stage = pot.getStage();
		if (stage == PotStage.WATER && pot.isEmpty()) {
			if (!level.isClientSide()) {
				if (pot.isBoilingWater()) {
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_boiled"));
				} else if (heated || pot.getBoilProgress() > 0) {
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_boiling_progress",
							pot.getWaterBoilPercent()));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_cold"));
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (stage == PotStage.SOY_MILK) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.soy_milk_ready", pot.getItemCount()));
			}
			return InteractionResult.SUCCESS;
		}
		if (stage == PotStage.CHILI_SAUCE) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.chili_sauce_ready", pot.getItemCount()));
			}
			return InteractionResult.SUCCESS;
		}
		if (stage == PotStage.BOILING && pot.getPrimaryCode() == 13 && !pot.isChiliReadyToSimmer()) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.chili_missing", pot.getMissingChiliText()));
			}
			return InteractionResult.SUCCESS;
		}
		if (stage != PotStage.BOILING && stage != PotStage.READY && stage != PotStage.DRY_SALT && stage != PotStage.BROKEN_RICE && stage != PotStage.RICE_PAPER_READY) {
			return InteractionResult.PASS;
		}

		if (showProgressWhenHeated && stage == PotStage.BOILING && heated && !pot.isCooked()) {
			if (!level.isClientSide()) {
				Component itemLabel = Component.translatable(CookingPotBlockEntity.getContentNameKey(pot.getPrimaryCode()));
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.boiling_progress",
						itemLabel, pot.getCookPercent()));
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide()) {
			PotStage prevStage = pot.getStage();
			ItemStack taken = pot.tryTakeOne();
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, soundPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.1f);
				if (pot.getStage() != prevStage) {
					onStageChange.accept(pot.getStage());
				} else {
					onSync.run();
				}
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

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && !ModRegistry.isCreative(player) && state.hasProperty(STEAMER) && state.getValue(STEAMER)) {
			popResource(level, pos, new ItemStack(SpiceFeature.STEAMER_ITEM));
		}
		if (!level.isClientSide() && !ModRegistry.isCreative(player) && state.hasProperty(CLOTH) && state.getValue(CLOTH)) {
			popResource(level, pos, new ItemStack(SpiceFeature.STEAMER_CLOTH));
		}
		if (!level.isClientSide()) {
			boolean dropLoot = !ModRegistry.isCreative(player);
			if (level.getBlockEntity(pos) instanceof CookingPotBlockEntity be) {
				for (ItemStack drop : be.drainAll()) {
					if (dropLoot) {
						popResource(level, pos, drop);
					}
				}
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CookingPotBlockEntity be) {
			be.preRemoveSideEffects(pos, state);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
