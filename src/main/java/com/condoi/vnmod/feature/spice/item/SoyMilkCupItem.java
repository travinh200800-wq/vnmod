package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}

/**
 * Ly Sữa Đậu Nành Nóng (hồi máu nhẹ, ấm bụng) & Ly Sữa Đậu Nành Lạnh (tăng tốc nhẹ, giải nhiệt).
 * Uống xong tự trả lại Ly Thủy Tinh rỗng (vnmod:glass_cup)!
 */
public class SoyMilkCupItem extends Item {
	private final boolean hot;

	public SoyMilkCupItem(Properties properties, boolean hot) {
		super(properties.stacksTo(16));
		this.hot = hot;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return 24;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.DRINK;
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return ItemUtils.startUsingInstantly(level, player, hand);
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		return ItemUtils.startUsingInstantly(level, player, hand);
	}
	*///?}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide() && entity instanceof Player player) {
			player.getFoodData().eat(5, 0.6f);
			if (hot) {
				player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
			} else {
				player.addEffect(new MobEffectInstance(MobEffects.SPEED, 240, 0));
			}
			if (!ModRegistry.isCreative(player)) {
				stack.shrink(1);
				ItemStack emptyCup = new ItemStack(TeaSetFeature.GLASS_CUP);
				if (stack.isEmpty()) {
					return emptyCup;
				}
				ModRegistry.giveItem(player, emptyCup);
			}
		}
		return stack;
	}

	//? if >=1.21.5 {
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable(hot ? "tooltip.vnmod.hot_soy_milk_cup" : "tooltip.vnmod.cold_soy_milk_cup")
				.withStyle(hot ? ChatFormatting.GOLD : ChatFormatting.AQUA));
	}
	//?} else {
	/*@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable(hot ? "tooltip.vnmod.hot_soy_milk_cup" : "tooltip.vnmod.cold_soy_milk_cup")
				.withStyle(hot ? ChatFormatting.GOLD : ChatFormatting.AQUA));
	}
	*///?}
}
