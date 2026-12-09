//? if neoforge && <1.21.5 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.trader.TraderFeature;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

public final class NeoForgeOldLegacyTrades {
	private static boolean registered = false;

	private NeoForgeOldLegacyTrades() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		NeoForge.EVENT_BUS.addListener((VillagerTradesEvent event) -> {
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
