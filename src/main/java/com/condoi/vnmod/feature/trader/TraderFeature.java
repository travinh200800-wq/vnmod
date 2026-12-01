package com.condoi.vnmod.feature.trader;

import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.trader.block.TradingCounterBlock;
import com.google.common.collect.ImmutableSet;
//? if >=26.1 {
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
//?} else {
/*import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import java.util.List;
*///?}
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
//? if >=26.1 {
import net.minecraft.world.item.trading.TradeSet;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Custom villager workstation and Tea & Tobacco Merchant profession (Thương nhân Trà Thuốc).
 * Buys fresh/dried tobacco leaves, rustic shredded tobacco, tea leaves, cigarettes/packs, and sunflower seeds.
 */
public final class TraderFeature implements ModFeature {
	public static final TraderFeature INSTANCE = new TraderFeature();

	public static final Identifier TRADER_ID = ModRegistry.id("tea_tobacco_trader");
	public static final ResourceKey<PoiType> TRADER_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, TRADER_ID);
	public static final ResourceKey<VillagerProfession> TRADER_PROFESSION_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, TRADER_ID);

	public static Block TRADING_COUNTER;
	public static VillagerProfession TEA_TOBACCO_TRADER;

	private TraderFeature() {
	}

	@Override
	public String id() {
		return "trader";
	}

	@Override
	@SuppressWarnings("deprecation")
	public void register() {
		TRADING_COUNTER = ModRegistry.registerBlockWithItem(
				"trading_counter",
				TradingCounterBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.WOOD)
						.strength(2.5f)
						.noOcclusion()
						.sound(SoundType.WOOD),
				new Item.Properties()
		);

		ModRegistry.registerPoiType(TRADER_ID, 1, 1, TRADING_COUNTER);

		//? if >=26.1 {
		Int2ObjectMap<ResourceKey<TradeSet>> tradeSets = new Int2ObjectOpenHashMap<>();
		for (int level = 1; level <= 5; level++) {
			tradeSets.put(level, ResourceKey.create(
					Registries.TRADE_SET,
					ModRegistry.id("tea_tobacco_trader/level_" + level)
			));
		}

		TEA_TOBACCO_TRADER = ModRegistry.registerVillagerProfession(
				TRADER_PROFESSION_KEY,
				new VillagerProfession(
						Component.translatable("entity.vnmod.villager.tea_tobacco_trader"),
						holder -> holder.is(TRADER_POI_KEY),
						holder -> holder.is(TRADER_POI_KEY),
						ImmutableSet.of(),
						ImmutableSet.of(),
						SoundEvents.VILLAGER_WORK_FARMER,
						Int2ObjectMaps.unmodifiable(tradeSets)
				)
		);
		//?} else if >=1.21.5 && <26.1 {
		/*TEA_TOBACCO_TRADER = ModRegistry.registerVillagerProfession(
				TRADER_PROFESSION_KEY,
				new VillagerProfession(
						Component.translatable("entity.vnmod.villager.tea_tobacco_trader"),
						holder -> holder.is(TRADER_POI_KEY),
						holder -> holder.is(TRADER_POI_KEY),
						ImmutableSet.of(),
						ImmutableSet.of(),
						SoundEvents.VILLAGER_WORK_FARMER
				)
		);
		*///?} else {
		/*TEA_TOBACCO_TRADER = ModRegistry.registerVillagerProfession(
				TRADER_PROFESSION_KEY,
				new VillagerProfession(
						"tea_tobacco_trader",
						holder -> holder.is(TRADER_POI_KEY),
						holder -> holder.is(TRADER_POI_KEY),
						ImmutableSet.of(),
						ImmutableSet.of(),
						SoundEvents.VILLAGER_WORK_FARMER
				)
		);
		*///?}
		//? if fabric && >=1.21.5 && <26.1 {
		/*com.condoi.vnmod.platform.FabricLegacyTrades.register();
		*///?} else if fabric && <1.21.5 {
		/*com.condoi.vnmod.platform.FabricOldLegacyTrades.register();
		*///?} else if neoforge && >=1.21.5 && <26.1 {
		/*com.condoi.vnmod.platform.NeoForgeLegacyTrades.register();
		*///?} else if neoforge && <1.21.5 {
		/*com.condoi.vnmod.platform.NeoForgeOldLegacyTrades.register();
		*///?} else if forge && >=1.21.6 && <26.1 {
		/*com.condoi.vnmod.platform.ForgeLegacyTrades.register();
		*///?} else if forge && <1.21.6 {
		/*com.condoi.vnmod.platform.ForgeOldLegacyTrades.register();
		*///?}
	}

	//? if >=1.21.11 && <26.1 {
	/*private static VillagerTrades.ItemListing trade(
			ItemLike want, int wantCount, ItemLike give, int giveCount, int maxUses, int xp
	) {
		return (serverLevel, trader, random) -> new MerchantOffer(
				new ItemCost(want, wantCount),
				new ItemStack(give, giveCount),
				maxUses,
				xp,
				0.05f
		);
	}
	*///?} else if <1.21.11 {
	/*private static VillagerTrades.ItemListing trade(
			ItemLike want, int wantCount, ItemLike give, int giveCount, int maxUses, int xp
	) {
		return (trader, random) -> new MerchantOffer(
				new ItemCost(want, wantCount),
				new ItemStack(give, giveCount),
				maxUses,
				xp,
				0.05f
		);
	}
	*///?}

	//? if <26.1 {
	/*public static List<VillagerTrades.ItemListing> getLegacyTradesForLevel(int level) {
		return switch (level) {
			case 1 -> List.of(
					trade(Items.EMERALD, 1, TeaSetFeature.TEA_SEEDS, 4, 12, 2),
					trade(Items.EMERALD, 1, TobaccoFeature.TOBACCO_SEEDS, 4, 12, 2),
					trade(TobaccoFeature.FRESH_RUSTIC_TOBACCO_LEAF, 14, Items.EMERALD, 1, 16, 2),
					trade(TeaSetFeature.FRESH_SUNFLOWER_SEEDS, 24, Items.EMERALD, 1, 16, 2),
					trade(TeaSetFeature.FRESH_TEA_LEAF, 18, Items.EMERALD, 1, 16, 2),
					trade(TobaccoFeature.FRESH_TOBACCO_LEAF, 16, Items.EMERALD, 1, 16, 2)
			);
			case 2 -> List.of(
					trade(TeaSetFeature.DRIED_TEA_LEAVES, 12, Items.EMERALD, 1, 16, 10),
					trade(TobaccoFeature.DRIED_TOBACCO_LEAF, 10, Items.EMERALD, 1, 16, 10),
					trade(Items.EMERALD, 1, TeaSetFeature.MATCHBOX, 1, 12, 5),
					trade(Items.EMERALD, 1, TeaSetFeature.TEACUP, 4, 12, 5),
					trade(TeaSetFeature.SUNFLOWER_SEEDS, 16, Items.EMERALD, 1, 16, 10)
			);
			case 3 -> List.of(
					trade(TobaccoFeature.CIGARETTE_CLASSIC, 10, Items.EMERALD, 1, 16, 20),
					trade(TobaccoFeature.CIGARETTE, 12, Items.EMERALD, 1, 16, 20),
					trade(TobaccoFeature.CIGARETTE_MENTHOL, 10, Items.EMERALD, 1, 16, 20),
					trade(Items.EMERALD, 2, TeaSetFeature.GAS_LIGHTER, 1, 12, 10),
					trade(Items.EMERALD, 3, TeaSetFeature.TEA_BOX, 1, 8, 10),
					trade(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED, 8, Items.EMERALD, 1, 16, 20)
			);
			case 4 -> List.of(
					trade(TobaccoFeature.CIGARETTE_BERRY, 8, Items.EMERALD, 1, 16, 30),
					trade(TobaccoFeature.CIGARETTE_BLACK, 8, Items.EMERALD, 1, 16, 30),
					trade(Items.EMERALD, 3, TobaccoFeature.RUSTIC_TOBACCO_POUCH, 1, 8, 15),
					trade(Items.EMERALD, 4, TobaccoFeature.TOBACCO_JAR, 1, 8, 15),
					trade(TobaccoFeature.PACK_MENTHOL, 2, Items.EMERALD, 1, 12, 30),
					trade(TobaccoFeature.PACK_RED, 2, Items.EMERALD, 1, 12, 30)
			);
			case 5 -> List.of(
					trade(Items.EMERALD, 4, TobaccoFeature.BAMBOO_PIPE, 1, 8, 25),
					trade(Items.EMERALD, 5, TeaSetFeature.THERMOS_FLASK, 1, 6, 25),
					trade(TobaccoFeature.PACK_BERRY, 1, Items.EMERALD, 1, 12, 30),
					trade(TobaccoFeature.PACK_BLACK, 1, Items.EMERALD, 2, 12, 30),
					trade(TobaccoFeature.PACK_GOLD, 1, Items.EMERALD, 1, 12, 30)
			);
			default -> List.of();
		};
	}
	*///?}

	@Override
	public void appendCreativeTabItems(CreativeModeTab.Output output) {
		output.accept(TRADING_COUNTER);
	}
}
