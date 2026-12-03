package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.ThermosFlaskItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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
 * Vietnamese Aluminum Cooking Pot (Nồi):
 * Scoops 1 pot at a time even when holding a stack, keeping filled pots separate from empty ones.
 */
public class CookingPotItem extends BlockItem {
	private static final String TAG_WATER = "Water";
	private static final String TAG_BOILING = "BoilingWater";

	public CookingPotItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		Player player = context.getPlayer();
		ItemStack potStack = context.getItemInHand();

		if (player != null && isEmpty(potStack) && tryRefillFromAimedWater(level, player, context.getHand(), potStack)) {
			return InteractionResult.SUCCESS;
		}

		BlockState clickedState = level.getBlockState(context.getClickedPos());
		if (clickedState.is(TeaSetFeature.WATER_JUG_20L)
				|| clickedState.is(TeaSetFeature.PLASTIC_TABLE_RED)
				|| clickedState.is(TeaSetFeature.TEA_CART)
				|| clickedState.is(TeaSetFeature.ALUMINUM_TEAPOT)
				|| clickedState.is(TeaSetFeature.THERMOS_FLASK)) {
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
		return result == InteractionResult.PASS
				? super.use(level, player, hand)
				: ModRegistry.toUseResult(player.getItemInHand(hand), result);
	}
	*///?}

	private InteractionResult handleUse(Level level, Player player, InteractionHand hand) {
		ItemStack potStack = player.getItemInHand(hand);

		if (isEmpty(potStack) && tryRefillFromAimedWater(level, player, hand, potStack)) {
			return InteractionResult.SUCCESS;
		}

		InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		ItemStack other = player.getItemInHand(otherHand);
		boolean consume = !ModRegistry.isCreative(player);

		// Offhand 40L Water Jug -> scoop 2 portions into 1 pot
		if (isEmpty(potStack) && other.is(TeaSetFeature.WATER_JUG_20L.asItem())) {
			if (WaterJugItem.getWater(other) < WaterJugItem.POT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							WaterJugItem.POT_COST, WaterJugItem.getWater(other)));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && (!consume || WaterJugItem.tryConsume(other, WaterJugItem.POT_COST))) {
				applySinglePotState(player, hand, potStack, true, false, consume);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.85f, 1.05f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		// Offhand Water Bucket -> fill 1 pot
		if (isEmpty(potStack) && other.is(Items.WATER_BUCKET)) {
			if (!level.isClientSide()) {
				applySinglePotState(player, hand, potStack, true, false, consume);
				if (consume) {
					player.setItemInHand(otherHand, new ItemStack(Items.BUCKET));
				}
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.9f, 1.0f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		// Offhand Thermos Flask <-> held pot
		if (other.is(TeaSetFeature.THERMOS_FLASK.asItem())) {
			if (hasBoilingWater(potStack) && ThermosFlaskItem.getCharges(other) < ThermosFlaskItem.MAX_CHARGES) {
				if (!level.isClientSide()) {
					ThermosFlaskItem.setCharges(other, ThermosFlaskItem.MAX_CHARGES);
					applySinglePotState(player, hand, potStack, false, false, consume);
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.85f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.filled",
							ThermosFlaskItem.MAX_CHARGES, ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
			if (!hasBoilingWater(potStack) && ThermosFlaskItem.getCharges(other) > 0) {
				if (!level.isClientSide() && ThermosFlaskItem.tryConsumeOne(other)) {
					applySinglePotState(player, hand, potStack, false, true, consume);
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.85f, 1.2f);
					sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.thermos_poured",
							ThermosFlaskItem.getCharges(other), ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
		}

		// Offhand Aluminum Teapot <-> held pot
		if (other.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			if (isEmpty(potStack)) {
				if (AluminumTeapotItem.hasBoilingWater(other)) {
					if (!level.isClientSide()) {
						AluminumTeapotItem.setHasBoilingWater(other, false);
						applySinglePotState(player, hand, potStack, false, true, consume);
						level.playSound(null, player.getX(), player.getY(), player.getZ(),
								SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.85f, 1.15f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.boiling_water_filled"));
					}
					return InteractionResult.SUCCESS;
				}
				if (AluminumTeapotItem.hasWater(other)) {
					if (!level.isClientSide()) {
						AluminumTeapotItem.setHasWater(other, false);
						applySinglePotState(player, hand, potStack, true, false, consume);
						level.playSound(null, player.getX(), player.getY(), player.getZ(),
								SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.85f, 1.05f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
					}
					return InteractionResult.SUCCESS;
				}
			} else if (AluminumTeapotItem.isCompletelyEmpty(other)) {
				if (!level.isClientSide()) {
					if (hasBoilingWater(potStack)) {
						AluminumTeapotItem.setHasBoilingWater(other, true);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.poured_to_teapot_boiling"));
					} else {
						AluminumTeapotItem.setHasWater(other, true);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.poured_to_teapot"));
					}
					applySinglePotState(player, hand, potStack, false, false, consume);
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.85f, 1.15f);
				}
				return InteractionResult.SUCCESS;
			}
		}

		return InteractionResult.PASS;
	}

	private boolean tryRefillFromAimedWater(Level level, Player player, InteractionHand hand, ItemStack potStack) {
		BlockHitResult fluidHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (fluidHit.getType() != HitResult.Type.BLOCK) {
			return false;
		}
		BlockPos pos = fluidHit.getBlockPos();
		if (!level.getFluidState(pos).is(FluidTags.WATER)) {
			return false;
		}
		if (!level.isClientSide()) {
			applySinglePotState(player, hand, potStack, true, false, !ModRegistry.isCreative(player));
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.8f, 1.1f);
			sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
		}
		return true;
	}

	/**
	 * Splits 1 pot out of a stack when filling or emptying so scooping water
	 * never converts an entire stack of empty pots at once.
	 */
	private void applySinglePotState(
			Player player,
			InteractionHand hand,
			ItemStack potStack,
			boolean water,
			boolean boiling,
			boolean consumeFromStack
	) {
		ItemStack single = new ItemStack(this, 1);
		if (boiling) {
			setHasBoilingWater(single, true);
		} else if (water) {
			setHasWater(single, true);
		}

		if (potStack.getCount() <= 1) {
			if (!consumeFromStack && (water || boiling)) {
				// Creative mode holding 1 empty pot -> fill it in hand
				player.setItemInHand(hand, single);
			} else if (consumeFromStack || (!water && !boiling)) {
				player.setItemInHand(hand, single);
			}
			return;
		}

		if (consumeFromStack) {
			potStack.shrink(1);
		}
		ModRegistry.giveItem(player, single);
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
		if (hasBoilingWater(stack)) {
			tooltip.accept(Component.translatable("tooltip.vnmod.cooking_pot.has_boiling_water"));
		} else if (hasWater(stack)) {
			tooltip.accept(Component.translatable("tooltip.vnmod.cooking_pot.has_water"));
		} else {
			tooltip.accept(Component.translatable("tooltip.vnmod.cooking_pot.empty"));
		}
	}

	public static boolean isEmpty(ItemStack stack) {
		return !hasWater(stack) && !hasBoilingWater(stack);
	}

	public static boolean hasWater(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && ModRegistry.getBool(data.copyTag(), TAG_WATER, false);
	}

	public static void setHasWater(ItemStack stack, boolean water) {
		if (!water && !hasBoilingWater(stack)) {
			stack.remove(DataComponents.CUSTOM_DATA);
			return;
		}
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
		if (!boiling && !hasWater(stack)) {
			stack.remove(DataComponents.CUSTOM_DATA);
			return;
		}
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			tag.putBoolean(TAG_BOILING, boiling);
			if (boiling) {
				tag.putBoolean(TAG_WATER, false);
			}
		});
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
