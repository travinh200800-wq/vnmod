package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Unified Tofu item (Tàu Hủ & Đậu Hũ Chiên) on a single item ID (vnmod:tofu):
 * - Default (raw): Tàu Hủ (tofu_3d)
 * - Fried (CustomData "Fried": true): Đậu Hũ Chiên (fried_tofu_3d), restores extra hunger & saturation!
 */
public class TofuItem extends Item {
	public static final String TAG_FRIED = "Fried";

	public TofuItem(Properties properties) {
		super(properties);
	}

	public static boolean isFried(ItemStack stack) {
		if (!stack.is(SpiceFeature.TOFU)) {
			return false;
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return false;
		}
		return ModRegistry.getBool(data.copyTag(), TAG_FRIED, false);
	}

	public static ItemStack createRaw(int count) {
		return new ItemStack(SpiceFeature.TOFU, Math.max(1, count));
	}

	public static ItemStack createFried(int count) {
		ItemStack stack = new ItemStack(SpiceFeature.TOFU, Math.max(1, count));
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_FRIED, true));
		//? if >=1.21.4 {
		stack.set(DataComponents.CUSTOM_MODEL_DATA,
				new CustomModelData(List.of(), List.of(), List.of("fried"), List.of()));
		//?} else {
		/*stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
		*///?}
		return stack;
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable(isFried(stack) ? "item.vnmod.fried_tofu" : "item.vnmod.tofu");
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		boolean fried = isFried(stack);
		ItemStack result = super.finishUsingItem(stack, level, entity);
		if (fried && !level.isClientSide() && entity instanceof Player player) {
			player.getFoodData().eat(2, 0.2f);
		}
		return result;
	}
}
