package com.condoi.vnmod.feature.tobacco.item;

import com.condoi.vnmod.core.ModRegistry;
//? if fabric {
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
//?}
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Cigarette pack holding 20 cigarettes (represented as 20 durability).
 * Right-clicking draws 1 cigarette and consumes 1 durability. Cannot be enchanted.
 */
public class CigarettePackItem extends Item {
	public static final int CAPACITY = 20;
	private static final int DRAW_COOLDOWN_TICKS = 10;

	private final Supplier<Item> cigaretteSupplier;

	public CigarettePackItem(Properties properties, Supplier<Item> cigaretteSupplier) {
		super(properties);
		this.cigaretteSupplier = cigaretteSupplier;
	}

	public Item getCigaretteItem() {
		return cigaretteSupplier.get();
	}

	//? if fabric {
	@Override
	public boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
		return false;
	}
	//?}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return handleUse(level, player, hand);
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		return ModRegistry.toUseResult(player.getItemInHand(hand), handleUse(level, player, hand));
	}
	*///?}

	private InteractionResult handleUse(Level level, Player player, InteractionHand hand) {
		ItemStack packStack = player.getItemInHand(hand);

		if (!level.isClientSide()) {
			ItemStack drawnCigarette = new ItemStack(cigaretteSupplier.get());
			ModRegistry.giveItem(player, drawnCigarette);

			level.playSound(
					null,
					player.getX(),
					player.getY(),
					player.getZ(),
					SoundEvents.BUNDLE_REMOVE_ONE,
					SoundSource.PLAYERS,
					0.9f,
					1.0f + level.getRandom().nextFloat() * 0.15f
			);

			ModRegistry.hurtAndBreak(packStack, 1, player, hand);
			ModRegistry.addCooldown(player, packStack, DRAW_COOLDOWN_TICKS);
		}

		return InteractionResult.SUCCESS;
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
		int max = stack.getMaxDamage();
		int remaining = Math.max(0, max - stack.getDamageValue());
		tooltip.accept(Component.translatable("tooltip.vnmod.pack.remaining", remaining, max));
		tooltip.accept(Component.translatable("tooltip.vnmod.pack.use"));
	}
}
