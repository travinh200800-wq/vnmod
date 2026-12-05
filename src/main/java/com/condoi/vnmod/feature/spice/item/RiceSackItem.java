package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.RiceSackBlock;
import com.condoi.vnmod.feature.spice.block.RiceSackBlock.SackContent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
//? if <1.21.4 {
/*import net.minecraft.world.item.component.CustomModelData;
*///?}
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/**
 * Unified 3D Burlap Rice Sack item (Bao Đựng Gạo, max 128 units of Brown Rice or White Rice).
 */
public class RiceSackItem extends BlockItem {
	public static final String TAG_COUNT = "SackCount";
	public static final int MAX_CAPACITY = 128;

	public RiceSackItem(Block block, Properties properties) {
		super(block, properties);
	}

	public static SackContent getContent(ItemStack stack) {
		if (!stack.is(SpiceFeature.RICE_SACK_ITEM)) {
			return SackContent.EMPTY;
		}
		BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
		if (props == null) {
			return SackContent.EMPTY;
		}
		SackContent c = props.get(RiceSackBlock.CONTENT);
		return c != null ? c : SackContent.EMPTY;
	}

	public static int getCount(ItemStack stack) {
		if (getContent(stack) == SackContent.EMPTY) {
			return 0;
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return 0;
		}
		return Math.max(0, Math.min(MAX_CAPACITY, ModRegistry.getInt(data.copyTag(), TAG_COUNT, 0)));
	}

	public static ItemStack createWithRice(SackContent content, int count) {
		ItemStack stack = new ItemStack(SpiceFeature.RICE_SACK_ITEM, 1);
		int clamped = Math.max(0, Math.min(MAX_CAPACITY, count));
		if (content == SackContent.EMPTY || clamped <= 0) {
			return stack;
		}
		stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(RiceSackBlock.CONTENT, content));
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_COUNT, clamped));
		//? if <1.21.4 {
		/*stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(content == SackContent.BROWN_RICE ? 1 : 2));
		*///?}
		return stack;
	}

	@Override
	public Component getName(ItemStack stack) {
		return switch (getContent(stack)) {
			case BROWN_RICE -> Component.translatable("item.vnmod.rice_sack.brown");
			case WHITE_RICE -> Component.translatable("item.vnmod.rice_sack.white");
			case EMPTY -> Component.translatable("block.vnmod.rice_sack");
		};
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

	private void addTooltipLines(ItemStack stack, Consumer<Component> tooltip) {
		SackContent c = getContent(stack);
		if (c == SackContent.BROWN_RICE) {
			tooltip.accept(Component.translatable("tooltip.vnmod.rice_sack.brown", getCount(stack), MAX_CAPACITY));
		} else if (c == SackContent.WHITE_RICE) {
			tooltip.accept(Component.translatable("tooltip.vnmod.rice_sack.white", getCount(stack), MAX_CAPACITY));
		}
	}
}
