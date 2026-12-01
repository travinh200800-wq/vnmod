package com.condoi.vnmod.feature.tobacco.item;

import com.condoi.vnmod.feature.tobacco.blockentity.TobaccoJarBlockEntity;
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
 * Item form of the Shulker-like ceramic tobacco jar (Hũ Thuốc Lào), displaying stored count in tooltips.
 */
public class TobaccoJarItem extends BlockItem {
	public TobaccoJarItem(Block block, Properties properties) {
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
		tooltip.accept(Component.translatable("tooltip.vnmod.tobacco_jar.stored", total, TobaccoJarBlockEntity.MAX_CAPACITY));
		tooltip.accept(Component.translatable("tooltip.vnmod.tobacco_jar.guide"));
	}
}
