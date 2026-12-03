package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.function.Consumer;

/**
 * Aluminum teapot item storing cold water, boiling water, or brewed tea servings (0..24 cups).
 * Boil plain water on a campfire/cart stove and pour into a Rang Dong thermos (1 pot -> 3 refills)
 * to quick-brew tea anytime without fire!
 */
public class AluminumTeapotItem extends BlockItem {
	public static final int MAX_SERVINGS = 24;
	public static final int BREW_TIME_TICKS = 100;
	private static final String TAG_WATER = "Water";
	private static final String TAG_BOILING = "BoilingWater";
	private static final String TAG_SERVINGS = "TeaServings";

	public AluminumTeapotItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		Player player = context.getPlayer();
		ItemStack teapotStack = context.getItemInHand();

		if (player != null && tryRefillFromAimedWater(level, player, teapotStack)) {
			return InteractionResult.SUCCESS;
		}

		BlockState clickedState = level.getBlockState(context.getClickedPos());
		if (clickedState.is(TeaSetFeature.PLASTIC_TABLE_RED)
				|| clickedState.is(TeaSetFeature.TEA_TRAY)
				|| clickedState.is(TeaSetFeature.TEA_CART)
				|| clickedState.is(TeaSetFeature.THERMOS_FLASK)
				|| clickedState.is(TeaSetFeature.WATER_JUG_20L)
				|| clickedState.is(TeaSetFeature.TEACUP)
				|| clickedState.is(SpiceFeature.COOKING_POT)) {
			return InteractionResult.PASS;
		}

		return super.useOn(context);
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		InteractionResult result = handleUse(level, player, hand);
		return result == InteractionResult.PASS ? super.use(level, player, hand) : result;
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		InteractionResult result = handleUse(level, player, hand);
		return result == InteractionResult.PASS ? super.use(level, player, hand) : ModRegistry.toUseResult(player.getItemInHand(hand), result);
	}
	*///?}

	private InteractionResult handleUse(Level level, Player player, InteractionHand hand) {
		ItemStack teapotStack = player.getItemInHand(hand);

		if (tryRefillFromAimedWater(level, player, teapotStack)) {
			return InteractionResult.SUCCESS;
		}

		InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		ItemStack otherStack = player.getItemInHand(otherHand);

		// Quick-brew in offhand when holding boiling water teapot + dried tea leaves
		if (hasBoilingWater(teapotStack) && otherStack.is(TeaSetFeature.DRIED_TEA_LEAVES)) {
			if (!level.isClientSide()) {
				if (!ModRegistry.isCreative(player)) {
					otherStack.shrink(1);
				}
				setHasBoilingWater(teapotStack, false);
				setServings(teapotStack, MAX_SERVINGS);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.85f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.brewed",
						MAX_SERVINGS, MAX_SERVINGS));
			}
			return InteractionResult.SUCCESS;
		}

		// Transfer boiling water to/from an offhand thermos flask
		if (otherStack.is(TeaSetFeature.THERMOS_FLASK.asItem())) {
			if (hasBoilingWater(teapotStack) && ThermosFlaskItem.getCharges(otherStack) < ThermosFlaskItem.MAX_CHARGES) {
				if (!level.isClientSide()) {
					ThermosFlaskItem.setCharges(otherStack, ThermosFlaskItem.MAX_CHARGES);
					setHasBoilingWater(teapotStack, false);
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.filled",
							ThermosFlaskItem.MAX_CHARGES, ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
			if (isCompletelyEmpty(teapotStack) && ThermosFlaskItem.getCharges(otherStack) > 0) {
				if (!level.isClientSide()) {
					ThermosFlaskItem.tryConsumeOne(otherStack);
					setHasBoilingWater(teapotStack, true);
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.2f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.poured_to_pot",
							ThermosFlaskItem.getCharges(otherStack), ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
		}

		if (isCompletelyEmpty(teapotStack) && otherStack.is(TeaSetFeature.WATER_JUG_20L.asItem())) {
			boolean consume = !ModRegistry.isCreative(player);
			if (WaterJugItem.getWater(otherStack) < WaterJugItem.TEAPOT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							WaterJugItem.TEAPOT_COST, WaterJugItem.getWater(otherStack)));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && (!consume || WaterJugItem.tryConsume(otherStack, WaterJugItem.TEAPOT_COST))) {
				setHasWater(teapotStack, true);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.1f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		if (isCompletelyEmpty(teapotStack) && otherStack.is(Items.POTION)) {
			if (!level.isClientSide()) {
				setHasWater(teapotStack, true);
				if (!ModRegistry.isCreative(player)) {
					otherStack.shrink(1);
					ModRegistry.giveItem(player, new ItemStack(Items.GLASS_BOTTLE));
				}
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}

	private boolean tryRefillFromAimedWater(Level level, Player player, ItemStack teapotStack) {
		BlockHitResult fluidHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (fluidHit.getType() != HitResult.Type.BLOCK) {
			return false;
		}
		BlockPos pos = fluidHit.getBlockPos();
		if (!level.getFluidState(pos).is(FluidTags.WATER)) {
			return false;
		}

		if (!level.isClientSide()) {
			if (getServings(teapotStack) > 0 || hasBoilingWater(teapotStack)) {
				sendActionBar(player, Component.translatable("message.vnmod.teapot.already_full"));
			} else {
				setHasWater(teapotStack, true);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.7f, 1.25f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
		}
		return true;
	}

	//? if >=1.21.5 {
	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay display,
			Consumer<Component> tooltip,
			TooltipFlag flag
	) {
		addTooltipLines(stack, tooltip);
	}
	//?} else {
	/*@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			List<Component> tooltip,
			TooltipFlag flag
	) {
		addTooltipLines(stack, tooltip::add);
	}
	*///?}

	private static void addTooltipLines(ItemStack stack, Consumer<Component> tooltip) {
		int servings = getServings(stack);
		if (servings > 0) {
			tooltip.accept(Component.translatable("tooltip.vnmod.teapot.brewed", servings, MAX_SERVINGS));
		} else if (hasBoilingWater(stack)) {
			tooltip.accept(Component.translatable("tooltip.vnmod.teapot.has_boiling_water"));
		} else if (hasWater(stack)) {
			tooltip.accept(Component.translatable("tooltip.vnmod.teapot.has_water"));
		} else {
			tooltip.accept(Component.translatable("tooltip.vnmod.teapot.empty"));
		}
		tooltip.accept(Component.translatable("tooltip.vnmod.teapot.guide"));
	}

	public static boolean isCompletelyEmpty(ItemStack stack) {
		return !hasWater(stack) && !hasBoilingWater(stack) && getServings(stack) <= 0;
	}

	public static boolean hasWater(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && ModRegistry.getBool(data.copyTag(), TAG_WATER, false);
	}

	public static void setHasWater(ItemStack stack, boolean water) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			tag.putBoolean(TAG_WATER, water);
			if (water) {
				tag.putBoolean(TAG_BOILING, false);
			}
		});
	}

	public static boolean hasBoilingWater(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && ModRegistry.getBool(data.copyTag(), TAG_BOILING, false);
	}

	public static void setHasBoilingWater(ItemStack stack, boolean boiling) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			tag.putBoolean(TAG_BOILING, boiling);
			if (boiling) {
				tag.putBoolean(TAG_WATER, false);
			}
		});
	}

	public static int getServings(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data == null ? 0 : ModRegistry.getInt(data.copyTag(), TAG_SERVINGS, 0);
	}

	public static void setServings(ItemStack stack, int servings) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			int clamped = Math.clamp(servings, 0, MAX_SERVINGS);
			tag.putInt(TAG_SERVINGS, clamped);
			if (clamped > 0) {
				tag.putBoolean(TAG_WATER, false);
				tag.putBoolean(TAG_BOILING, false);
			}
		});
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
