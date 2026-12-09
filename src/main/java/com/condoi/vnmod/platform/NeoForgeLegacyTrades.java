//? if neoforge && >=1.21.5 && <26.1 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.trader.TraderFeature;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

public final class NeoForgeLegacyTrades {
	private static boolean registered = false;

	private NeoForgeLegacyTrades() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		NeoForge.EVENT_BUS.addListener((VillagerTradesEvent event) -> {
			if (!TraderFeature.ALL_PROFESSION_KEYS.contains(event.getType())) {
				return;
			}
			for (int level = 1; level <= 5; level++) {
				event.getTrades().get(level).addAll(TraderFeature.getLegacyTradesForLevel(event.getType(), level));
			}
		});
	}
}
*///?}
