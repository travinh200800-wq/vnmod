package com.condoi.vnmod.perf;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Game-wide Performance & Graphics Optimization Config for VNMod.
 * Universal optimization suite for all PCs (CPU + GPU + RAM). Press F9 in-game to cycle presets live!
 */
public final class VnPerfConfig {
	public enum Preset {
		BALANCED("CÂN BẰNG"),
		ULTRA_SMOOTH("SIÊU MƯỢT"),
		VANILLA("TẮT (Mặc định Vanilla)");

		public final String label;

		Preset(String label) {
			this.label = label;
		}
	}

	private static final Path CONFIG_PATH = Path.of("config", "vnmod_perf.properties");

	public static volatile Preset preset = Preset.BALANCED;

	// Layer 1: Server/CPU Mob AI Distance Throttling
	public static volatile boolean mobAiThrottle = true;
	public static volatile double mobAiNearDistSq = 32.0 * 32.0;
	public static volatile double mobAiFarDistSq = 60.0 * 60.0;

	// Layer 2: Client Entity Distance + Wall/Cave Occlusion Culling
	public static volatile boolean entityCulling = true;
	public static volatile boolean entityWallOcclusion = true;
	public static volatile double entityMaxDistSq = 64.0 * 64.0;
	public static volatile double itemMaxDistSq = 36.0 * 36.0;

	// Layer 3: Client BlockEntity Distance Culling
	public static volatile boolean blockEntityCulling = true;
	public static volatile double blockEntityMaxDistSq = 48.0 * 48.0;

	// Layer 4: Client Particle Allocation & Distance Culling
	public static volatile boolean particleCulling = true;
	public static volatile double particleMaxDistSq = 36.0 * 36.0;
	public static volatile int particleSkipMod = 3;

	// Layer 5: Client Interior Leaf Face Culling
	public static volatile boolean leafFaceCulling = true;

	static {
		load();
	}

	private VnPerfConfig() {
	}

	public static void applyPreset(Preset p) {
		preset = p;
		switch (p) {
			case BALANCED -> {
				mobAiThrottle = true;
				mobAiNearDistSq = 32.0 * 32.0;
				mobAiFarDistSq = 60.0 * 60.0;
				entityCulling = true;
				entityWallOcclusion = true;
				entityMaxDistSq = 64.0 * 64.0;
				itemMaxDistSq = 36.0 * 36.0;
				blockEntityCulling = true;
				blockEntityMaxDistSq = 48.0 * 48.0;
				particleCulling = true;
				particleMaxDistSq = 36.0 * 36.0;
				particleSkipMod = 3;
				leafFaceCulling = true;
			}
			case ULTRA_SMOOTH -> {
				mobAiThrottle = true;
				mobAiNearDistSq = 26.0 * 26.0;
				mobAiFarDistSq = 48.0 * 48.0;
				entityCulling = true;
				entityWallOcclusion = true;
				entityMaxDistSq = 44.0 * 44.0;
				itemMaxDistSq = 24.0 * 24.0;
				blockEntityCulling = true;
				blockEntityMaxDistSq = 32.0 * 32.0;
				particleCulling = true;
				particleMaxDistSq = 22.0 * 22.0;
				particleSkipMod = 2;
				leafFaceCulling = true;
			}
			case VANILLA -> {
				mobAiThrottle = false;
				entityCulling = false;
				entityWallOcclusion = false;
				blockEntityCulling = false;
				particleCulling = false;
				leafFaceCulling = false;
			}
		}
		save();
	}

	public static Preset cyclePreset() {
		Preset next = switch (preset) {
			case BALANCED -> Preset.ULTRA_SMOOTH;
			case ULTRA_SMOOTH -> Preset.VANILLA;
			case VANILLA -> Preset.BALANCED;
		};
		applyPreset(next);
		return next;
	}

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			applyPreset(Preset.BALANCED);
			return;
		}
		Properties props = new Properties();
		try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
			props.load(in);
			String pName = props.getProperty("preset", "BALANCED");
			try {
				applyPreset(Preset.valueOf(pName.trim().toUpperCase()));
			} catch (IllegalArgumentException ignored) {
				applyPreset(Preset.BALANCED);
			}
		} catch (Exception ignored) {
			applyPreset(Preset.BALANCED);
		}
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Properties props = new Properties();
			props.setProperty("preset", preset.name());
			props.setProperty("mobAiThrottle", Boolean.toString(mobAiThrottle));
			props.setProperty("entityCulling", Boolean.toString(entityCulling));
			props.setProperty("entityWallOcclusion", Boolean.toString(entityWallOcclusion));
			props.setProperty("blockEntityCulling", Boolean.toString(blockEntityCulling));
			props.setProperty("particleCulling", Boolean.toString(particleCulling));
			props.setProperty("leafFaceCulling", Boolean.toString(leafFaceCulling));
			try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
				props.store(out, "VNMod Graphics & Performance Suite (Press F9 in-game to cycle presets)");
			}
		} catch (Exception ignored) {
		}
	}
}