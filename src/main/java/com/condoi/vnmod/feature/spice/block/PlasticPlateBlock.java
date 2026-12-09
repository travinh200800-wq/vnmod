package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.block.SqueezeBottleBlock.BottleContents;
import com.condoi.vnmod.feature.spice.item.BastingBrushItem;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import com.condoi.vnmod.feature.spice.item.SqueezeBottleItem;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Dĩa Nhựa Cơm Tấm (Vietnamese Sidewalk Plastic Plate):
 * Assemble Cơm Tấm Sườn Bì Chả piece-by-piece in 3D:
 *   - Core: Cơm Tấm, Sườn Nướng, Bì Heo (rải sợi), Chả Trứng
 *   - Garnish (must place manually!): Dưa Leo Cắt Lát, Cà Chua Cắt Lát, Mỡ Hành (chỉ lá hành xanh), Tương Ớt!
 */
public class PlasticPlateBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty HAS_RICE = BooleanProperty.create("has_rice");
	public static final BooleanProperty HAS_RIBS = BooleanProperty.create("has_ribs");
	public static final BooleanProperty HAS_BI = BooleanProperty.create("has_bi");
	public static final BooleanProperty HAS_CHA = BooleanProperty.create("has_cha");
	public static final BooleanProperty HAS_CUCUMBER = BooleanProperty.create("has_cucumber");
	public static final BooleanProperty HAS_TOMATO = BooleanProperty.create("has_tomato");
	public static final BooleanProperty HAS_SCALLION_OIL = BooleanProperty.create("has_scallion_oil");
	public enum MangoSnack implements StringRepresentable {
		NONE("none"),
		GREEN("green"),
		GREEN_SALT("green_salt"),
		RIPE("ripe"),
		RIPE_SALT("ripe_salt");
		private final String n;
		MangoSnack(String n) { this.n = n; }
		@Override public String getSerializedName() { return n; }
	}
	public static final BooleanProperty HAS_CHILI_SAUCE = BooleanProperty.create("has_chili_sauce");
	public static final EnumProperty<MangoSnack> MANGO_SNACK = EnumProperty.create("mango_snack", MangoSnack.class);

	private static final VoxelShape SHAPE = Block.box(1.8, 0.0, 1.8, 14.2, 2.8, 14.2);

	public PlasticPlateBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(HAS_RICE, false)
				.setValue(HAS_RIBS, false)
				.setValue(HAS_BI, false)
				.setValue(HAS_CHA, false)
				.setValue(HAS_CUCUMBER, false)
				.setValue(HAS_TOMATO, false)
				.setValue(HAS_SCALLION_OIL, false)
				.setValue(HAS_CHILI_SAUCE, false)
				.setValue(MANGO_SNACK, MangoSnack.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HAS_RICE, HAS_RIBS, HAS_BI, HAS_CHA, HAS_CUCUMBER, HAS_TOMATO, HAS_SCALLION_OIL, HAS_CHILI_SAUCE, MANGO_SNACK);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	public static boolean isCompleteComTam(BlockState state) {
		return state.getValue(HAS_RICE) && state.getValue(HAS_RIBS) && state.getValue(HAS_BI) && state.getValue(HAS_CHA);
	}

	private static boolean hasAnyFood(BlockState state) {
		return state.getValue(HAS_RICE) || state.getValue(HAS_RIBS) || state.getValue(HAS_BI) || state.getValue(HAS_CHA);
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		return handleItemUse(stack, state, level, pos, player, hand)
				? InteractionResult.SUCCESS
				: super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		return handleItemUse(stack, state, level, pos, player, hand)
				? ItemInteractionResult.SUCCESS
				: ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	private boolean handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
		boolean creative = ModRegistry.isCreative(player);

		// 0. Serve Mango Slices + Chili Salt / Shrimp Chili Salt dip on Plastic Plate!
		if (!hasAnyFood(state)) {
			MangoSnack cur = state.getValue(MANGO_SNACK);
			if (cur == MangoSnack.NONE && (stack.is(SpiceFeature.SLICED_GREEN_MANGO) || stack.is(SpiceFeature.SLICED_RIPE_MANGO))) {
				if (!level.isClientSide()) {
					MangoSnack next = stack.is(SpiceFeature.SLICED_RIPE_MANGO) ? MangoSnack.RIPE : MangoSnack.GREEN;
					level.setBlock(pos, state.setValue(MANGO_SNACK, next), Block.UPDATE_ALL);
					if (!creative) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75f, 1.2f);
				}
				return true;
			}
			if ((cur == MangoSnack.GREEN || cur == MangoSnack.RIPE)) {
				boolean isChili = stack.is(SpiceFeature.CHILI_SALT)
						|| (stack.is(SpiceFeature.GLASS_JAR_ITEM) && KitchenJarItem.getContents(stack) == JarContents.CHILI_SALT && KitchenJarItem.getUses(stack) > 0);
				boolean isShrimp = stack.is(SpiceFeature.SHRIMP_CHILI_SALT)
						|| (stack.is(SpiceFeature.GLASS_JAR_ITEM) && KitchenJarItem.getContents(stack) == JarContents.SHRIMP_CHILI_SALT && KitchenJarItem.getUses(stack) > 0);
				if (isChili || isShrimp) {
					if (!level.isClientSide()) {
						MangoSnack next = cur == MangoSnack.RIPE ? MangoSnack.RIPE_SALT : MangoSnack.GREEN_SALT;
						level.setBlock(pos, state.setValue(MANGO_SNACK, next), Block.UPDATE_ALL);
						if (!creative) {
							if (stack.is(SpiceFeature.GLASS_JAR_ITEM)) KitchenJarItem.consumeUses(stack, player, hand, 1);
							else stack.shrink(1);
						}
						level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.3f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable(isShrimp ? "message.vnmod.plate.added_shrimp_salt" : "message.vnmod.plate.added_chili_salt"), true);
						}
					}
					return true;
				}
			}
		}

		// 1. Drizzle Scallion Oil (Mỡ Hành) via Hũ Mỡ Hành or Cọ Phết Mỡ Hành!
		if (hasAnyFood(state) && !state.getValue(HAS_SCALLION_OIL)) {
			boolean fromJar = stack.is(SpiceFeature.GLASS_JAR_ITEM)
					&& KitchenJarItem.getContents(stack) == JarContents.SCALLION_OIL
					&& KitchenJarItem.getUses(stack) > 0;
			boolean fromBrush = stack.is(SpiceFeature.BASTING_BRUSH) && BastingBrushItem.getUses(stack) > 0;
			if (fromJar || fromBrush) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(HAS_SCALLION_OIL, true), Block.UPDATE_ALL);
					if (!creative) {
						if (fromJar) KitchenJarItem.consumeUses(stack, player, hand, 1);
						else BastingBrushItem.setUses(stack, BastingBrushItem.getUses(stack) - 1);
					}
					level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.55f, 1.35f);
					if (level instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, 4, 0.16, 0.06, 0.16, 0.02);
					}
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.plastic_plate.added_scallion_oil"), true);
					}
				}
				return true;
			}
		}

		// 2. Squeeze Chili Sauce (Tương Ớt) via Chai Xịt Tương Ớt or Hũ Tương Ớt!
		if (hasAnyFood(state) && !state.getValue(HAS_CHILI_SAUCE)) {
			boolean fromBottle = stack.is(SpiceFeature.SQUEEZE_BOTTLE_ITEM)
					&& SqueezeBottleItem.getContents(stack) == BottleContents.CHILI_SAUCE
					&& SqueezeBottleItem.getUses(stack) > 0;
			boolean fromJar = stack.is(SpiceFeature.GLASS_JAR_ITEM)
					&& KitchenJarItem.getContents(stack) == JarContents.CHILI_SAUCE
					&& KitchenJarItem.getUses(stack) > 0;
			if (fromBottle || fromJar) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(HAS_CHILI_SAUCE, true), Block.UPDATE_ALL);
					if (!creative) {
						if (fromBottle) SqueezeBottleItem.consumeUses(stack, player, hand, 1);
						else KitchenJarItem.consumeUses(stack, player, hand, 1);
					}
					level.playSound(null, pos, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.6f, 1.35f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.plastic_plate.added_chili_sauce"), true);
					}
				}
				return true;
			}
		}

		// 3. Place core items & sliced vegetable garnishes one-by-one!
		BooleanProperty prop = null;
		if (stack.is(SpiceFeature.COOKED_BROKEN_RICE) && !state.getValue(HAS_RICE)) prop = HAS_RICE;
		else if (stack.is(SpiceFeature.GRILLED_PORK_RIBS) && !state.getValue(HAS_RIBS)) prop = HAS_RIBS;
		else if (stack.is(SpiceFeature.BI_HEO) && !state.getValue(HAS_BI)) prop = HAS_BI;
		else if (stack.is(SpiceFeature.STEAMED_EGG_MEATLOAF) && !state.getValue(HAS_CHA)) prop = HAS_CHA;
		else if (stack.is(SpiceFeature.SLICED_CUCUMBER) && !state.getValue(HAS_CUCUMBER)) prop = HAS_CUCUMBER;
		else if (stack.is(SpiceFeature.SLICED_TOMATO) && !state.getValue(HAS_TOMATO)) prop = HAS_TOMATO;

		if (prop != null) {
			if (!level.isClientSide()) {
				BlockState next = state.setValue(prop, true);
				level.setBlock(pos, next, Block.UPDATE_ALL);
				if (!creative) stack.shrink(1);
				level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1.1f);
				if (player instanceof ServerPlayer sp) {
					if (prop == HAS_TOMATO) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.plastic_plate.added_tomato"), true);
					} else if (prop == HAS_CUCUMBER) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.plastic_plate.added_cucumber"), true);
					} else if (isCompleteComTam(next) && !isCompleteComTam(state)) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.plastic_plate.com_tam_ready"), true);
					}
				}
			}
			return true;
		}
		return false;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		MangoSnack snack = state.getValue(MANGO_SNACK);
		if (snack != MangoSnack.NONE) {
			if (!level.isClientSide() && player.canEat(false)) {
				boolean dipped = snack == MangoSnack.GREEN_SALT || snack == MangoSnack.RIPE_SALT;
				int food = (snack == MangoSnack.RIPE || snack == MangoSnack.RIPE_SALT ? 3 : 2) + (dipped ? 3 : 0);
				player.getFoodData().eat(food, dipped ? 0.7f : 0.4f);
				level.setBlock(pos, state.setValue(MANGO_SNACK, MangoSnack.NONE), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.6f, 1.15f);
				if (player instanceof ServerPlayer sp && dipped) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.plate.ate_mango_dip"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (!isCompleteComTam(state)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			if (player.isShiftKeyDown()) {
				level.removeBlock(pos, false);
				ModRegistry.giveItem(player, new ItemStack(SpiceFeature.COM_TAM_SUON_BI_CHA));
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.1f);
			} else if (player.canEat(false)) {
				int nutrition = 14
						+ (state.getValue(HAS_CUCUMBER) ? 1 : 0)
						+ (state.getValue(HAS_TOMATO) ? 1 : 0)
						+ (state.getValue(HAS_SCALLION_OIL) ? 2 : 0)
						+ (state.getValue(HAS_CHILI_SAUCE) ? 1 : 0);
				float sat = 1.2f + (state.getValue(HAS_SCALLION_OIL) ? 0.2f : 0.0f);
				player.getFoodData().eat(nutrition, sat);
				level.setBlock(pos, state
						.setValue(HAS_RICE, false)
						.setValue(HAS_RIBS, false)
						.setValue(HAS_BI, false)
						.setValue(HAS_CHA, false)
						.setValue(HAS_CUCUMBER, false)
						.setValue(HAS_TOMATO, false)
						.setValue(HAS_SCALLION_OIL, false)
						.setValue(HAS_CHILI_SAUCE, false), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.6f, 1.0f);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && !ModRegistry.isCreative(player)) {
			if (isCompleteComTam(state)) {
				popResource(level, pos, new ItemStack(SpiceFeature.COM_TAM_SUON_BI_CHA));
				return super.playerWillDestroy(level, pos, state, player);
			}
			if (state.getValue(HAS_RICE)) popResource(level, pos, new ItemStack(SpiceFeature.COOKED_BROKEN_RICE));
			if (state.getValue(HAS_RIBS)) popResource(level, pos, new ItemStack(SpiceFeature.GRILLED_PORK_RIBS));
			if (state.getValue(HAS_BI)) popResource(level, pos, new ItemStack(SpiceFeature.BI_HEO));
			if (state.getValue(HAS_CHA)) popResource(level, pos, new ItemStack(SpiceFeature.STEAMED_EGG_MEATLOAF));
			if (state.getValue(HAS_CUCUMBER)) popResource(level, pos, new ItemStack(SpiceFeature.SLICED_CUCUMBER));
			if (state.getValue(HAS_TOMATO)) popResource(level, pos, new ItemStack(SpiceFeature.SLICED_TOMATO));
		}
		return super.playerWillDestroy(level, pos, state, player);
	}
}
