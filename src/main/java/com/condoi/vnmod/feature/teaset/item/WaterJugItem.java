package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModDurabilityUtil;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.tobacco.item.BambooPipeItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * 40L filtered water jug (Bình Nước Lọc 40L).
 * Holds up to 40 pours of purified water (2 Water Buckets = full) for glasses, teapots, cooking pots, and bamboo pipes.
 */
public class WaterJugItem extends BlockItem {
	public static final int MAX_WATER = 40;
	public static final int BUCKET_REFILL = 20;
	public static final int BOTTLE_REFILL = 5;
	public static final int TEAPOT_COST = 2;
	public static final int POT_COST = 2;
	public static final int PIPE_COST = 1;
	public static final int GLASS_COST = 1;
	private static final int BAR_COLOR = 0x38B6FF;
	private static final String TAG_WATER = "WaterLiters";

	public WaterJugItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		BlockState clickedState = context.getLevel().getBlockState(context.getClickedPos());
		if (clickedState.is(TeaSetFeature.GLASS_CUP)
				|| clickedState.is(TeaSetFeature.PLATE)
				|| clickedState.is(TeaSetFeature.TEA_TRAY)
				|| clickedState.is(TeaSetFeature.PLASTIC_TABLE_RED)
				|| clickedState.is(TeaSetFeature.TEA_CART)
				|| clickedState.is(TeaSetFeature.ALUMINUM_TEAPOT)
				|| clickedState.is(TobaccoFeature.BAMBOO_PIPE_BLOCK)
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
		ItemStack jug = player.getItemInHand(hand);
		InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		ItemStack other = player.getItemInHand(otherHand);
		boolean consume = !ModRegistry.isCreative(player);

		if (other.is(TeaSetFeature.GLASS_CUP.asItem()) && GlassCupItem.getLiquid(other) == GlassLiquid.NONE) {
			if (getWater(jug) < GLASS_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.empty"));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && (!consume || tryConsume(jug, GLASS_COST))) {
				int iceUses = GlassCupItem.getIceUses(other);
				ItemStack filledGlass = GlassCupItem.createStack(iceUses, GlassLiquid.WATER);
				if (other.getCount() == 1) {
					player.setItemInHand(otherHand, filledGlass);
				} else {
					other.shrink(1);
					ModRegistry.giveItem(player, filledGlass);
				}
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.25f);
				sendActionBar(player, Component.translatable("message.vnmod.water_jug.poured_glass",
						getWater(jug), MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		if (other.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem()) && AluminumTeapotItem.isCompletelyEmpty(other)) {
			if (getWater(jug) < TEAPOT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							TEAPOT_COST, getWater(jug)));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && (!consume || tryConsume(jug, TEAPOT_COST))) {
				AluminumTeapotItem.setHasWater(other, true);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.1f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		if (other.is(SpiceFeature.COOKING_POT_ITEM) && CookingPotItem.isEmpty(other)) {
			if (getWater(jug) < POT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							POT_COST, getWater(jug)));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && (!consume || tryConsume(jug, POT_COST))) {
				CookingPotItem.setHasWater(other, true);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.05f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		if (other.is(TobaccoFeature.BAMBOO_PIPE) && BambooPipeItem.getWater(other) < BambooPipeItem.MAX_WATER) {
			if (getWater(jug) < PIPE_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.empty"));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && (!consume || tryConsume(jug, PIPE_COST))) {
				BambooPipeItem.setWater(other, BambooPipeItem.MAX_WATER);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.refilled",
						BambooPipeItem.MAX_WATER, BambooPipeItem.MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return getWater(stack) < getMaxWater(stack);
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(getWater(stack) * 13.0f / getMaxWater(stack));
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return BAR_COLOR;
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
		tooltip.accept(Component.translatable("tooltip.vnmod.water_jug.amount", getWater(stack), getMaxWater(stack)));
		tooltip.accept(Component.translatable("tooltip.vnmod.water_jug.guide"));
	}

	public static int getMaxWater(ItemStack stack) {
		return VnModDurabilityUtil.getMaxUses(stack, MAX_WATER);
	}

	public static int getWater(ItemStack stack) {
		int max = getMaxWater(stack);
		CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
		if (customData == null || !customData.copyTag().contains(TAG_WATER)) {
			return max;
		}
		return Mth.clamp(ModRegistry.getInt(customData.copyTag(), TAG_WATER, max), 0, max);
	}

	public static void setWater(ItemStack stack, int liters) {
		int max = getMaxWater(stack);
		int clamped = Mth.clamp(liters, 0, max);
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_WATER, clamped));
		VnModDurabilityUtil.syncDurability(stack, clamped, max);
	}

	public static boolean tryConsume(ItemStack stack, int liters) {
		int current = getWater(stack);
		if (current < liters) {
			return false;
		}
		setWater(stack, current - liters);
		return true;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
