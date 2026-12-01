package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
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
 * 20L filtered water jug (Bình Nước Lọc 20L).
 * Holds up to 20 liters of purified drinking water for making iced tea & sweet tea.
 */
public class WaterJugItem extends BlockItem {
	public static final int MAX_WATER = 75;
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
				|| clickedState.is(TeaSetFeature.ALUMINUM_TEAPOT)) {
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

		if (other.is(TeaSetFeature.GLASS_CUP.asItem()) && GlassCupItem.getLiquid(other) == GlassLiquid.NONE) {
			if (getWater(jug) <= 0) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.empty"));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && tryConsume(jug, 1)) {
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

		return InteractionResult.PASS;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return getWater(stack) < MAX_WATER;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(getWater(stack) * 13.0f / MAX_WATER);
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
		tooltip.accept(Component.translatable("tooltip.vnmod.water_jug.amount", getWater(stack), MAX_WATER));
		tooltip.accept(Component.translatable("tooltip.vnmod.water_jug.guide"));
	}

	public static int getWater(ItemStack stack) {
		CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
		if (customData == null || !customData.copyTag().contains(TAG_WATER)) {
			return MAX_WATER;
		}
		return Mth.clamp(ModRegistry.getInt(customData.copyTag(), TAG_WATER, MAX_WATER), 0, MAX_WATER);
	}

	public static void setWater(ItemStack stack, int liters) {
		int clamped = Mth.clamp(liters, 0, MAX_WATER);
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_WATER, clamped));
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
