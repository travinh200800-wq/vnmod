package com.condoi.vnmod.core;

import com.condoi.vnmod.VnMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Editable JSON config for all VNMod crop & tree right-click harvest yields.
 * Automatically generated at {@code config/vnmod_harvest.json} on first launch.
 */
public final class VnModHarvestConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = Path.of("config", "vnmod_harvest.json");

	public static final class DropEntry {
		public int min;
		public int max;
		public int secondaryMin;
		public int secondaryMax;
		public float seedChance;

		public DropEntry() {
		}

		public DropEntry(int min, int max, float seedChance) {
			this(min, max, 0, 0, seedChance);
		}

		public DropEntry(int min, int max, int secondaryMin, int secondaryMax, float seedChance) {
			this.min = min;
			this.max = max;
			this.secondaryMin = secondaryMin;
			this.secondaryMax = secondaryMax;
			this.seedChance = seedChance;
		}

		public int rollPrimary(RandomSource random) {
			return roll(random, min, max);
		}

		public int rollSecondary(RandomSource random) {
			return roll(random, secondaryMin, secondaryMax);
		}

		private static int roll(RandomSource random, int lo, int hi) {
			int safeLo = Math.max(1, lo);
			int safeHi = Math.max(safeLo, hi);
			return safeLo + random.nextInt(safeHi - safeLo + 1);
		}
	}

	private static final class ConfigData {
		Map<String, DropEntry> crops = new LinkedHashMap<>();
	}

	private static final DropEntry FALLBACK = new DropEntry(3, 5, 2, 4, 0.75f);
	private static ConfigData data;

	private VnModHarvestConfig() {
	}

	private static Map<String, DropEntry> defaults() {
		Map<String, DropEntry> map = new LinkedHashMap<>();
		// Spices & Herbs
		map.put("chili_crop",          new DropEntry(6, 10, 0.75f));
		map.put("shallot_crop",        new DropEntry(3, 5, 3, 5, 0.75f));
		map.put("garlic_crop",         new DropEntry(3, 5, 0.75f));
		map.put("ginger_crop",         new DropEntry(3, 5, 0.75f));
		map.put("lemongrass_crop",     new DropEntry(4, 6, 4, 6, 0.75f));
		map.put("galangal_crop",       new DropEntry(3, 5, 0.75f));
		map.put("turmeric_crop",       new DropEntry(3, 5, 0.75f));
		map.put("chives_crop",         new DropEntry(3, 5, 0.75f));
		// Lime Tree: primary = limes, secondary = sheared lime leaves
		map.put("lime_tree",           new DropEntry(6, 10, 2, 4, 0.0f));
		// Pepper Vine (3 ripeness stages) & Pink Pepper Shrub
		map.put("pepper_crop_green",   new DropEntry(4, 7, 0.60f));
		map.put("pepper_crop_red",     new DropEntry(4, 7, 0.70f));
		map.put("pepper_crop_black",   new DropEntry(5, 8, 0.80f));
		map.put("pink_pepper_crop",    new DropEntry(5, 8, 0.75f));
		// 4 Sweet Potato Varieties: primary = tubers, secondary = Rau Lang (sweet_potato_leaves)
		map.put("yellow_sweet_potato_crop", new DropEntry(3, 5, 3, 5, 0.0f));
		map.put("purple_sweet_potato_crop", new DropEntry(3, 5, 3, 5, 0.0f));
		map.put("white_sweet_potato_crop",  new DropEntry(3, 5, 3, 5, 0.0f));
		map.put("honey_sweet_potato_crop",  new DropEntry(3, 5, 3, 5, 0.0f));
		// Corn / Maize
		map.put("corn_crop",                new DropEntry(2, 4, 0.70f));
		// Tea, Tobacco & Rustic Tobacco
		map.put("tea_bush",            new DropEntry(4, 7, 0.75f));
		map.put("tobacco_crop",        new DropEntry(4, 7, 0.75f));
		map.put("rustic_tobacco_crop", new DropEntry(4, 7, 0.75f));
		return map;
	}

	public static synchronized void load() {
		Map<String, DropEntry> def = defaults();
		ConfigData loaded = new ConfigData();
		loaded.crops.putAll(def);

		boolean shouldSave = !Files.exists(CONFIG_PATH);
		if (!shouldSave) {
			try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
				ConfigData parsed = GSON.fromJson(reader, ConfigData.class);
				if (parsed != null && parsed.crops != null) {
					for (Map.Entry<String, DropEntry> e : parsed.crops.entrySet()) {
						if (e.getKey() != null && e.getValue() != null) {
							loaded.crops.put(e.getKey(), e.getValue());
						}
					}
					for (String k : def.keySet()) {
						if (!parsed.crops.containsKey(k)) {
							shouldSave = true;
						}
					}
				} else {
					shouldSave = true;
				}
			} catch (Exception e) {
				VnMod.LOGGER.warn("Failed to read {}, using defaults: {}", CONFIG_PATH, e.getMessage());
				shouldSave = true;
			}
		}

		data = loaded;
		if (shouldSave) {
			save();
		}
	}

	private static void save() {
		try {
			Path parent = CONFIG_PATH.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
				GSON.toJson(data, writer);
			}
		} catch (IOException e) {
			VnMod.LOGGER.warn("Failed to write {}: {}", CONFIG_PATH, e.getMessage());
		}
	}

	public static DropEntry get(String key) {
		if (data == null) {
			load();
		}
		DropEntry entry = data.crops.get(key);
		return entry != null ? entry : FALLBACK;
	}

	public static DropEntry get(Block block) {
		String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
		return get(path);
	}
}
