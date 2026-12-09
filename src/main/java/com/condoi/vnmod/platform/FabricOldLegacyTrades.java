//? if fabric && <1.21.5 {
/*package com.condoi.vnmod.platform;

import com.condoi.vnmod.feature.trader.TraderFeature;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;

public final class FabricOldLegacyTrades {
	private FabricOldLegacyTrades() {
	}

	public static void register() {
		var profs = List.of(
				TraderFeature.TEA_TOBACCO_TRADER,
				TraderFeature.SPICE_MERCHANT,
				TraderFeature.COM_TAM_CHEF,
				TraderFeature.ORCHARD_GARDENER,
				TraderFeature.RICE_TOFU_ARTISAN,
				TraderFeature.SEAFOOD_SAUCE_BREWER,
				TraderFeature.STREET_TEA_VENDOR
		);
		for (var prof : profs) {
			var key = TraderFeature.keyForProfession(prof);
			for (int lvl = 1; lvl <= 5; lvl++) {
				final int level = lvl;
				TradeOfferHelper.registerVillagerOffers(prof, level, factories ->
						factories.addAll(TraderFeature.getLegacyTradesForLevel(key, level))
				);
			}
		}
	}
}
*///?}
