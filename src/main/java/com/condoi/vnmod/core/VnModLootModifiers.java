package com.condoi.vnmod.core;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Central loot table modifier registry delegating actual loader hooks to {@link ModRegistry#platform()}.
 */
public final class VnModLootModifiers {
	public record GrassDropRule(ItemLike drop, float chance) {
	}

	private static final List<GrassDropRule> GRASS_DROP_RULES = new ArrayList<>();
	private static final List<GrassDropRule> PIG_DROP_RULES = new ArrayList<>();
	private static final List<Block> GRASS_BLOCKS = List.of(
			Blocks.SHORT_GRASS,
			Blocks.TALL_GRASS,
			Blocks.FERN
	);

	private static boolean initialized = false;

	private VnModLootModifiers() {
	}

	public static void addGrassDrop(ItemLike drop, float chance) {
		GRASS_DROP_RULES.add(new GrassDropRule(drop, chance));
	}

	public static List<GrassDropRule> getGrassDropRules() {
		return Collections.unmodifiableList(GRASS_DROP_RULES);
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
		for (Block grass : GRASS_BLOCKS) {
			//? if >=1.21.2 {
			Optional<ResourceKey<LootTable>> lootTable = grass.getLootTable();
			if (lootTable.isPresent() && lootTable.get().equals(key)) {
				return true;
			}
			//?} else {
			/*ResourceKey<LootTable> lootTable = grass.getLootTable();
			if (lootTable != null && lootTable.equals(key)) {
				return true;
			}
			*///?}
		}
		return false;
	}
}
