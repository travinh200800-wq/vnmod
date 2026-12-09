//? if forge && >=1.21.5 && <1.21.6 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.trader.TraderFeature;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.village.VillagerTradesEvent;

public final class ForgeOldLegacyTrades {
	private static boolean registered = false;

	private ForgeOldLegacyTrades() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		MinecraftForge.EVENT_BUS.addListener((VillagerTradesEvent event) -> {
			if (!TraderFeature.ALL_PROFESSION_KEYS.contains(event.getType())) {
				return;
			}
			for (int level = 1; level <= 5; level++) {
				event.getTrades().get(level).addAll(TraderFeature.getLegacyTradesForLevel(event.getType(), level));
			}
		});
	}
}
*///?} else if forge && <1.21.5 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.trader.TraderFeature;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.village.VillagerTradesEvent;

public final class ForgeOldLegacyTrades {
	private static boolean registered = false;

	private ForgeOldLegacyTrades() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		MinecraftForge.EVENT_BUS.addListener((VillagerTradesEvent event) -> {
			var key = TraderFeature.keyForProfession(event.getType());
			if (key == null) {
				return;
			}
			for (int level = 1; level <= 5; level++) {
				event.getTrades().get(level).addAll(TraderFeature.getLegacyTradesForLevel(key, level));
			}
		});
	}
}
*///?}
