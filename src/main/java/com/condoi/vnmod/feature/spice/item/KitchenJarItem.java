package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModDurabilityUtil;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
//? if <1.21.4 {
/*import net.minecraft.world.item.component.CustomModelData;
*///?}
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/**
 * Unified 3D Glass Jar item (Hũ Thủy Tinh / Hũ Dầu Ăn / Hũ Mỡ Hành):
 * Stores {@link JarContents} in {@link DataComponents#BLOCK_STATE} (same pattern as GlassCupItem)
 * and remaining uses in {@link DataComponents#CUSTOM_DATA}.
 */
public class KitchenJarItem extends BlockItem {
	public static final String TAG_USES = "JarUses";
	public static final int OIL_MAX_USES = 40;
	public static final int SCALLION_OIL_MAX_USES = 100;
	public static final int SHRIMP_PASTE_MAX_USES = 32;
	public static final int SOY_MILK_MAX_USES = 8;
	public static final int CHILI_SAUCE_MAX_USES = 32;
	public static final int CHILI_SALT_MAX_USES = 32;
	public static final int SHRIMP_CHILI_SALT_MAX_USES = 32;
	public static final int COCONUT_MILK_MAX_USES = 8;
	public static final int SCALLION_OIL_PER_PAN = 20;      // 5 pans = 100 uses (1 full jar)
	public static final int OIL_COST_PER_SCALLION_PAN = 4;  // 4/40 oil to fry scallion oil

	public KitchenJarItem(Block block, Properties properties) {
		super(block, properties);
	}

	public static JarContents getContents(ItemStack stack) {
		if (!stack.is(SpiceFeature.GLASS_JAR_ITEM)) {
			return JarContents.EMPTY;
		}
		BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
		if (props == null) {
			return JarContents.EMPTY;
		}
		JarContents c = props.get(KitchenJarBlock.CONTENTS);
		return c != null ? c : JarContents.EMPTY;
	}

	public static int getMaxUses(JarContents contents) {
		return switch (contents) {
			case OIL -> OIL_MAX_USES;
			case SCALLION_OIL -> SCALLION_OIL_MAX_USES;
			case SHRIMP_PASTE -> SHRIMP_PASTE_MAX_USES;
			case SOY_MILK -> SOY_MILK_MAX_USES;
			case CHILI_SAUCE -> CHILI_SAUCE_MAX_USES;
			case CHILI_SALT -> CHILI_SALT_MAX_USES;
			case SHRIMP_CHILI_SALT -> SHRIMP_CHILI_SALT_MAX_USES;
			case COCONUT_MILK -> COCONUT_MILK_MAX_USES;
			case EMPTY -> 0;
		};
	}

	public static int getEffectiveMaxUses(ItemStack stack, JarContents contents) {
		int def = getMaxUses(contents);
		return def <= 0 ? 0 : VnModDurabilityUtil.getMaxUses(stack, def);
	}

	public static int getUses(ItemStack stack) {
		JarContents contents = getContents(stack);
		int max = getEffectiveMaxUses(stack, contents);
		if (max <= 0) {
			return 0;
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return max;
		}
		return Math.max(0, Math.min(max, ModRegistry.getInt(data.copyTag(), TAG_USES, max)));
	}

	public static void setState(ItemStack stack, JarContents contents, int uses) {
		int max = getEffectiveMaxUses(stack, contents);
		int clamped = max > 0 ? Math.max(0, Math.min(max, uses)) : 0;
		if (contents == JarContents.EMPTY || clamped <= 0) {
			stack.remove(DataComponents.BLOCK_STATE);
			stack.remove(DataComponents.CUSTOM_DATA);
			//? if <1.21.4 {
			/*stack.remove(DataComponents.CUSTOM_MODEL_DATA);
			*///?}
			return;
		}
		stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(KitchenJarBlock.CONTENTS, contents));
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_USES, clamped));
		//? if <1.21.4 {
		/*int cmd = switch (contents) {
			case OIL -> 1;
			case SCALLION_OIL -> 2;
			case SHRIMP_PASTE -> 3;
			case SOY_MILK -> 4;
			case CHILI_SAUCE -> 5;
			case CHILI_SALT -> 6;
			case SHRIMP_CHILI_SALT -> 7;
			case COCONUT_MILK -> 8;
			default -> 0;
		};
		stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(cmd));
		*///?}
	}

	public static ItemStack createOilJar(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.GLASS_JAR_ITEM, 1);
		setState(stack, JarContents.OIL, uses);
		return stack;
	}

	public static ItemStack createScallionOilJar(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.GLASS_JAR_ITEM, 1);
		setState(stack, JarContents.SCALLION_OIL, uses);
		return stack;
	}

	/**
	 * Stack-safe consumption: if holding a stack of identical jars, splits 1 cleanly.
	 */
	public static ItemStack createShrimpPasteJar(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.GLASS_JAR_ITEM);
		setState(stack, JarContents.SHRIMP_PASTE, uses);
		return stack;
	}

	public static ItemStack createSoyMilkJar(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.GLASS_JAR_ITEM);
		setState(stack, JarContents.SOY_MILK, uses);
		return stack;
	}

	public static ItemStack createCoconutMilkJar(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.GLASS_JAR_ITEM);
		setState(stack, JarContents.COCONUT_MILK, uses);
		return stack;
	}

	public static ItemStack createChiliSauceJar(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.GLASS_JAR_ITEM);
		setState(stack, JarContents.CHILI_SAUCE, uses);
		return stack;
	}

	public static ItemStack createChiliSaltJar(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.GLASS_JAR_ITEM);
		setState(stack, JarContents.CHILI_SALT, uses);
		return stack;
	}

	public static ItemStack createShrimpChiliSaltJar(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.GLASS_JAR_ITEM);
		setState(stack, JarContents.SHRIMP_CHILI_SALT, uses);
		return stack;
	}

	public static void consumeUses(ItemStack stack, Player player, InteractionHand hand, int amount) {
		JarContents contents = getContents(stack);
		int cur = getUses(stack);
		int next = cur - amount;
		if (stack.getCount() <= 1) {
			setState(stack, next <= 0 ? JarContents.EMPTY : contents, next);
		} else {
			stack.shrink(1);
			ItemStack single = new ItemStack(SpiceFeature.GLASS_JAR_ITEM, 1);
			setState(single, next <= 0 ? JarContents.EMPTY : contents, next);
			ModRegistry.giveItem(player, single);
		}
	}

	@Override
	public Component getName(ItemStack stack) {
		return switch (getContents(stack)) {
			case OIL -> Component.translatable("item.vnmod.oil_jar");
			case SCALLION_OIL -> Component.translatable("item.vnmod.scallion_oil_jar");
			case SHRIMP_PASTE -> Component.translatable("item.vnmod.shrimp_paste_jar");
			case SOY_MILK -> Component.translatable("item.vnmod.soy_milk_jar");
			case CHILI_SAUCE -> Component.translatable("item.vnmod.chili_sauce_jar");
			case CHILI_SALT -> Component.translatable("item.vnmod.chili_salt_jar");
			case SHRIMP_CHILI_SALT -> Component.translatable("item.vnmod.shrimp_chili_salt_jar");
			case COCONUT_MILK -> Component.translatable("item.vnmod.coconut_milk_jar");
			case EMPTY -> Component.translatable("item.vnmod.glass_jar");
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

	private void addTooltipLines(ItemStack stack, Consumer<Component> tooltip) {
		JarContents contents = getContents(stack);
		if (contents == JarContents.OIL) {
			// lore removed
		} else if (contents == JarContents.SCALLION_OIL) {
			// lore removed
		} else if (contents == JarContents.SHRIMP_PASTE) {
			// lore removed
		} else if (contents == JarContents.SOY_MILK) {
			// lore removed
		}
	}
}
