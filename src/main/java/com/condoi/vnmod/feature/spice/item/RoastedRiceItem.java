package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import java.util.List;
import java.util.function.Consumer;

/**
 * Unified Roasted Rice item (Gạo Rang) with 3 states on 1 single item:
 * - 0 = COOLED (Gạo Rang Nguội — ready to pound into Thính Gạo!)
 * - 1 = HOT (Gạo Rang Nóng — cool on Drying Tray first!)
 * - 2 = BURNT (Gạo Rang Khét)
 */
public class RoastedRiceItem extends Item {
	public static final String TAG_STATE = "RoastState";
	public static final int STATE_COOLED = 0;
	public static final int STATE_HOT = 1;
	public static final int STATE_BURNT = 2;

	public RoastedRiceItem(Properties properties) {
		super(properties);
	}

	public static int getState(ItemStack stack) {
		if (!stack.is(SpiceFeature.ROASTED_RICE)) {
			return STATE_COOLED;
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return STATE_COOLED;
		}
		int s = ModRegistry.getInt(data.copyTag(), TAG_STATE, STATE_COOLED);
		return (s >= STATE_COOLED && s <= STATE_BURNT) ? s : STATE_COOLED;
	}

	public static boolean isCooled(ItemStack stack) {
		return stack.is(SpiceFeature.ROASTED_RICE) && getState(stack) == STATE_COOLED;
	}

	public static boolean isHot(ItemStack stack) {
		return stack.is(SpiceFeature.ROASTED_RICE) && getState(stack) == STATE_HOT;
	}

	public static boolean isBurnt(ItemStack stack) {
		return stack.is(SpiceFeature.ROASTED_RICE) && getState(stack) == STATE_BURNT;
	}

	public static ItemStack create(int state, int count) {
		ItemStack stack = new ItemStack(SpiceFeature.ROASTED_RICE, count);
		if (state == STATE_HOT || state == STATE_BURNT) {
			CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_STATE, state));
			//? if >=1.21.4 {
			String key = (state == STATE_HOT) ? "hot" : "burnt";
			stack.set(DataComponents.CUSTOM_MODEL_DATA,
					new CustomModelData(List.of(), List.of(), List.of(key), List.of()));
			//?} else {
			/*stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(state));
			*///?}
		}
		return stack;
	}

	public static ItemStack createCooled(int count) { return create(STATE_COOLED, count); }
	public static ItemStack createHot(int count)    { return create(STATE_HOT, count); }
	public static ItemStack createBurnt(int count)  { return create(STATE_BURNT, count); }

	@Override
	public Component getName(ItemStack stack) {
		return switch (getState(stack)) {
			case STATE_HOT -> Component.translatable("item.vnmod.roasted_rice.hot");
			case STATE_BURNT -> Component.translatable("item.vnmod.roasted_rice.burnt");
			default -> Component.translatable("item.vnmod.roasted_rice");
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
		addTooltip(stack, tooltip);
	}
	//?} else {
	/*@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			List<Component> tooltip,
			TooltipFlag flag
	) {
		addTooltip(stack, tooltip::add);
	}
	*///?}

	private static void addTooltip(ItemStack stack, Consumer<Component> tooltip) {
		int s = getState(stack);
		if (s == STATE_HOT) {
			tooltip.accept(Component.translatable("tooltip.vnmod.roasted_rice.hot"));
		} else if (s == STATE_COOLED) {
			tooltip.accept(Component.translatable("tooltip.vnmod.roasted_rice.cooled"));
		}
	}
}
