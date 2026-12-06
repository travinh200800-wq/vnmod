package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModDurabilityUtil;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.SqueezeBottleBlock;
import com.condoi.vnmod.feature.spice.block.SqueezeBottleBlock.BottleContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
//? if <1.21.4 {
/*import net.minecraft.world.item.component.CustomModelData;
*///?}
import net.minecraft.world.level.block.Block;

/**
 * Unified reusable Squeeze Bottle item (Chai Xịt / Chai Xịt Tương Ớt / future sauces).
 */
public class SqueezeBottleItem extends BlockItem {
	public static final String TAG_USES = "BottleUses";
	public static final int CHILI_SAUCE_MAX_USES = 32;

	public SqueezeBottleItem(Block block, Properties properties) {
		super(block, properties);
	}

	public static BottleContents getContents(ItemStack stack) {
		if (!stack.is(SpiceFeature.SQUEEZE_BOTTLE_ITEM)) {
			return BottleContents.EMPTY;
		}
		BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
		if (props == null) {
			return BottleContents.EMPTY;
		}
		BottleContents c = props.get(SqueezeBottleBlock.CONTENTS);
		return c != null ? c : BottleContents.EMPTY;
	}

	public static int getMaxUses(BottleContents contents) {
		return switch (contents) {
			case CHILI_SAUCE -> CHILI_SAUCE_MAX_USES;
			case EMPTY -> 0;
		};
	}

	public static int getEffectiveMaxUses(ItemStack stack, BottleContents contents) {
		int def = getMaxUses(contents);
		return def <= 0 ? 0 : VnModDurabilityUtil.getMaxUses(stack, def);
	}

	public static int getUses(ItemStack stack) {
		BottleContents contents = getContents(stack);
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

	public static void setState(ItemStack stack, BottleContents contents, int uses) {
		int max = getEffectiveMaxUses(stack, contents);
		int clamped = max > 0 ? Math.max(0, Math.min(max, uses)) : 0;
		if (contents == BottleContents.EMPTY || clamped <= 0) {
			stack.remove(DataComponents.BLOCK_STATE);
			stack.remove(DataComponents.CUSTOM_DATA);
			//? if <1.21.4 {
			/*stack.remove(DataComponents.CUSTOM_MODEL_DATA);
			*///?}
			return;
		}
		stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(SqueezeBottleBlock.CONTENTS, contents));
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_USES, clamped));
		//? if <1.21.4 {
		/*int cmd = contents == BottleContents.CHILI_SAUCE ? 1 : 0;
		stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(cmd));
		*///?}
	}

	public static ItemStack createChiliSauceBottle(int uses) {
		ItemStack stack = new ItemStack(SpiceFeature.SQUEEZE_BOTTLE_ITEM, 1);
		setState(stack, BottleContents.CHILI_SAUCE, uses);
		return stack;
	}

	public static void consumeUses(ItemStack stack, Player player, InteractionHand hand, int amount) {
		BottleContents contents = getContents(stack);
		int cur = getUses(stack);
		int next = cur - amount;
		if (stack.getCount() <= 1) {
			setState(stack, next <= 0 ? BottleContents.EMPTY : contents, next);
		} else {
			stack.shrink(1);
			ItemStack single = new ItemStack(SpiceFeature.SQUEEZE_BOTTLE_ITEM, 1);
			setState(single, next <= 0 ? BottleContents.EMPTY : contents, next);
			ModRegistry.giveItem(player, single);
		}
	}

	@Override
	public Component getName(ItemStack stack) {
		return switch (getContents(stack)) {
			case CHILI_SAUCE -> Component.translatable("item.vnmod.chili_sauce_bottle");
			case EMPTY -> Component.translatable("item.vnmod.squeeze_bottle");
		};
	}
}
