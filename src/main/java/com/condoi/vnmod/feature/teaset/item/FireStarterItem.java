package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.TeaCartBlock;
import com.condoi.vnmod.feature.tobacco.block.BambooPipeBlock;
//? if fabric {
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * Shared fire-starter item for Matchbox (20 uses) and Gas Lighter (64 uses).
 * Ignites campfires, candles, TNT, tea cart charcoal stoves, cigarettes, and bamboo pipes.
 */
public class FireStarterItem extends FlintAndSteelItem {
	private final String guideKey;

	public FireStarterItem(Properties properties, String guideKey) {
		super(properties);
		this.guideKey = guideKey;
	}

	//? if fabric {
	@Override
	public boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
		return false;
	}
	//?}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		Player player = context.getPlayer();

		if (state.getBlock() instanceof BambooPipeBlock) {
			return InteractionResult.PASS;
		}

		if (state.getBlock() instanceof TeaCartBlock && !state.getValue(TeaCartBlock.LIT)) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(TeaCartBlock.LIT, true), Block.UPDATE_ALL);
				if (player != null) {
					ModRegistry.hurtAndBreak(context.getItemInHand(), 1, player, context.getHand());
				}
				level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.85f, 1.15f);
			}
			return InteractionResult.SUCCESS;
		}

		if (state.getBlock() instanceof TntBlock) {
			if (!level.isClientSide()) {
				//? if >=26.3 {
				TntBlock.prime(level, pos, player, context.getItemInHand());
				//?} else if >=1.21.5 {
				/*TntBlock.prime(level, pos);
				*///?} else {
				/*TntBlock.explode(level, pos);
				*///?}
				level.removeBlock(pos, false);
				if (player != null) {
					ModRegistry.hurtAndBreak(context.getItemInHand(), 1, player, context.getHand());
				}
			}
			return InteractionResult.SUCCESS;
		}

		return super.useOn(context);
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
		int max = stack.getMaxDamage();
		int remaining = Math.max(0, max - stack.getDamageValue());
		tooltip.accept(Component.translatable("tooltip.vnmod.lighter.uses", remaining, max));
		tooltip.accept(Component.translatable(guideKey));
	}

	public static boolean isFireStarter(ItemStack stack) {
		return stack.is(TeaSetFeature.GAS_LIGHTER)
				|| stack.is(TeaSetFeature.MATCHBOX)
				|| stack.is(Items.FLINT_AND_STEEL);
	}

	public static boolean hasFireStarter(Player player) {
		if (ModRegistry.isCreative(player)) {
			return true;
		}
		if (isFireStarter(player.getOffhandItem()) || isFireStarter(player.getMainHandItem())) {
			return true;
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (isFireStarter(player.getInventory().getItem(i))) {
				return true;
			}
		}
		return false;
	}

	public static boolean consumeFireStarterCharge(Player player) {
		if (ModRegistry.isCreative(player)) {
			return true;
		}
		ItemStack target = findPreferredFireStarter(player);
		if (target.isEmpty()) {
			return false;
		}
		if (player instanceof ServerPlayer serverPlayer && serverPlayer.level() instanceof ServerLevel serverLevel) {
			target.hurtAndBreak(1, serverLevel, serverPlayer, item -> {
			});
		}
		return true;
	}

	private static ItemStack findPreferredFireStarter(Player player) {
		ItemStack offhand = player.getOffhandItem();
		if (isFireStarter(offhand)) {
			return offhand;
		}
		ItemStack lighter = findItemInInventory(player, TeaSetFeature.GAS_LIGHTER);
		if (!lighter.isEmpty()) {
			return lighter;
		}
		ItemStack matchbox = findItemInInventory(player, TeaSetFeature.MATCHBOX);
		if (!matchbox.isEmpty()) {
			return matchbox;
		}
		return findItemInInventory(player, Items.FLINT_AND_STEEL);
	}

	private static ItemStack findItemInInventory(Player player, Item item) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack slotStack = player.getInventory().getItem(i);
			if (slotStack.is(item)) {
				return slotStack;
			}
		}
		return ItemStack.EMPTY;
	}
}
