//? if fabric && >=1.21.5 && <26.1 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.trader.TraderFeature;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;

public final class FabricLegacyTrades {
	private FabricLegacyTrades() {
	}

	public static void register() {
		for (var profKey : TraderFeature.ALL_PROFESSION_KEYS) {
			for (int lvl = 1; lvl <= 5; lvl++) {
				final int level = lvl;
				TradeOfferHelper.registerVillagerOffers(profKey, level, factories ->
						factories.addAll(TraderFeature.getLegacyTradesForLevel(profKey, level))
				);
			}
		}
	}
}
*///?}
