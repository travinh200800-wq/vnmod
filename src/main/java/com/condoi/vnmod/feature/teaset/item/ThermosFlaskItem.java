package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModDurabilityUtil;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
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
 * Vietnamese Rang Dong vacuum thermos flask (Phích Nước Rạng Đông).
 * Filling it with 1 boiled aluminum teapot stores 3 boiling-water charges (1 pot -> 3 teapots)
 * so you can instant-brew tea anytime without needing a campfire or wait time.
 */
public class ThermosFlaskItem extends BlockItem {
	public static final int MAX_CHARGES = 3;
	private static final int BAR_COLOR = 0xE05A38;
	private static final String TAG_CHARGES = "HotWater";

	public ThermosFlaskItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		BlockState clickedState = context.getLevel().getBlockState(context.getClickedPos());
		if (clickedState.is(TeaSetFeature.ALUMINUM_TEAPOT)
				|| clickedState.is(TeaSetFeature.TEA_CART)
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
		ItemStack thermos = player.getItemInHand(hand);
		InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		ItemStack other = player.getItemInHand(otherHand);

		if (other.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			if (AluminumTeapotItem.hasBoilingWater(other) && getCharges(thermos) < MAX_CHARGES) {
				if (!level.isClientSide()) {
					setCharges(thermos, MAX_CHARGES);
					AluminumTeapotItem.setHasBoilingWater(other, false);
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.filled",
							MAX_CHARGES, MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}

			if (AluminumTeapotItem.isCompletelyEmpty(other) && getCharges(thermos) > 0) {
				if (!level.isClientSide()) {
					tryConsumeOne(thermos);
					AluminumTeapotItem.setHasBoilingWater(other, true);
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8f, 1.2f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.poured_to_pot",
							getCharges(thermos), MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
		}

		return InteractionResult.PASS;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return getCharges(stack) > 0;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(getCharges(stack) * 13.0f / getMaxCharges(stack));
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
		tooltip.accept(Component.translatable("tooltip.vnmod.thermos.charges", getCharges(stack), getMaxCharges(stack)));
		tooltip.accept(Component.translatable("tooltip.vnmod.thermos.guide"));
	}

	public static int getMaxCharges(ItemStack stack) {
		return VnModDurabilityUtil.getMaxUses(stack, MAX_CHARGES);
	}

	public static int getCharges(ItemStack stack) {
		int max = getMaxCharges(stack);
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data == null ? 0 : Mth.clamp(ModRegistry.getInt(data.copyTag(), TAG_CHARGES, 0), 0, max);
	}

	public static void setCharges(ItemStack stack, int charges) {
		int max = getMaxCharges(stack);
		int clamped = Mth.clamp(charges, 0, max);
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_CHARGES, clamped));
		VnModDurabilityUtil.syncDurability(stack, clamped, max);
	}

	public static boolean tryConsumeOne(ItemStack stack) {
		int current = getCharges(stack);
		if (current <= 0) {
			return false;
		}
		setCharges(stack, current - 1);
		return true;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
