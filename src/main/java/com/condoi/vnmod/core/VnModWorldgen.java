package com.condoi.vnmod.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Declares wild Vietnamese plant placed feature keys; Fabric injects dynamically via API,
 * while NeoForge & Forge inject via datapack biome_modifier JSONs.
 */
public final class VnModWorldgen {
	public static final ResourceKey<PlacedFeature> PATCH_WILD_TOBACCO =
			ResourceKey.create(Registries.PLACED_FEATURE, ModRegistry.id("patch_wild_tobacco"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_RUSTIC_TOBACCO =
			ResourceKey.create(Registries.PLACED_FEATURE, ModRegistry.id("patch_wild_rustic_tobacco"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_TEA_BUSH =
			ResourceKey.create(Registries.PLACED_FEATURE, ModRegistry.id("patch_wild_tea_bush"));

	private VnModWorldgen() {
	}

	public static void init() {
		ModRegistry.platform().initWorldgen();
	}
}
