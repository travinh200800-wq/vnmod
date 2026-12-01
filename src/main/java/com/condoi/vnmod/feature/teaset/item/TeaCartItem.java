package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/**
 * Item form of the sidewalk tea cart, preserving its 27-slot Shulker-style storage inventory in tooltips
 * and preventing nesting inside other Shulker/container items.
 */
public class TeaCartItem extends BlockItem {
	public TeaCartItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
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
		ItemContainerContents contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		long occupiedSlots = com.condoi.vnmod.core.ModRegistry.nonEmptyItems(contents).count();
		if (occupiedSlots > 0) {
			tooltip.accept(Component.translatable("tooltip.vnmod.tea_cart.stored",
					occupiedSlots, TeaCartBlockEntity.CHEST_SLOTS));
		}
		tooltip.accept(Component.translatable("tooltip.vnmod.tea_cart.guide"));
	}
}
