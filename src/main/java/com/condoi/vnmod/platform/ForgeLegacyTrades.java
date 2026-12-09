//? if forge && >=1.21.6 && <26.1 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.trader.TraderFeature;
import net.minecraftforge.event.village.VillagerTradesEvent;

public final class ForgeLegacyTrades {
	private static boolean registered = false;

	private ForgeLegacyTrades() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		VillagerTradesEvent.BUS.addListener((VillagerTradesEvent event) -> {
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
