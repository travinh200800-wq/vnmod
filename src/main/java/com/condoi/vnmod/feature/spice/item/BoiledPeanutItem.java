package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Đậu Phộng Luộc (Boiled Peanut in Shell):
 * Right-click to crack open the boiled shell in your hands -> 2x Hạt Đậu Phộng Luộc ready to eat!
 */
public class BoiledPeanutItem extends Item {
	public BoiledPeanutItem(Properties properties) {
		super(properties);
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide()) {
			if (!ModRegistry.isCreative(player)) {
				stack.shrink(1);
			}
			ModRegistry.giveItem(player, new ItemStack(SpiceFeature.BOILED_PEANUT_KERNEL, 2));
			level.playSound(null, player.blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 0.55f, 1.55f);
		}
		return InteractionResult.SUCCESS;
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide()) {
			if (!ModRegistry.isCreative(player)) {
				stack.shrink(1);
			}
			ModRegistry.giveItem(player, new ItemStack(SpiceFeature.BOILED_PEANUT_KERNEL, 2));
			level.playSound(null, player.blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 0.55f, 1.55f);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
	*///?}
}
