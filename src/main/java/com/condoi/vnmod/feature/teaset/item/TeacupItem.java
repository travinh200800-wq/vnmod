package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaEffects;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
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
 * Ceramic teacup item. When filled with tea, hold Right-Click to drink it and receive an empty teacup back.
 */
public class TeacupItem extends BlockItem {
	private static final int DRINK_DURATION_TICKS = 24;
	private static final String TAG_FILLED = "Filled";

	public TeacupItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		BlockState clickedState = context.getLevel().getBlockState(context.getClickedPos());
		if (clickedState.is(TeaSetFeature.PLASTIC_TABLE_RED)
				|| clickedState.is(TeaSetFeature.TEA_TRAY)
				|| clickedState.is(TeaSetFeature.TEA_CART)) {
			return InteractionResult.PASS;
		}
		if (isFilled(context.getItemInHand())) {
			Player player = context.getPlayer();
			if (player != null && player.isShiftKeyDown()) {
				return super.useOn(context);
			}
			return InteractionResult.PASS;
		}
		return super.useOn(context);
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack cupStack = player.getItemInHand(hand);
		if (isFilled(cupStack)) {
			return ItemUtils.startUsingInstantly(level, player, hand);
		}
		return super.use(level, player, hand);
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack cupStack = player.getItemInHand(hand);
		if (isFilled(cupStack)) {
			return ItemUtils.startUsingInstantly(level, player, hand);
		}
		return super.use(level, player, hand);
	}
	*///?}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return isFilled(stack) ? DRINK_DURATION_TICKS : 0;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return isFilled(stack) ? ItemUseAnimation.DRINK : ItemUseAnimation.NONE;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
		if (!isFilled(stack)) {
			return stack;
		}

		if (livingEntity instanceof Player player) {
			if (!level.isClientSide()) {
				TeaEffects.drinkCup(level, player);
			}
			ItemStack emptyCup = new ItemStack(TeaSetFeature.TEACUP);
			return ItemUtils.createFilledResult(stack, player, emptyCup);
		}

		return stack;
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
		if (isFilled(stack)) {
			tooltip.accept(Component.translatable("tooltip.vnmod.teacup.filled"));
		} else {
			tooltip.accept(Component.translatable("tooltip.vnmod.teacup.empty"));
		}
	}

	public static ItemStack createFilledCup() {
		ItemStack stack = new ItemStack(TeaSetFeature.TEACUP);
		setFilled(stack, true);
		return stack;
	}

	public static boolean isFilled(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && ModRegistry.getBool(data.copyTag(), TAG_FILLED, false);
	}

	public static void setFilled(ItemStack stack, boolean filled) {
		if (!filled) {
			stack.remove(DataComponents.CUSTOM_DATA);
		} else {
			CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_FILLED, true));
		}
	}
}
