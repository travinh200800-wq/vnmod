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
			if (!event.getType().equals(TraderFeature.TRADER_PROFESSION_KEY)) {
				return;
			}
			for (int level = 1; level <= 5; level++) {
				event.getTrades().get(level).addAll(TraderFeature.getLegacyTradesForLevel(level));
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
			if (event.getType() != TraderFeature.TEA_TOBACCO_TRADER) {
				return;
			}
			for (int level = 1; level <= 5; level++) {
				event.getTrades().get(level).addAll(TraderFeature.getLegacyTradesForLevel(level));
			}
		});
	}
}
*///?}
