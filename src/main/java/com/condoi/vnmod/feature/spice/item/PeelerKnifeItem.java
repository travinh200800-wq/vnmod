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
 * Dao Hai Lưỡi / Dao Bào (Vietnamese Twin-Blade Mango Peeler & Shredder):
 * 1) Hold Peeler + Green/Ripe Mango -> Right-Click to peel (Xoài Đã Gọt)
 * 2) Hold any Knife/Peeler + Peeled Mango -> Right-Click to slice into 4 pieces (Miếng Xoài)
 * 3) Hold Peeler + Mango Slice -> Right-Click to shred into julienne strips (Xoài Bào Sợi)
 */
public class PeelerKnifeItem extends Item {
	public PeelerKnifeItem(Properties properties) {
		super(properties);
	}

	public static boolean tryDualWieldPeelOrSlice(Level level, Player player, InteractionHand hand, boolean allowPeel, boolean allowSlice) {
		return tryDualWieldPeelSliceOrShred(level, player, hand, allowPeel, allowSlice, false);
	}

	public static boolean tryDualWieldPeelSliceOrShred(
			Level level,
			Player player,
			InteractionHand hand,
			boolean allowPeel,
			boolean allowSlice,
			boolean allowShred
	) {
		InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		ItemStack other = player.getItemInHand(otherHand);
		ItemStack out = ItemStack.EMPTY;
		float pitch = 1.35f;

		if (allowPeel) {
			if (other.is(SpiceFeature.GREEN_MANGO)) out = new ItemStack(SpiceFeature.PEELED_GREEN_MANGO, 1);
			else if (other.is(SpiceFeature.RIPE_MANGO)) out = new ItemStack(SpiceFeature.PEELED_RIPE_MANGO, 1);
		}
		if (out.isEmpty() && allowSlice) {
			if (other.is(SpiceFeature.PEELED_GREEN_MANGO)) out = new ItemStack(SpiceFeature.SLICED_GREEN_MANGO, 4);
			else if (other.is(SpiceFeature.PEELED_RIPE_MANGO)) out = new ItemStack(SpiceFeature.SLICED_RIPE_MANGO, 4);
		}
		if (out.isEmpty() && allowShred) {
			if (other.is(SpiceFeature.SLICED_GREEN_MANGO)) {
				out = new ItemStack(SpiceFeature.SHREDDED_GREEN_MANGO, 1);
				pitch = 1.55f;
			} else if (other.is(SpiceFeature.SLICED_RIPE_MANGO)) {
				out = new ItemStack(SpiceFeature.SHREDDED_RIPE_MANGO, 1);
				pitch = 1.55f;
			}
		}
		if (out.isEmpty()) return false;

		if (!level.isClientSide()) {
			if (!ModRegistry.isCreative(player)) {
				other.shrink(1);
			}
			ModRegistry.giveItem(player, out);
			level.playSound(null, player.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.7f, pitch);
		}
		return true;
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (tryDualWieldPeelSliceOrShred(level, player, hand, true, true, true)) {
			return InteractionResult.SUCCESS;
		}
		return super.use(level, player, hand);
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (tryDualWieldPeelSliceOrShred(level, player, hand, true, true, true)) {
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
		return super.use(level, player, hand);
	}
	*///?}
}
