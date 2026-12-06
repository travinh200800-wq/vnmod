package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Dĩa Cơm Tấm Sườn Bì Chả: hearty Vietnamese signature dish returning the clean Plastic Plate when eaten!
 */
public class ComTamPlateItem extends Item {
	public ComTamPlateItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		ItemStack remaining = super.finishUsingItem(stack, level, entity);
		if (!level.isClientSide() && entity instanceof Player player && !ModRegistry.isCreative(player)) {
			if (remaining.isEmpty()) {
				return new ItemStack(SpiceFeature.PLASTIC_PLATE_ITEM);
			}
			ModRegistry.giveItem(player, new ItemStack(SpiceFeature.PLASTIC_PLATE_ITEM));
		}
		return remaining;
	}
}
