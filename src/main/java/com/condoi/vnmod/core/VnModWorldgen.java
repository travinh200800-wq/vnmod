package com.condoi.vnmod.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;

/**
 * Declares wild Vietnamese plant placed feature keys; Fabric injects dynamically via API,
 * while NeoForge & Forge inject via datapack biome_modifier JSONs.
 */
public final class VnModWorldgen {
	public static final ResourceKey<PlacedFeature> PATCH_WILD_TOBACCO = key("patch_wild_tobacco");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_RUSTIC_TOBACCO = key("patch_wild_rustic_tobacco");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_TEA_BUSH = key("patch_wild_tea_bush");

	public static final ResourceKey<PlacedFeature> PATCH_WILD_CHILI = key("patch_wild_chili");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_SHALLOT = key("patch_wild_shallot");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_GARLIC = key("patch_wild_garlic");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_GINGER = key("patch_wild_ginger");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_LEMONGRASS = key("patch_wild_lemongrass");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_GALANGAL = key("patch_wild_galangal");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_TURMERIC = key("patch_wild_turmeric");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_CHIVES = key("patch_wild_chives");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_LIME_TREE = key("patch_wild_lime_tree");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_PEPPER = key("patch_wild_pepper");
	public static final ResourceKey<PlacedFeature> PATCH_WILD_PINK_PEPPER = key("patch_wild_pink_pepper");

	public static final List<ResourceKey<PlacedFeature>> ALL_WILD_PLANT_PATCHES = List.of(
			PATCH_WILD_TOBACCO,
			PATCH_WILD_RUSTIC_TOBACCO,
			PATCH_WILD_TEA_BUSH,
			PATCH_WILD_CHILI,
			PATCH_WILD_SHALLOT,
			PATCH_WILD_GARLIC,
			PATCH_WILD_GINGER,
			PATCH_WILD_LEMONGRASS,
			PATCH_WILD_GALANGAL,
			PATCH_WILD_TURMERIC,
			PATCH_WILD_CHIVES,
			PATCH_WILD_LIME_TREE,
			PATCH_WILD_PEPPER,
			PATCH_WILD_PINK_PEPPER
	);

	private VnModWorldgen() {
	}

	private static ResourceKey<PlacedFeature> key(String id) {
		return ResourceKey.create(Registries.PLACED_FEATURE, ModRegistry.id(id));
	}

	public static void init() {
		ModRegistry.platform().initWorldgen();
	}
}
