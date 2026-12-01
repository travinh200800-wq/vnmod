package com.condoi.vnmod.core;

import net.minecraft.world.item.CreativeModeTab;

/**
 * Contract for a self-contained Vietnam Mod feature module.
 * Each feature owns its registries, gameplay logic, loot hooks, and optional client hooks.
 */
public interface ModFeature {
	/**
	 * @return Unique short feature identifier for logging and diagnostics.
	 */
	String id();

	/**
	 * Registers blocks, items, entities, recipes, and server-side hooks for this feature.
	 */
	void register();

	/**
	 * Registers client-only renderers, particle handlers, or keybindings for this feature.
	 */
	default void registerClient() {
	}

	/**
	 * Appends this feature's items to the main Vietnam Mod creative mode tab.
	 */
	default void appendCreativeTabItems(CreativeModeTab.Output output) {
	}
}
