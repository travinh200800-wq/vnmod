package com.condoi.vnmod.core;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Central loot table modifier registry delegating actual loader hooks to {@link ModRegistry#platform()}.
 * Grass-breaking seed drops have been removed; only entity drops (e.g. pork ribs from pigs) remain active.
 */
public final class VnModLootModifiers {
	public record GrassDropRule(ItemLike drop, float chance) {
	}

	private static final List<GrassDropRule> PIG_DROP_RULES = new ArrayList<>();
	private static boolean initialized = false;

	private VnModLootModifiers() {
	}

	public static void addGrassDrop(ItemLike drop, float chance) {
		// Disabled: breaking grass no longer drops mod seeds/crops.
	}

	public static List<GrassDropRule> getGrassDropRules() {
		return List.of();
	}

	public static void addPigDrop(ItemLike drop, float chance) {
		PIG_DROP_RULES.add(new GrassDropRule(drop, chance));
	}

	public static List<GrassDropRule> getPigDropRules() {
		return Collections.unmodifiableList(PIG_DROP_RULES);
	}

	public static boolean isPigLootTable(ResourceKey<LootTable> key) {
		return key != null && "minecraft".equals(key.identifier().getNamespace())
				&& "entities/pig".equals(key.identifier().getPath());
	}

	public static void init() {
		if (initialized) {
			return;
		}
		initialized = true;
		ModRegistry.platform().initLootModifiers();
	}

	public static boolean isGrassLootTable(ResourceKey<LootTable> key) {
		return false;
	}
}