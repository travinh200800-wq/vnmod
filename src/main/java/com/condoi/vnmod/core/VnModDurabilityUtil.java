package com.condoi.vnmod.core;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/**
 * Helper dung chung cho tat ca item co gioi han luot dung trong VNMOD.
 * Dung thuoc tinh do ben chuan cua Minecraft (DataComponents.MAX_DAMAGE / DAMAGE)
 * de nguoi choi va datapack co the tu custom max_damage de dang thay vi bi code cung!
 */
public final class VnModDurabilityUtil {
	private VnModDurabilityUtil() {}

	/**
	 * Lay so luot dung toi da: uu tien minecraft:max_damage neu nguoi choi da custom,
	 * neu khong se dung defaultMax.
	 */
	public static int getMaxUses(ItemStack stack, int defaultMax) {
		Integer customMax = stack.get(DataComponents.MAX_DAMAGE);
		if (customMax != null && customMax > 0) {
			return customMax;
		}
		return Math.max(1, defaultMax);
	}

	/**
	 * Lay so luot dung con lai tu thanh do ben (damage).
	 */
	public static int getRemainingUses(ItemStack stack, int defaultMax) {
		int max = getMaxUses(stack, defaultMax);
		int dmg = stack.getDamageValue();
		return Math.max(0, max - dmg);
	}

	/**
	 * Dong bo so luot dung con lai len thanh do ben chuan cua Minecraft.
	 * Neu max_damage chua duoc set (hoac khong dung), se set max_damage = maxUses.
	 */
	public static void syncDurability(ItemStack stack, int remainingUses, int defaultMax) {
		int max = getMaxUses(stack, defaultMax);
		int clamped = Math.max(0, Math.min(max, remainingUses));
		if (stack.get(DataComponents.MAX_DAMAGE) == null) {
			stack.set(DataComponents.MAX_DAMAGE, max);
		}
		stack.setDamageValue(max - clamped);
	}

	/**
	 * Xoa thanh do ben (khi item rong nhu hu thuy tinh rong).
	 */
	public static void clearDurability(ItemStack stack) {
		stack.remove(DataComponents.DAMAGE);
		stack.remove(DataComponents.MAX_DAMAGE);
	}
}
