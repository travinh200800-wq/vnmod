package com.condoi.vnmod.feature.xiangqi.item;

import com.condoi.vnmod.feature.xiangqi.logic.XiangqiBoardState;
import com.condoi.vnmod.feature.xiangqi.logic.XiangqiPiece;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
 *///?}
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class XiangqiBoardItem extends BlockItem {
    public XiangqiBoardItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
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
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && customData.copyTag().contains("Board")) {
            CompoundTag tag = customData.copyTag();
            byte[] board = getBoardBytes(tag);
            int red = 0, black = 0;
            for (byte p : board) {
                if (XiangqiPiece.isRed(p)) red++;
                else if (XiangqiPiece.isBlack(p)) black++;
            }
            boolean redTurn = com.condoi.vnmod.core.ModRegistry.getBool(tag, "RedTurn", true);
            tooltip.accept(Component.literal("§cĐỏ: §f" + red + "/16 §8| §7Đen: §f" + black + "/16 §8| " + (redTurn ? "§cLượt Đỏ" : "§fLượt Đen")));
        } else {
            tooltip.accept(Component.literal("§aBàn cờ mới (32/32)"));
        }
    }

    public static byte[] getBoardBytes(CompoundTag tag) {
        //? if >=1.21.5 {
        return tag.getByteArray("Board").orElse(new byte[0]);
        //?} else {
        /*return tag.getByteArray("Board");
         *///?}
    }
}