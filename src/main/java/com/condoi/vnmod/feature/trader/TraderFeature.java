package com.condoi.vnmod.feature.trader;

import com.condoi.vnmod.core.ModFeature;
import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.trader.block.TradingCounterBlock;
import com.condoi.vnmod.feature.xiangqi.XiangqiFeature;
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
*///?}
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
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
 * 7 authentic Vietnamese villager professions & custom 3D workstations:
 * 1. tea_tobacco_trader   (Thương Nhân Trà Thuốc)      -> trading_counter
 * 2. spice_merchant       (Tiểu Thương Gia Vị)         -> spice_stall
 * 3. com_tam_chef         (Chủ Quán Cơm Tấm)           -> com_tam_cabinet
 * 4. orchard_gardener     (Nhà Vườn Miệt Vườn)         -> fruit_stand
 * 5. rice_tofu_artisan    (Thợ Làm Đậu & Bánh Tráng)   -> artisan_workbench
 * 6. seafood_sauce_brewer (Thợ Ủ Mắm & Hải Sản)        -> sauce_barrel_rack
 * 7. street_tea_vendor    (Chủ Quán Trà Đá Vỉa Hè)     -> tea_stall_counter
 */
public final class TraderFeature implements ModFeature {
	public static final TraderFeature INSTANCE = new TraderFeature();

	public static final Identifier TRADER_ID = ModRegistry.id("tea_tobacco_trader");
	public static final ResourceKey<PoiType> TRADER_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, TRADER_ID);
	public static final ResourceKey<VillagerProfession> TRADER_PROFESSION_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, TRADER_ID);

	public static final Identifier SPICE_MERCHANT_ID = ModRegistry.id("spice_merchant");
	public static final ResourceKey<PoiType> SPICE_MERCHANT_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, SPICE_MERCHANT_ID);
	public static final ResourceKey<VillagerProfession> SPICE_MERCHANT_PROFESSION_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, SPICE_MERCHANT_ID);

	public static final Identifier COM_TAM_CHEF_ID = ModRegistry.id("com_tam_chef");
	public static final ResourceKey<PoiType> COM_TAM_CHEF_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, COM_TAM_CHEF_ID);
	public static final ResourceKey<VillagerProfession> COM_TAM_CHEF_PROFESSION_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, COM_TAM_CHEF_ID);

	public static final Identifier ORCHARD_GARDENER_ID = ModRegistry.id("orchard_gardener");
	public static final ResourceKey<PoiType> ORCHARD_GARDENER_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, ORCHARD_GARDENER_ID);
	public static final ResourceKey<VillagerProfession> ORCHARD_GARDENER_PROFESSION_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, ORCHARD_GARDENER_ID);

	public static final Identifier RICE_TOFU_ARTISAN_ID = ModRegistry.id("rice_tofu_artisan");
	public static final ResourceKey<PoiType> RICE_TOFU_ARTISAN_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, RICE_TOFU_ARTISAN_ID);
	public static final ResourceKey<VillagerProfession> RICE_TOFU_ARTISAN_PROFESSION_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, RICE_TOFU_ARTISAN_ID);

	public static final Identifier SEAFOOD_SAUCE_BREWER_ID = ModRegistry.id("seafood_sauce_brewer");
	public static final ResourceKey<PoiType> SEAFOOD_SAUCE_BREWER_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, SEAFOOD_SAUCE_BREWER_ID);
	public static final ResourceKey<VillagerProfession> SEAFOOD_SAUCE_BREWER_PROFESSION_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, SEAFOOD_SAUCE_BREWER_ID);

	public static final Identifier STREET_TEA_VENDOR_ID = ModRegistry.id("street_tea_vendor");
	public static final ResourceKey<PoiType> STREET_TEA_VENDOR_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, STREET_TEA_VENDOR_ID);
	public static final ResourceKey<VillagerProfession> STREET_TEA_VENDOR_PROFESSION_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, STREET_TEA_VENDOR_ID);

	public static final List<ResourceKey<VillagerProfession>> ALL_PROFESSION_KEYS = List.of(
			TRADER_PROFESSION_KEY,
			SPICE_MERCHANT_PROFESSION_KEY,
			COM_TAM_CHEF_PROFESSION_KEY,
			ORCHARD_GARDENER_PROFESSION_KEY,
			RICE_TOFU_ARTISAN_PROFESSION_KEY,
			SEAFOOD_SAUCE_BREWER_PROFESSION_KEY,
			STREET_TEA_VENDOR_PROFESSION_KEY
	);

	public static Block TRADING_COUNTER;
	public static Block SPICE_STALL;
	public static Block COM_TAM_CABINET;
	public static Block FRUIT_STAND;
	public static Block ARTISAN_WORKBENCH;
	public static Block SAUCE_BARREL_RACK;
	public static Block TEA_STALL_COUNTER;

	public static VillagerProfession TEA_TOBACCO_TRADER;
	public static VillagerProfession SPICE_MERCHANT;
	public static VillagerProfession COM_TAM_CHEF;
	public static VillagerProfession ORCHARD_GARDENER;
	public static VillagerProfession RICE_TOFU_ARTISAN;
	public static VillagerProfession SEAFOOD_SAUCE_BREWER;
	public static VillagerProfession STREET_TEA_VENDOR;

	private TraderFeature() {
	}

	@Override
	public String id() {
		return "trader";
	}

	@SuppressWarnings("deprecation")
	private static VillagerProfession registerProfession(
			Identifier id,
			ResourceKey<PoiType> poiKey,
			ResourceKey<VillagerProfession> profKey,
			Block workstation,
			SoundEvent workSound
	) {
		ModRegistry.registerPoiType(id, 1, 1, workstation);

		//? if >=26.1 {
		Int2ObjectMap<ResourceKey<TradeSet>> tradeSets = new Int2ObjectOpenHashMap<>();
		for (int level = 1; level <= 5; level++) {
			tradeSets.put(level, ResourceKey.create(
					Registries.TRADE_SET,
					ModRegistry.id(id.getPath() + "/level_" + level)
			));
		}

		return ModRegistry.registerVillagerProfession(
				profKey,
				new VillagerProfession(
						Component.translatable("entity.vnmod.villager." + id.getPath()),
						holder -> holder.is(poiKey),
						holder -> holder.is(poiKey),
						ImmutableSet.of(),
						ImmutableSet.of(),
						workSound,
						Int2ObjectMaps.unmodifiable(tradeSets)
				)
		);
		//?} else if >=1.21.5 && <26.1 {
		/*return ModRegistry.registerVillagerProfession(
				profKey,
				new VillagerProfession(
						Component.translatable("entity.vnmod.villager." + id.getPath()),
						holder -> holder.is(poiKey),
						holder -> holder.is(poiKey),
						ImmutableSet.of(),
						ImmutableSet.of(),
						workSound
				)
		);
		*///?} else {
		/*return ModRegistry.registerVillagerProfession(
				profKey,
				new VillagerProfession(
						id.getPath(),
						holder -> holder.is(poiKey),
						holder -> holder.is(poiKey),
						ImmutableSet.of(),
						ImmutableSet.of(),
						workSound
				)
		);
		*///?}
	}

	private static Block registerCounter(String name, MapColor color, SoundType sound, float strength) {
		return ModRegistry.registerBlockWithItem(
				name,
				TradingCounterBlock::new,
				BlockBehaviour.Properties.of()
						.mapColor(color)
						.strength(strength)
						.noOcclusion()
						.sound(sound),
				new Item.Properties()
		);
	}

	@Override
	public void register() {
		TRADING_COUNTER = registerCounter("trading_counter", MapColor.WOOD, SoundType.WOOD, 2.5f);
		SPICE_STALL = registerCounter("spice_stall", MapColor.WOOD, SoundType.WOOD, 2.5f);
		COM_TAM_CABINET = registerCounter("com_tam_cabinet", MapColor.METAL, SoundType.METAL, 3.0f);
		FRUIT_STAND = registerCounter("fruit_stand", MapColor.WOOD, SoundType.WOOD, 2.5f);
		ARTISAN_WORKBENCH = registerCounter("artisan_workbench", MapColor.WOOD, SoundType.WOOD, 2.5f);
		SAUCE_BARREL_RACK = registerCounter("sauce_barrel_rack", MapColor.TERRACOTTA_BROWN, SoundType.WOOD, 2.5f);
		TEA_STALL_COUNTER = registerCounter("tea_stall_counter", MapColor.COLOR_RED, SoundType.METAL, 2.5f);

		TEA_TOBACCO_TRADER = registerProfession(
				TRADER_ID, TRADER_POI_KEY, TRADER_PROFESSION_KEY, TRADING_COUNTER, SoundEvents.VILLAGER_WORK_FARMER);
		SPICE_MERCHANT = registerProfession(
				SPICE_MERCHANT_ID, SPICE_MERCHANT_POI_KEY, SPICE_MERCHANT_PROFESSION_KEY, SPICE_STALL, SoundEvents.VILLAGER_WORK_FARMER);
		COM_TAM_CHEF = registerProfession(
				COM_TAM_CHEF_ID, COM_TAM_CHEF_POI_KEY, COM_TAM_CHEF_PROFESSION_KEY, COM_TAM_CABINET, SoundEvents.VILLAGER_WORK_BUTCHER);
		ORCHARD_GARDENER = registerProfession(
				ORCHARD_GARDENER_ID, ORCHARD_GARDENER_POI_KEY, ORCHARD_GARDENER_PROFESSION_KEY, FRUIT_STAND, SoundEvents.VILLAGER_WORK_FARMER);
		RICE_TOFU_ARTISAN = registerProfession(
				RICE_TOFU_ARTISAN_ID, RICE_TOFU_ARTISAN_POI_KEY, RICE_TOFU_ARTISAN_PROFESSION_KEY, ARTISAN_WORKBENCH, SoundEvents.VILLAGER_WORK_FARMER);
		SEAFOOD_SAUCE_BREWER = registerProfession(
				SEAFOOD_SAUCE_BREWER_ID, SEAFOOD_SAUCE_BREWER_POI_KEY, SEAFOOD_SAUCE_BREWER_PROFESSION_KEY, SAUCE_BARREL_RACK, SoundEvents.VILLAGER_WORK_FISHERMAN);
		STREET_TEA_VENDOR = registerProfession(
				STREET_TEA_VENDOR_ID, STREET_TEA_VENDOR_POI_KEY, STREET_TEA_VENDOR_PROFESSION_KEY, TEA_STALL_COUNTER, SoundEvents.VILLAGER_WORK_FARMER);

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
		return getLegacyTradesForLevel(TRADER_PROFESSION_KEY, level);
	}

	public static ResourceKey<VillagerProfession> keyForProfession(VillagerProfession prof) {
		if (prof == TEA_TOBACCO_TRADER) return TRADER_PROFESSION_KEY;
		if (prof == SPICE_MERCHANT) return SPICE_MERCHANT_PROFESSION_KEY;
		if (prof == COM_TAM_CHEF) return COM_TAM_CHEF_PROFESSION_KEY;
		if (prof == ORCHARD_GARDENER) return ORCHARD_GARDENER_PROFESSION_KEY;
		if (prof == RICE_TOFU_ARTISAN) return RICE_TOFU_ARTISAN_PROFESSION_KEY;
		if (prof == SEAFOOD_SAUCE_BREWER) return SEAFOOD_SAUCE_BREWER_PROFESSION_KEY;
		if (prof == STREET_TEA_VENDOR) return STREET_TEA_VENDOR_PROFESSION_KEY;
		return null;
	}

	public static List<VillagerTrades.ItemListing> getLegacyTradesForLevel(ResourceKey<VillagerProfession> professionKey, int level) {
		if (professionKey == null) return List.of();
		if (professionKey.equals(TRADER_PROFESSION_KEY)) {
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
		if (professionKey.equals(SPICE_MERCHANT_PROFESSION_KEY)) {
			return switch (level) {
				case 1 -> List.of(
						trade(SpiceFeature.GARLIC, 16, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.GINGER, 14, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.TURMERIC, 14, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.LEMONGRASS, 16, Items.EMERALD, 1, 16, 2),
						trade(Items.EMERALD, 1, SpiceFeature.CHILI_SEEDS, 4, 12, 2),
						trade(Items.EMERALD, 1, SpiceFeature.TOMATO_SEEDS, 4, 12, 2)
				);
				case 2 -> List.of(
						trade(SpiceFeature.SHALLOT, 16, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.SCALLION, 16, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.CHIVES, 16, Items.EMERALD, 1, 16, 10),
						trade(Items.EMERALD, 1, SpiceFeature.SALT, 8, 12, 5),
						trade(Items.EMERALD, 2, SpiceFeature.BLACK_PEPPER, 6, 12, 5)
				);
				case 3 -> List.of(
						trade(SpiceFeature.DRIED_CHILI, 12, Items.EMERALD, 1, 16, 20),
						trade(SpiceFeature.GALANGAL, 12, Items.EMERALD, 1, 16, 20),
						trade(Items.EMERALD, 2, SpiceFeature.CHILI_SALT, 4, 12, 10),
						trade(Items.EMERALD, 2, SpiceFeature.MSG, 4, 12, 10),
						trade(Items.EMERALD, 2, SpiceFeature.GROUND_PEPPER, 4, 12, 10)
				);
				case 4 -> List.of(
						trade(SpiceFeature.CHILI_POWDER, 10, Items.EMERALD, 2, 14, 30),
						trade(SpiceFeature.PINK_PEPPERCORN, 10, Items.EMERALD, 1, 16, 30),
						trade(Items.EMERALD, 3, SpiceFeature.SHRIMP_CHILI_SALT, 3, 10, 15),
						trade(Items.EMERALD, 1, SpiceFeature.LIME, 6, 12, 15)
				);
				case 5 -> List.of(
						trade(SpiceFeature.GROUND_CHILI, 10, Items.EMERALD, 2, 12, 30),
						trade(Items.EMERALD, 2, SpiceFeature.GLASS_JAR_ITEM, 3, 12, 20),
						trade(Items.EMERALD, 2, SpiceFeature.SQUEEZE_BOTTLE_ITEM, 2, 12, 20),
						trade(Items.EMERALD, 4, SpiceFeature.ROUND_WOODEN_CUTTING_BOARD_ITEM, 1, 6, 25)
				);
				default -> List.of();
			};
		}
		if (professionKey.equals(COM_TAM_CHEF_PROFESSION_KEY)) {
			return switch (level) {
				case 1 -> List.of(
						trade(SpiceFeature.BROKEN_RICE, 16, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.LEAN_PORK, 10, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.PORK_SKIN, 12, Items.EMERALD, 1, 16, 2),
						trade(Items.EMERALD, 1, SpiceFeature.PLASTIC_PLATE_ITEM, 4, 12, 2),
						trade(Items.EMERALD, 2, TeaSetFeature.PLATE, 2, 12, 2)
				);
				case 2 -> List.of(
						trade(SpiceFeature.CUCUMBER, 14, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.TOMATO, 14, Items.EMERALD, 1, 16, 10),
						trade(Items.EMERALD, 2, SpiceFeature.MINCED_PORK, 4, 12, 5),
						trade(Items.EMERALD, 2, SpiceFeature.SLICED_WOOD_EAR_MUSHROOM, 4, 12, 5)
				);
				case 3 -> List.of(
						trade(SpiceFeature.STEAMED_EGG_MEATLOAF, 4, Items.EMERALD, 2, 12, 20),
						trade(SpiceFeature.GRILLED_PORK_RIBS, 4, Items.EMERALD, 2, 12, 20),
						trade(Items.EMERALD, 2, SpiceFeature.BI_HEO, 3, 12, 10),
						trade(Items.EMERALD, 3, SpiceFeature.MEATLOAF_BOWL_ITEM, 1, 8, 10)
				);
				case 4 -> List.of(
						trade(SpiceFeature.PORK_CRACKLINGS, 10, Items.EMERALD, 2, 12, 30),
						trade(Items.EMERALD, 4, SpiceFeature.COM_TAM_SUON_BI_CHA, 1, 10, 20),
						trade(Items.EMERALD, 6, SpiceFeature.CHARCOAL_GRILL_ITEM, 1, 6, 15),
						trade(Items.EMERALD, 4, SpiceFeature.CLEAVER_KNIFE, 1, 6, 15)
				);
				case 5 -> List.of(
						trade(SpiceFeature.COOKED_BROKEN_RICE, 12, Items.EMERALD, 2, 12, 30),
						trade(Items.EMERALD, 5, SpiceFeature.STEAMER_ITEM, 1, 6, 25),
						trade(Items.EMERALD, 6, SpiceFeature.COOKING_POT_ITEM, 1, 6, 25),
						trade(Items.EMERALD, 5, SpiceFeature.FRYING_PAN_ITEM, 1, 6, 25)
				);
				default -> List.of();
			};
		}
		if (professionKey.equals(ORCHARD_GARDENER_PROFESSION_KEY)) {
			return switch (level) {
				case 1 -> List.of(
						trade(SpiceFeature.GREEN_MANGO, 12, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.RIPE_MANGO, 10, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.CORN, 16, Items.EMERALD, 1, 16, 2),
						trade(Items.EMERALD, 3, SpiceFeature.MANGO_SAPLING_ITEM, 1, 8, 2),
						trade(Items.EMERALD, 3, SpiceFeature.LIME_SAPLING, 1, 8, 2)
				);
				case 2 -> List.of(
						trade(SpiceFeature.YELLOW_SWEET_POTATO, 16, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.PURPLE_SWEET_POTATO, 14, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.HONEY_SWEET_POTATO, 12, Items.EMERALD, 1, 16, 10),
						trade(Items.EMERALD, 2, SpiceFeature.PEELER_KNIFE, 1, 8, 5),
						trade(Items.EMERALD, 1, SpiceFeature.MANGO_LOG_ITEM, 6, 12, 5)
				);
				case 3 -> List.of(
						trade(SpiceFeature.PEELED_GREEN_MANGO, 8, Items.EMERALD, 1, 16, 20),
						trade(SpiceFeature.PEELED_RIPE_MANGO, 8, Items.EMERALD, 1, 16, 20),
						trade(Items.EMERALD, 4, SpiceFeature.MANGO_PICKER, 1, 6, 10),
						trade(Items.EMERALD, 2, SpiceFeature.SHREDDED_GREEN_MANGO, 4, 12, 10)
				);
				case 4 -> List.of(
						trade(SpiceFeature.BOILED_CORN, 10, Items.EMERALD, 2, 14, 30),
						trade(SpiceFeature.BOILED_HONEY_SWEET_POTATO, 8, Items.EMERALD, 2, 14, 30),
						trade(Items.EMERALD, 2, SpiceFeature.SLICED_RIPE_MANGO, 6, 12, 15),
						trade(Items.EMERALD, 1, SpiceFeature.MANGO_PLANKS_ITEM, 12, 12, 15)
				);
				case 5 -> List.of(
						trade(SpiceFeature.SHREDDED_RIPE_MANGO, 10, Items.EMERALD, 2, 12, 30),
						trade(SpiceFeature.ROASTED_HONEY_SWEET_POTATO, 8, Items.EMERALD, 2, 12, 30),
						trade(Items.EMERALD, 2, SpiceFeature.SCALLION_OIL_ROASTED_CORN, 3, 12, 25),
						trade(Items.EMERALD, 2, SpiceFeature.CHILI_SALT, 4, 12, 20)
				);
				default -> List.of();
			};
		}
		if (professionKey.equals(RICE_TOFU_ARTISAN_PROFESSION_KEY)) {
			return switch (level) {
				case 1 -> List.of(
						trade(SpiceFeature.RICE_PANICLE, 18, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.SOYBEAN, 18, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.MUNG_BEAN, 18, Items.EMERALD, 1, 16, 2),
						trade(Items.EMERALD, 1, SpiceFeature.RICE_SEEDS, 6, 12, 2),
						trade(Items.EMERALD, 1, SpiceFeature.WHITE_RICE, 8, 12, 2)
				);
				case 2 -> List.of(
						trade(SpiceFeature.ARROWROOT, 14, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.BLACK_BEAN, 18, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.RED_BEAN, 18, Items.EMERALD, 1, 16, 10),
						trade(Items.EMERALD, 2, SpiceFeature.RICE_FLOUR, 6, 12, 5),
						trade(Items.EMERALD, 2, SpiceFeature.ARROWROOT_STARCH, 4, 12, 5)
				);
				case 3 -> List.of(
						trade(SpiceFeature.GROUND_SOYBEAN, 12, Items.EMERALD, 1, 16, 20),
						trade(SpiceFeature.GLASS_NOODLES, 10, Items.EMERALD, 1, 16, 20),
						trade(Items.EMERALD, 2, SpiceFeature.TOFU, 4, 12, 10),
						trade(Items.EMERALD, 2, SpiceFeature.STEAMER_CLOTH, 2, 10, 10)
				);
				case 4 -> List.of(
						trade(SpiceFeature.RICE_PAPER, 12, Items.EMERALD, 2, 14, 30),
						trade(SpiceFeature.ROASTED_RICE_POWDER, 10, Items.EMERALD, 2, 14, 30),
						trade(Items.EMERALD, 5, SpiceFeature.TOFU_PRESS_ITEM, 1, 6, 15),
						trade(Items.EMERALD, 4, SpiceFeature.RICE_PAPER_RACK_ITEM, 1, 8, 15)
				);
				case 5 -> List.of(
						trade(SpiceFeature.RICE_SACK_ITEM, 4, Items.EMERALD, 3, 10, 30),
						trade(Items.EMERALD, 6, SpiceFeature.RICE_MORTAR_ITEM, 1, 4, 25),
						trade(Items.EMERALD, 8, SpiceFeature.GRINDING_MILL_ITEM, 1, 4, 25),
						trade(Items.EMERALD, 4, TeaSetFeature.DRYING_TRAY, 1, 6, 20)
				);
				default -> List.of();
			};
		}
		if (professionKey.equals(SEAFOOD_SAUCE_BREWER_PROFESSION_KEY)) {
			return switch (level) {
				case 1 -> List.of(
						trade(SpiceFeature.RAW_SHRIMP, 12, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.RAW_SALT, 18, Items.EMERALD, 1, 16, 2),
						trade(SpiceFeature.COARSE_SALT, 16, Items.EMERALD, 1, 16, 2),
						trade(Items.EMERALD, 1, SpiceFeature.SALT, 8, 12, 2),
						trade(Items.EMERALD, 2, SpiceFeature.GLASS_JAR_ITEM, 3, 12, 2)
				);
				case 2 -> List.of(
						trade(SpiceFeature.BOILED_SHRIMP, 10, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.CHILI_PEPPER, 16, Items.EMERALD, 1, 16, 10),
						trade(Items.EMERALD, 1, SpiceFeature.MINCED_GARLIC, 6, 12, 5),
						trade(Items.EMERALD, 2, SpiceFeature.GROUND_CHILI, 6, 12, 5)
				);
				case 3 -> List.of(
						trade(SpiceFeature.DRIED_SHRIMP, 8, Items.EMERALD, 2, 14, 20),
						trade(SpiceFeature.CHILI_SALT, 10, Items.EMERALD, 2, 14, 20),
						trade(Items.EMERALD, 3, SpiceFeature.SHRIMP_CHILI_SALT, 3, 10, 15),
						trade(Items.EMERALD, 2, SpiceFeature.MSG, 4, 12, 10)
				);
				case 4 -> List.of(
						trade(SpiceFeature.RAW_SHRIMP_CHILI_SALT, 8, Items.EMERALD, 2, 12, 30),
						trade(Items.EMERALD, 4, SpiceFeature.FISH_SAUCE_BOTTLE, 1, 8, 20),
						trade(Items.EMERALD, 6, SpiceFeature.FISH_SAUCE_JAR_ITEM, 1, 6, 20),
						trade(Items.EMERALD, 2, SpiceFeature.SQUEEZE_BOTTLE_ITEM, 2, 12, 15)
				);
				case 5 -> List.of(
						trade(SpiceFeature.FISH_SAUCE_BOTTLE, 2, Items.EMERALD, 3, 10, 30),
						trade(SpiceFeature.SHRIMP_CHILI_SALT, 6, Items.EMERALD, 2, 12, 30),
						trade(Items.EMERALD, 6, SpiceFeature.COOKING_POT_ITEM, 1, 6, 25),
						trade(Items.EMERALD, 5, SpiceFeature.FRYING_PAN_ITEM, 1, 6, 25)
				);
				default -> List.of();
			};
		}
		if (professionKey.equals(STREET_TEA_VENDOR_PROFESSION_KEY)) {
			return switch (level) {
				case 1 -> List.of(
						trade(TeaSetFeature.FRESH_TEA_LEAF, 18, Items.EMERALD, 1, 16, 2),
						trade(TeaSetFeature.FRESH_SUNFLOWER_SEEDS, 22, Items.EMERALD, 1, 16, 2),
						trade(Items.EMERALD, 1, TeaSetFeature.PLASTIC_STOOL_RED, 2, 12, 2),
						trade(Items.EMERALD, 2, TeaSetFeature.GLASS_CUP, 3, 12, 2),
						trade(Items.EMERALD, 1, TeaSetFeature.TEACUP, 4, 12, 2)
				);
				case 2 -> List.of(
						trade(TeaSetFeature.DRIED_TEA_LEAVES, 12, Items.EMERALD, 1, 16, 10),
						trade(TeaSetFeature.SUNFLOWER_SEEDS, 16, Items.EMERALD, 1, 16, 10),
						trade(SpiceFeature.PEANUT, 16, Items.EMERALD, 1, 16, 10),
						trade(Items.EMERALD, 2, TeaSetFeature.PLASTIC_TABLE_RED, 1, 10, 5),
						trade(Items.EMERALD, 3, TeaSetFeature.TEA_TRAY, 1, 8, 5)
				);
				case 3 -> List.of(
						trade(SpiceFeature.BOILED_PEANUT, 12, Items.EMERALD, 2, 14, 20),
						trade(SpiceFeature.ROASTED_PEANUT, 10, Items.EMERALD, 2, 14, 20),
						trade(Items.EMERALD, 4, TeaSetFeature.ALUMINUM_TEAPOT, 1, 8, 10),
						trade(Items.EMERALD, 4, TeaSetFeature.WATER_JUG_20L, 1, 6, 10),
						trade(Items.EMERALD, 3, TeaSetFeature.TEA_BOX, 1, 8, 10)
				);
				case 4 -> List.of(
						trade(SpiceFeature.BOILED_CORN, 10, Items.EMERALD, 2, 14, 30),
						trade(SpiceFeature.SCALLION_OIL_ROASTED_CORN, 8, Items.EMERALD, 2, 12, 30),
						trade(Items.EMERALD, 5, TeaSetFeature.THERMOS_FLASK, 1, 6, 20),
						trade(Items.EMERALD, 5, XiangqiFeature.XIANGQI_BOARD, 1, 6, 15)
				);
				case 5 -> List.of(
						trade(SpiceFeature.BOILED_PEANUT_KERNEL, 16, Items.EMERALD, 2, 12, 30),
						trade(Items.EMERALD, 10, TeaSetFeature.TEA_CART, 1, 4, 30),
						trade(Items.EMERALD, 2, TeaSetFeature.GAS_LIGHTER, 1, 10, 20),
						trade(Items.EMERALD, 1, TeaSetFeature.MATCHBOX, 2, 12, 20)
				);
				default -> List.of();
			};
		}
		return List.of();
	}
	*///?}

	@Override
	public void appendCreativeTabItems(CreativeModeTab.Output output) {
		output.accept(TRADING_COUNTER);
		output.accept(SPICE_STALL);
		output.accept(COM_TAM_CABINET);
		output.accept(FRUIT_STAND);
		output.accept(ARTISAN_WORKBENCH);
		output.accept(SAUCE_BARREL_RACK);
		output.accept(TEA_STALL_COUNTER);
	}
}
