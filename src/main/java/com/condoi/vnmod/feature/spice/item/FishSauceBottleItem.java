package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.VnModDurabilityUtil;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}

/**
 * Chai Nuoc Mam 3D (dat duoc ra the gioi!): mac dinh 64 luot dung,
 * dung thanh do ben chuan (max_damage) de nguoi choi de dang custom.
 */
public class FishSauceBottleItem extends BlockItem {
	public static final int DEFAULT_MAX_USES = 64;

	public FishSauceBottleItem(Block block, Properties properties) {
		super(block, properties.durability(DEFAULT_MAX_USES));
	}

	public static int getMaxUses(ItemStack stack) {
		return VnModDurabilityUtil.getMaxUses(stack, DEFAULT_MAX_USES);
	}

	public static int getRemainingUses(ItemStack stack) {
		return VnModDurabilityUtil.getRemainingUses(stack, DEFAULT_MAX_USES);
	}

	public static boolean consumeUse(ItemStack stack, int amount) {
		int max = getMaxUses(stack);
		int next = Math.max(0, getRemainingUses(stack) - amount);
		VnModDurabilityUtil.syncDurability(stack, next, max);
		return next <= 0;
	}

	public static ItemStack createEmptyBottle() {
		return new ItemStack(Items.GLASS_BOTTLE);
	}

	//? if >=1.21.5 {
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("tooltip.vnmod.fish_sauce_bottle.uses", getRemainingUses(stack), getMaxUses(stack))
				.withStyle(ChatFormatting.GOLD));
	}
	//?} else {
	/*@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("tooltip.vnmod.fish_sauce_bottle.uses", getRemainingUses(stack), getMaxUses(stack))
				.withStyle(ChatFormatting.GOLD));
	}
	*///?}
}
