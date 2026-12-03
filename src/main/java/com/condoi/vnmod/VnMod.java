package com.condoi.vnmod;

import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModLootModifiers;
import com.condoi.vnmod.core.VnModWorldgen;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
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

	public static final List<ModFeature> MAIN_FEATURES = List.of(
			TobaccoFeature.INSTANCE,
			TeaSetFeature.INSTANCE,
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

	public static CreativeModeTab mainCreativeTab;
	public static CreativeModeTab plantsCreativeTab;
	public static CreativeModeTab foodCreativeTab;
	public static CreativeModeTab kitchenwareCreativeTab;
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

		mainCreativeTab = ModRegistry.registerCreativeTab(
				ModRegistry.id("main"),
				ModRegistry.platform().createCreativeTabBuilder()
						.title(Component.translatable("itemGroup.vnmod.main"))
						.icon(() -> new ItemStack(TobaccoFeature.CIGARETTE))
						.displayItems((params, output) -> {
							for (ModFeature feature : MAIN_FEATURES) {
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

		foodCreativeTab = ModRegistry.registerCreativeTab(
				ModRegistry.id("food"),
				ModRegistry.platform().createCreativeTabBuilder()
						.title(Component.translatable("itemGroup.vnmod.food"))
						.icon(() -> new ItemStack(SpiceFeature.ROASTED_HONEY_SWEET_POTATO))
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
	}
}
