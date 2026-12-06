package com.condoi.vnmod.feature.teaset.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaEffects;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * Glass cup item (Ly Thủy Tinh) supporting ice, filtered water, sugar water, iced tea, and sweet iced tea.
 * Stores state in {@link DataComponents#BLOCK_STATE} so held/inventory models & placement sync cleanly.
 */
public class GlassCupItem extends BlockItem {
	private static final int DRINK_DURATION_TICKS = 22;

	public GlassCupItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		BlockState clickedState = context.getLevel().getBlockState(context.getClickedPos());
		Player player = context.getPlayer();
		// Shift + Right-Click ALWAYS places the cup (including Soy Milk & Tea on red plastic tables!)
		if (player != null && player.isShiftKeyDown()) {
			return super.useOn(context);
		}
		if (clickedState.is(TeaSetFeature.WATER_JUG_20L)
				|| clickedState.is(TeaSetFeature.PLATE)
				|| clickedState.is(TeaSetFeature.TEA_TRAY)
				|| clickedState.is(TeaSetFeature.TEA_CART)
				|| clickedState.is(SpiceFeature.COOKING_POT)
				|| clickedState.is(SpiceFeature.GLASS_JAR)) {
			return InteractionResult.PASS;
		}
		// Placing directly on red plastic table works even without Shift!
		if (clickedState.is(TeaSetFeature.PLASTIC_TABLE_RED)) {
			return super.useOn(context);
		}
		if (isDrinkable(context.getItemInHand())) {
			return InteractionResult.PASS;
		}
		return super.useOn(context);
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack cupStack = player.getItemInHand(hand);
		if (isDrinkable(cupStack)) {
			return ItemUtils.startUsingInstantly(level, player, hand);
		}
		return super.use(level, player, hand);
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack cupStack = player.getItemInHand(hand);
		if (isDrinkable(cupStack)) {
			return ItemUtils.startUsingInstantly(level, player, hand);
		}
		return super.use(level, player, hand);
	}
	*///?}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return isDrinkable(stack) ? DRINK_DURATION_TICKS : 0;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return isDrinkable(stack) ? ItemUseAnimation.DRINK : ItemUseAnimation.NONE;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
		if (!isDrinkable(stack)) {
			return stack;
		}

		GlassLiquid liquid = getLiquid(stack);
		int iceUses = getIceUses(stack);
		if (livingEntity instanceof Player player) {
			if (!level.isClientSide()) {
				drinkEffects(level, player, iceUses > 0, liquid);
			}
			return ItemUtils.createFilledResult(stack, player, createAfterDrink(stack));
		}
		return stack;
	}

	public static void drinkEffects(Level level, Player player, boolean hasIce, GlassLiquid liquid) {
		switch (liquid) {
			case WATER, SUGAR -> TeaEffects.drinkFilteredWater(level, player);
			case TEA -> TeaEffects.drinkIcedTea(level, player, hasIce);
			case SWEET_TEA -> TeaEffects.drinkSweetTea(level, player, hasIce);
			case HOT_SOY_MILK -> {
				player.getFoodData().eat(5, 0.6f);
				player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
			}
			case COLD_SOY_MILK -> {
				player.getFoodData().eat(5, 0.6f);
				player.addEffect(new MobEffectInstance(MobEffects.SPEED, 240, 0));
			}
			case NONE -> {
			}
		}
	}

	@Override
	public Component getName(ItemStack stack) {
		boolean ice = hasIce(stack);
		GlassLiquid liquid = getLiquid(stack);
		return switch (liquid) {
			case TEA -> Component.translatable(ice ? "item.vnmod.glass_cup.iced_tea" : "item.vnmod.glass_cup.tea");
			case SWEET_TEA -> Component.translatable(ice ? "item.vnmod.glass_cup.iced_sweet_tea" : "item.vnmod.glass_cup.sweet_tea");
			case SUGAR -> Component.translatable(ice ? "item.vnmod.glass_cup.iced_sugar" : "item.vnmod.glass_cup.sugar");
			case WATER -> Component.translatable(ice ? "item.vnmod.glass_cup.iced_water" : "item.vnmod.glass_cup.water");
			case HOT_SOY_MILK -> Component.translatable("item.vnmod.hot_soy_milk_cup");
			case COLD_SOY_MILK -> Component.translatable("item.vnmod.cold_soy_milk_cup");
			case NONE -> Component.translatable(ice ? "item.vnmod.glass_cup.ice_only" : "block.vnmod.glass_cup");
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

	private static void addTooltipLines(ItemStack stack, Consumer<Component> tooltip) {
		int iceUses = getIceUses(stack);
		if (iceUses > 0) {
			tooltip.accept(Component.translatable("tooltip.vnmod.glass_cup.ice_uses", iceUses, GlassCupBlock.MAX_ICE_USES));
		}
		tooltip.accept(Component.translatable("tooltip.vnmod.glass_cup.guide"));
	}

	public static int getIceUses(ItemStack stack) {
		BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
		if (props == null) {
			return 0;
		}
		Integer iceUses = props.get(GlassCupBlock.ICE_USES);
		return iceUses != null ? Math.clamp(iceUses, 0, GlassCupBlock.MAX_ICE_USES) : 0;
	}

	public static boolean hasIce(ItemStack stack) {
		return getIceUses(stack) > 0;
	}

	public static int afterDrinkIceUses(int iceUses) {
		return Math.max(0, iceUses - 1);
	}

	public static ItemStack createAfterDrink(ItemStack stack) {
		int nextIce = afterDrinkIceUses(getIceUses(stack));
		return createStack(nextIce, GlassLiquid.NONE);
	}

	public static GlassLiquid getLiquid(ItemStack stack) {
		BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
		if (props == null) {
			return GlassLiquid.NONE;
		}
		GlassLiquid liquid = props.get(GlassCupBlock.LIQUID);
		return liquid != null ? liquid : GlassLiquid.NONE;
	}

	public static boolean isDrinkable(ItemStack stack) {
		GlassLiquid liquid = getLiquid(stack);
		return liquid == GlassLiquid.WATER
				|| liquid == GlassLiquid.SUGAR
				|| liquid == GlassLiquid.TEA
				|| liquid == GlassLiquid.SWEET_TEA
				|| liquid == GlassLiquid.HOT_SOY_MILK
				|| liquid == GlassLiquid.COLD_SOY_MILK;
	}

	public static BlockState toBlockState(ItemStack stack) {
		return TeaSetFeature.GLASS_CUP.defaultBlockState()
				.setValue(GlassCupBlock.ICE_USES, getIceUses(stack))
				.setValue(GlassCupBlock.LIQUID, getLiquid(stack));
	}

	public static ItemStack createStack(boolean hasIce, GlassLiquid liquid) {
		return createStack(hasIce ? GlassCupBlock.MAX_ICE_USES : 0, liquid);
	}

	public static ItemStack createStack(int iceUses, GlassLiquid liquid) {
		int clampedIce = Math.clamp(iceUses, 0, GlassCupBlock.MAX_ICE_USES);
		ItemStack stack = new ItemStack(TeaSetFeature.GLASS_CUP);
		if (clampedIce > 0 || liquid != GlassLiquid.NONE) {
			BlockItemStateProperties props = BlockItemStateProperties.EMPTY
					.with(GlassCupBlock.ICE_USES, clampedIce)
					.with(GlassCupBlock.LIQUID, liquid);
			stack.set(DataComponents.BLOCK_STATE, props);
		}
		return stack;
	}
}
