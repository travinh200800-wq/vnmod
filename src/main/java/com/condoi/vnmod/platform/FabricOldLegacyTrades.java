//? if fabric && <1.21.5 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.trader.TraderFeature;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;

public final class FabricOldLegacyTrades {
	private FabricOldLegacyTrades() {
	}

	public static void register() {
		for (int lvl = 1; lvl <= 5; lvl++) {
			final int level = lvl;
			TradeOfferHelper.registerVillagerOffers(TraderFeature.TEA_TOBACCO_TRADER, level, factories ->
					factories.addAll(TraderFeature.getLegacyTradesForLevel(level))
			);
		}
	}
}
*///?}
