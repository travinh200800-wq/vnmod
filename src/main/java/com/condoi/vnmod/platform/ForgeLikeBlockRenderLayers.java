//? if forgelike && >=26.1 {
/*package com.condoi.vnmod.platform;

public final class ForgeLikeBlockRenderLayers {
	private ForgeLikeBlockRenderLayers() {
	}

	public static void register() {
	}
}
*///?} else if forgelike && >=1.21.6 && <26.1 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;

public final class ForgeLikeBlockRenderLayers {
	private ForgeLikeBlockRenderLayers() {
	}

	@SuppressWarnings("deprecation")
	public static void register() {
		Block[] translucent = {
				TeaSetFeature.GLASS_CUP,
				TeaSetFeature.WATER_JUG_20L,
				TeaSetFeature.TEA_CART,
				SpiceFeature.COOKING_POT,
				SpiceFeature.GLASS_JAR,
				SpiceFeature.SQUEEZE_BOTTLE,
				SpiceFeature.GRINDING_MILL
		};
		for (Block b : translucent) {
			if (b != null) {
				ItemBlockRenderTypes.setRenderLayer(b, ChunkSectionLayer.TRANSLUCENT);
			}
		}

		Block[] cutout = {
				TeaSetFeature.TEA_BUSH,
				TeaSetFeature.DRYING_TRAY,
				TobaccoFeature.TOBACCO_CROP,
				TobaccoFeature.RUSTIC_TOBACCO_CROP,
				SpiceFeature.CHILI_CROP,
				SpiceFeature.CUCUMBER_CROP,
				SpiceFeature.TOMATO_CROP,
				SpiceFeature.SHALLOT_CROP,
				SpiceFeature.GARLIC_CROP,
				SpiceFeature.GINGER_CROP,
				SpiceFeature.LEMONGRASS_CROP,
				SpiceFeature.GALANGAL_CROP,
				SpiceFeature.TURMERIC_CROP,
				SpiceFeature.CHIVES_CROP,
				SpiceFeature.LIME_TREE,
				SpiceFeature.MANGO_LEAVES,
				SpiceFeature.DONG_LEAF_PLANT,
				SpiceFeature.BANANA_LEAVES,
				SpiceFeature.BANANA_SAPLING,
				SpiceFeature.BANANA_BUNCH,
				SpiceFeature.COCONUT_DOOR,
				SpiceFeature.COCONUT_TRAPDOOR,
				SpiceFeature.COCONUT_LEAVES,
				SpiceFeature.COCONUT_SAPLING,
				SpiceFeature.COCONUT_FRUIT,
				SpiceFeature.COCONUT_LEAF_DOOR,
				SpiceFeature.COCONUT_LEAF_TRAPDOOR,
				SpiceFeature.COCONUT_GRATER,
				SpiceFeature.COCONUT_MILK_PRESS,
				SpiceFeature.PANDAN_PLANT,
				SpiceFeature.BANH_TET_MAT,
				SpiceFeature.BANH_TET_POT,
				SpiceFeature.BANH_TET_BLOCK,
				SpiceFeature.BANH_CHUNG_MOLD,
				SpiceFeature.BANH_CHUNG_BLOCK,
				SpiceFeature.SMOKING_RACK,
				SpiceFeature.MANGO_SAPLING,
				SpiceFeature.MANGO_FRUIT,
				SpiceFeature.MANGO_DOOR,
				SpiceFeature.MANGO_TRAPDOOR,
				SpiceFeature.PEPPER_CROP,
				SpiceFeature.PINK_PEPPER_CROP,
				SpiceFeature.YELLOW_SWEET_POTATO_CROP,
				SpiceFeature.PURPLE_SWEET_POTATO_CROP,
				SpiceFeature.WHITE_SWEET_POTATO_CROP,
				SpiceFeature.HONEY_SWEET_POTATO_CROP,
				SpiceFeature.CORN_CROP,
				SpiceFeature.RICE_CROP,
				SpiceFeature.GLUTINOUS_RICE_CROP,
				SpiceFeature.SOYBEAN_CROP,
				SpiceFeature.PEANUT_CROP,
				SpiceFeature.MUNG_BEAN_CROP,
				SpiceFeature.BLACK_BEAN_CROP,
				SpiceFeature.RED_BEAN_CROP,
				SpiceFeature.WOOD_EAR_MUSHROOM_CROP,
				SpiceFeature.ARROWROOT_CROP,
				SpiceFeature.CHARCOAL_GRILL,
				SpiceFeature.STEAMER,
				SpiceFeature.RICE_PAPER_RACK,
				SpiceFeature.PLASTIC_PLATE,
				SpiceFeature.FIREWOOD_PILE,
				TeaSetFeature.PLASTIC_STOOL_RED,
				TeaSetFeature.PLASTIC_TABLE_RED
		};
		for (Block b : cutout) {
			if (b != null) {
				ItemBlockRenderTypes.setRenderLayer(b, ChunkSectionLayer.CUTOUT);
			}
		}
	}
}
*///?} else if forgelike && <1.21.6 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

public final class ForgeLikeBlockRenderLayers {
	private ForgeLikeBlockRenderLayers() {
	}

	@SuppressWarnings("deprecation")
	public static void register() {
		Block[] translucent = {
				TeaSetFeature.GLASS_CUP,
				TeaSetFeature.WATER_JUG_20L,
				TeaSetFeature.TEA_CART,
				SpiceFeature.COOKING_POT,
				SpiceFeature.GLASS_JAR,
				SpiceFeature.SQUEEZE_BOTTLE,
				SpiceFeature.GRINDING_MILL
		};
		for (Block b : translucent) {
			if (b != null) {
				ItemBlockRenderTypes.setRenderLayer(b, RenderType.translucent());
			}
		}

		Block[] cutout = {
				TeaSetFeature.TEA_BUSH,
				TeaSetFeature.DRYING_TRAY,
				TobaccoFeature.TOBACCO_CROP,
				TobaccoFeature.RUSTIC_TOBACCO_CROP,
				SpiceFeature.CHILI_CROP,
				SpiceFeature.CUCUMBER_CROP,
				SpiceFeature.TOMATO_CROP,
				SpiceFeature.SHALLOT_CROP,
				SpiceFeature.GARLIC_CROP,
				SpiceFeature.GINGER_CROP,
				SpiceFeature.LEMONGRASS_CROP,
				SpiceFeature.GALANGAL_CROP,
				SpiceFeature.TURMERIC_CROP,
				SpiceFeature.CHIVES_CROP,
				SpiceFeature.LIME_TREE,
				SpiceFeature.MANGO_LEAVES,
				SpiceFeature.DONG_LEAF_PLANT,
				SpiceFeature.BANANA_LEAVES,
				SpiceFeature.BANANA_SAPLING,
				SpiceFeature.BANANA_BUNCH,
				SpiceFeature.COCONUT_DOOR,
				SpiceFeature.COCONUT_TRAPDOOR,
				SpiceFeature.COCONUT_LEAVES,
				SpiceFeature.COCONUT_SAPLING,
				SpiceFeature.COCONUT_FRUIT,
				SpiceFeature.COCONUT_LEAF_DOOR,
				SpiceFeature.COCONUT_LEAF_TRAPDOOR,
				SpiceFeature.COCONUT_GRATER,
				SpiceFeature.COCONUT_MILK_PRESS,
				SpiceFeature.PANDAN_PLANT,
				SpiceFeature.BANH_TET_MAT,
				SpiceFeature.BANH_TET_POT,
				SpiceFeature.BANH_TET_BLOCK,
				SpiceFeature.BANH_CHUNG_MOLD,
				SpiceFeature.BANH_CHUNG_BLOCK,
				SpiceFeature.SMOKING_RACK,
				SpiceFeature.MANGO_SAPLING,
				SpiceFeature.MANGO_FRUIT,
				SpiceFeature.MANGO_DOOR,
				SpiceFeature.MANGO_TRAPDOOR,
				SpiceFeature.PEPPER_CROP,
				SpiceFeature.PINK_PEPPER_CROP,
				SpiceFeature.YELLOW_SWEET_POTATO_CROP,
				SpiceFeature.PURPLE_SWEET_POTATO_CROP,
				SpiceFeature.WHITE_SWEET_POTATO_CROP,
				SpiceFeature.HONEY_SWEET_POTATO_CROP,
				SpiceFeature.CORN_CROP,
				SpiceFeature.RICE_CROP,
				SpiceFeature.GLUTINOUS_RICE_CROP,
				SpiceFeature.SOYBEAN_CROP,
				SpiceFeature.PEANUT_CROP,
				SpiceFeature.MUNG_BEAN_CROP,
				SpiceFeature.BLACK_BEAN_CROP,
				SpiceFeature.RED_BEAN_CROP,
				SpiceFeature.FIREWOOD_PILE,
				TeaSetFeature.PLASTIC_STOOL_RED,
				TeaSetFeature.PLASTIC_TABLE_RED
		};
		for (Block b : cutout) {
			if (b != null) {
				ItemBlockRenderTypes.setRenderLayer(b, RenderType.cutout());
			}
		}
	}
}
*///?}
