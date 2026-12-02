package com.condoi.vnmod.feature.xiangqi;

import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.xiangqi.block.XiangqiBoardBlock;
import com.condoi.vnmod.feature.xiangqi.blockentity.XiangqiBoardBlockEntity;
import com.condoi.vnmod.feature.xiangqi.item.XiangqiBoardItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class XiangqiFeature implements ModFeature {
    public static final XiangqiFeature INSTANCE = new XiangqiFeature();

    public static Block XIANGQI_BOARD;
    public static BlockEntityType<XiangqiBoardBlockEntity> XIANGQI_BOARD_BE;

    private XiangqiFeature() {}

    @Override
    public String id() {
        return "xiangqi";
    }

    @Override
    public void register() {
        XIANGQI_BOARD = ModRegistry.registerBlock(
                "xiangqi_board",
                XiangqiBoardBlock::new,
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .strength(1.5f)
                        .sound(SoundType.WOOD)
                        .noOcclusion()
        );
        ModRegistry.registerCustomBlockItem(
                "xiangqi_board",
                props -> new XiangqiBoardItem(XIANGQI_BOARD, props.stacksTo(1))
        );
        XIANGQI_BOARD_BE = ModRegistry.registerBlockEntity(
                "xiangqi_board",
                XiangqiBoardBlockEntity::new,
                XIANGQI_BOARD
        );
    }

    @Override
    public void appendCreativeTabItems(CreativeModeTab.Output output) {
        output.accept(XIANGQI_BOARD);
    }
}