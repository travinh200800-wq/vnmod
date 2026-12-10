package com.condoi.vnmod;

import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModLootModifiers;
import com.condoi.vnmod.core.VnModWorldgen;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.trader.TraderFeature;
import com.condoi.vnmod.feature.xiangqi.XiangqiFeature;
import com.condoi.vnmod.platform.VnModPlatform;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Loader-independent entrypoint for Vietnam Mod.
 */
public final class VnMod {
	public static final String MOD_ID = "vnmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final List<ModFeature> TEA_STALL_FEATURES = List.of(
			TeaSetFeature.INSTANCE,
			TobaccoFeature.INSTANCE,
			TraderFeature.INSTANCE,
			XiangqiFeature.INSTANCE
	);

	public static final List<ModFeature> FEATURES = List.of(
			TobaccoFeature.INSTANCE,
			TeaSetFeature.INSTANCE,
			TraderFeature.INSTANCE,
			XiangqiFeature.INSTANCE,
			SpiceFeature.INSTANCE
	);

	public static CreativeModeTab teaStallCreativeTab;
	public static CreativeModeTab plantsCreativeTab;
	public static CreativeModeTab preppedCreativeTab;
	public static CreativeModeTab foodCreativeTab;
	public static CreativeModeTab kitchenwareCreativeTab;
	public static CreativeModeTab buildingCreativeTab;
	private static boolean featuresInitialized = false;

	private VnMod() {
	}

	public static void init(VnModPlatform platform) {
		ModRegistry.setPlatform(platform);
		initFeatures();
		VnModLootModifiers.init();
		VnModWorldgen.init();
		platform.registerServerHooks();
	}

	public static void initFeatures() {
		if (featuresInitialized) {
			return;
		}
		featuresInitialized = true;
		LOGGER.info("Initializing Vietnam Mod ({}) on {} with {} feature(s)...",
				MOD_ID, ModRegistry.platform().loaderName(), FEATURES.size());

		for (ModFeature feature : FEATURES) {
			feature.register();
			LOGGER.info("Registered feature: {}", feature.id());
		}

		teaStallCreativeTab = ModRegistry.registerCreativeTab(
				ModRegistry.id("tea_stall"),
				ModRegistry.platform().createCreativeTabBuilder()
						.title(Component.translatable("itemGroup.vnmod.tea_stall"))
						.icon(() -> GlassCupItem.createStack(3, GlassLiquid.TEA))
						.displayItems((params, output) -> {
							for (ModFeature feature : TEA_STALL_FEATURES) {
								feature.appendCreativeTabItems(output);
							}
						})
						.build()
		);

		plantsCreativeTab = ModRegistry.registerCreativeTab(
				ModRegistry.id("plants"),
				ModRegistry.platform().createCreativeTabBuilder()
						.title(Component.translatable("itemGroup.vnmod.plants"))
						.icon(() -> new ItemStack(SpiceFeature.CHILI_PEPPER))
						.displayItems((params, output) -> SpiceFeature.INSTANCE.appendCreativeTabItems(output))
						.build()
		);

		preppedCreativeTab = ModRegistry.registerCreativeTab(
				ModRegistry.id("prepped"),
				ModRegistry.platform().createCreativeTabBuilder()
						.title(Component.translatable("itemGroup.vnmod.prepped"))
						.icon(() -> new ItemStack(SpiceFeature.RAW_EGG_MEATLOAF))
						.displayItems((params, output) -> SpiceFeature.INSTANCE.appendPreppedTabItems(output))
						.build()
		);

		foodCreativeTab = ModRegistry.registerCreativeTab(
				ModRegistry.id("food"),
				ModRegistry.platform().createCreativeTabBuilder()
						.title(Component.translatable("itemGroup.vnmod.food"))
						.icon(() -> new ItemStack(SpiceFeature.GRILLED_PORK_RIBS))
						.displayItems((params, output) -> SpiceFeature.INSTANCE.appendFoodTabItems(output))
						.build()
		);

		kitchenwareCreativeTab = ModRegistry.registerCreativeTab(
				ModRegistry.id("kitchenware"),
				ModRegistry.platform().createCreativeTabBuilder()
						.title(Component.translatable("itemGroup.vnmod.kitchenware"))
						.icon(() -> new ItemStack(SpiceFeature.COOKING_POT_ITEM))
						.displayItems((params, output) -> SpiceFeature.INSTANCE.appendKitchenwareTabItems(output))
						.build()
		);

		buildingCreativeTab = ModRegistry.registerCreativeTab(
				ModRegistry.id("building"),
				ModRegistry.platform().createCreativeTabBuilder()
						.title(Component.translatable("itemGroup.vnmod.building"))
						.icon(() -> new ItemStack(SpiceFeature.COCONUT_LEAF_BLOCK_ITEM))
						.displayItems((params, output) -> SpiceFeature.INSTANCE.appendBuildingTabItems(output))
						.build()
		);
	}
}
