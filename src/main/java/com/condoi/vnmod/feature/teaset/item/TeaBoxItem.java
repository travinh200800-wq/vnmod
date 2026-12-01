package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.feature.teaset.blockentity.TeaBoxBlockEntity;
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
 * Item form of the Shulker-like tin tea box, displaying stored dried tea leaves in its tooltip.
 */
public class TeaBoxItem extends BlockItem {
	public TeaBoxItem(Block block, Properties properties) {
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
		int total = com.condoi.vnmod.core.ModRegistry.nonEmptyItems(contents).mapToInt(ItemStack::getCount).sum();
		tooltip.accept(Component.translatable("tooltip.vnmod.tea_box.stored", total, TeaBoxBlockEntity.MAX_CAPACITY));
		tooltip.accept(Component.translatable("tooltip.vnmod.tea_box.guide"));
	}
}
