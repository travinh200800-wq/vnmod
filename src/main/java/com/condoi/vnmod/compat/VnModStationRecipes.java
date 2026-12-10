package com.condoi.vnmod.compat;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.item.BastingBrushItem;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import com.condoi.vnmod.feature.spice.item.RoastedRiceItem;
import com.condoi.vnmod.feature.spice.item.SqueezeBottleItem;
import com.condoi.vnmod.feature.spice.item.TofuItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.trader.TraderFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Central JSON recipe registry for all 17 VNMOD custom workstations & preparation guides:
 *   src/main/resources/data/vnmod/station_recipes/<station>.json
 */
public final class VnModStationRecipes {

	private static final Logger LOGGER = LoggerFactory.getLogger("vnmod-recipes");
	private static final Map<StationId, List<StationRecipe>> CACHE = new EnumMap<>(StationId.class);

	public enum StationId {
		CUTTING_BOARD("cutting_board", "jei.vnmod.category.cutting_board", () -> SpiceFeature.WOODEN_CUTTING_BOARD),
		FRYING_PAN("frying_pan", "jei.vnmod.category.frying_pan", () -> SpiceFeature.FRYING_PAN),
		RICE_MORTAR("rice_mortar", "jei.vnmod.category.rice_mortar", () -> SpiceFeature.RICE_MORTAR),
		GRINDING_MILL("grinding_mill", "jei.vnmod.category.grinding_mill", () -> SpiceFeature.GRINDING_MILL),
		DRYING_TRAY("drying_tray", "jei.vnmod.category.drying_tray", () -> TeaSetFeature.DRYING_TRAY),
		COOKING_POT("cooking_pot", "jei.vnmod.category.cooking_pot", () -> SpiceFeature.COOKING_POT),
		FIREWOOD_PILE("firewood_pile", "jei.vnmod.category.firewood_pile", () -> SpiceFeature.FIREWOOD_PILE),
		FISH_SAUCE_JAR("fish_sauce_jar", "jei.vnmod.category.fish_sauce_jar", () -> SpiceFeature.FISH_SAUCE_JAR_ITEM),
		TOFU_PRESS("tofu_press", "jei.vnmod.category.tofu_press", () -> SpiceFeature.TOFU_PRESS_ITEM),
		COCONUT_GRATER("coconut_grater", "jei.vnmod.category.coconut_grater", () -> SpiceFeature.COCONUT_GRATER_ITEM),
		COCONUT_MILK_PRESS("coconut_milk_press", "jei.vnmod.category.coconut_milk_press", () -> SpiceFeature.COCONUT_MILK_PRESS_ITEM),
		BANH_TET_MAT("banh_tet_mat", "jei.vnmod.category.banh_tet_mat", () -> SpiceFeature.BANH_TET_MAT_ITEM),
		BANH_TET_POT("banh_tet_pot", "jei.vnmod.category.banh_tet_pot", () -> SpiceFeature.BANH_TET_POT_ITEM),
		BANH_TET("banh_tet", "jei.vnmod.category.banh_tet", () -> SpiceFeature.BANH_TET),
		BANH_CHUNG_MOLD("banh_chung_mold", "jei.vnmod.category.banh_chung_mold", () -> SpiceFeature.BANH_CHUNG_MOLD_ITEM),
		BANH_CHUNG("banh_chung", "jei.vnmod.category.banh_chung", () -> SpiceFeature.BANH_CHUNG),
		PANDAN_PLANT("pandan_plant", "jei.vnmod.category.pandan_plant", () -> SpiceFeature.PANDAN_PLANT_ITEM),
		COCONUT_TREE("coconut_tree", "jei.vnmod.category.coconut_tree", () -> SpiceFeature.COCONUT_SAPLING_ITEM),
		DONG_LEAF_PLANT("dong_leaf_plant", "jei.vnmod.category.dong_leaf_plant", () -> SpiceFeature.DONG_LEAF_PLANT_ITEM),
		BANANA_TREE("banana_tree", "jei.vnmod.category.banana_tree", () -> SpiceFeature.BANANA_SAPLING_ITEM),
		MANGO_TREE("mango_tree", "jei.vnmod.category.mango_tree", () -> SpiceFeature.MANGO_SAPLING_ITEM),
		LIME_TREE("lime_tree", "jei.vnmod.category.lime_tree", () -> SpiceFeature.LIME_SAPLING),
		RICE_SACK("rice_sack", "jei.vnmod.category.rice_sack", () -> SpiceFeature.RICE_SACK_ITEM),
		GLASS_JAR("glass_jar", "jei.vnmod.category.glass_jar", () -> SpiceFeature.GLASS_JAR_ITEM),
		BAMBOO_PIPE("bamboo_pipe", "jei.vnmod.category.bamboo_pipe", () -> TobaccoFeature.BAMBOO_PIPE),
		VILLAGER_STALLS("villager_stalls", "jei.vnmod.category.villager_stalls", () -> TraderFeature.TRADING_COUNTER),
		CHARCOAL_GRILL("charcoal_grill", "jei.vnmod.category.charcoal_grill", () -> SpiceFeature.CHARCOAL_GRILL),
		STEAMER("steamer", "jei.vnmod.category.steamer", () -> SpiceFeature.STEAMER_ITEM),
		RICE_PAPER_STEAMER("rice_paper_steamer", "jei.vnmod.category.rice_paper_steamer", () -> SpiceFeature.STEAMER_CLOTH),
		RICE_PAPER_RACK("rice_paper_rack", "jei.vnmod.category.rice_paper_rack", () -> SpiceFeature.RICE_PAPER_RACK),
		MEATLOAF_BOWL("meatloaf_bowl", "jei.vnmod.category.meatloaf_bowl", () -> SpiceFeature.MEATLOAF_BOWL_ITEM),
		SMOKING_RACK("smoking_rack", "jei.vnmod.category.smoking_rack", () -> SpiceFeature.SMOKING_RACK_ITEM),
		PEELER_KNIFE("peeler_knife", "jei.vnmod.category.peeler_knife", () -> SpiceFeature.PEELER_KNIFE),
		COM_TAM_PLATE("com_tam_plate", "jei.vnmod.category.com_tam_plate", () -> SpiceFeature.PLASTIC_PLATE_ITEM),
		TEA_DRINKS("tea_drinks", "jei.vnmod.category.tea_drinks", () -> TeaSetFeature.GLASS_CUP);

		private final String path;
		private final String titleKey;
		private final Supplier<ItemLike> iconSupplier;

		StationId(String path, String titleKey, Supplier<ItemLike> iconSupplier) {
			this.path = path;
			this.titleKey = titleKey;
			this.iconSupplier = iconSupplier;
		}

		public String path() {
			return path;
		}

		public String titleKey() {
			return titleKey;
		}

		public ItemLike iconItem() {
			return iconSupplier.get();
		}
	}

	public record StationRecipe(
			String id,
			List<List<ItemStack>> inputs,
			List<ItemStack> outputs,
			String noteKey
	) {}

	private VnModStationRecipes() {}

	public static List<ItemLike> getWorkstations(StationId station) {
		return switch (station) {
			case CUTTING_BOARD -> List.of(
					SpiceFeature.WOODEN_CUTTING_BOARD,
					SpiceFeature.ROUND_WOODEN_CUTTING_BOARD,
					SpiceFeature.PLASTIC_CUTTING_BOARD,
					TeaSetFeature.TEA_CART
			);
			case FRYING_PAN -> List.of(SpiceFeature.FRYING_PAN, TeaSetFeature.TEA_CART);
			case RICE_MORTAR -> List.of(SpiceFeature.RICE_MORTAR);
			case GRINDING_MILL -> List.of(SpiceFeature.GRINDING_MILL);
			case DRYING_TRAY -> List.of(TeaSetFeature.DRYING_TRAY);
			case COOKING_POT -> List.of(SpiceFeature.COOKING_POT);
			case FIREWOOD_PILE -> List.of(SpiceFeature.FIREWOOD_PILE, TeaSetFeature.TEA_CART);
			case FISH_SAUCE_JAR -> List.of(SpiceFeature.FISH_SAUCE_JAR_ITEM, SpiceFeature.FISH_SAUCE_BOTTLE);
			case TOFU_PRESS -> List.of(SpiceFeature.TOFU_PRESS_ITEM);
			case COCONUT_GRATER -> List.of(SpiceFeature.COCONUT_GRATER_ITEM);
			case COCONUT_MILK_PRESS -> List.of(SpiceFeature.COCONUT_MILK_PRESS_ITEM);
			case BANH_TET_MAT -> List.of(SpiceFeature.BANH_TET_MAT_ITEM);
			case BANH_TET_POT -> List.of(SpiceFeature.BANH_TET_POT_ITEM);
			case BANH_TET -> List.of(SpiceFeature.BANH_TET);
			case BANH_CHUNG_MOLD -> List.of(SpiceFeature.BANH_CHUNG_MOLD_ITEM);
			case BANH_CHUNG -> List.of(SpiceFeature.BANH_CHUNG);
			case PANDAN_PLANT -> List.of(SpiceFeature.PANDAN_PLANT_ITEM, SpiceFeature.PANDAN_SHOOT);
			case COCONUT_TREE -> List.of(SpiceFeature.COCONUT_SAPLING_ITEM, SpiceFeature.COCONUT_LOG_ITEM, SpiceFeature.COCONUT_LEAVES_ITEM);
			case DONG_LEAF_PLANT -> List.of(SpiceFeature.DONG_LEAF_PLANT_ITEM);
			case BANANA_TREE -> List.of(SpiceFeature.BANANA_SAPLING_ITEM);
			case MANGO_TREE -> List.of(SpiceFeature.MANGO_SAPLING_ITEM);
			case LIME_TREE -> List.of(SpiceFeature.LIME_SAPLING);
			case RICE_SACK -> List.of(SpiceFeature.RICE_SACK_ITEM);
			case GLASS_JAR -> List.of(SpiceFeature.GLASS_JAR_ITEM, SpiceFeature.SQUEEZE_BOTTLE_ITEM);
			case BAMBOO_PIPE -> List.of(TobaccoFeature.BAMBOO_PIPE, TobaccoFeature.TOBACCO_JAR);
			case VILLAGER_STALLS -> List.of(
					TraderFeature.TRADING_COUNTER,
					TraderFeature.SPICE_STALL,
					TraderFeature.COM_TAM_CABINET,
					TraderFeature.FRUIT_STAND,
					TraderFeature.ARTISAN_WORKBENCH,
					TraderFeature.SAUCE_BARREL_RACK,
					TraderFeature.TEA_STALL_COUNTER
			);
			case CHARCOAL_GRILL -> List.of(SpiceFeature.CHARCOAL_GRILL);
			case STEAMER -> List.of(SpiceFeature.STEAMER_ITEM, SpiceFeature.COOKING_POT);
			case RICE_PAPER_STEAMER -> List.of(SpiceFeature.STEAMER_CLOTH, SpiceFeature.COOKING_POT);
			case RICE_PAPER_RACK -> List.of(SpiceFeature.RICE_PAPER_RACK);
			case MEATLOAF_BOWL -> List.of(SpiceFeature.MEATLOAF_BOWL_ITEM);
			case SMOKING_RACK -> List.of(SpiceFeature.SMOKING_RACK_ITEM);
			case PEELER_KNIFE -> List.of(
					SpiceFeature.PEELER_KNIFE,
					SpiceFeature.SMALL_KITCHEN_KNIFE,
					SpiceFeature.SLICING_KNIFE,
					SpiceFeature.CLEAVER_KNIFE
			);
			case COM_TAM_PLATE -> List.of(SpiceFeature.PLASTIC_PLATE_ITEM, TeaSetFeature.PLATE);
			case TEA_DRINKS -> List.of(
					TeaSetFeature.GLASS_CUP,
					TeaSetFeature.ALUMINUM_TEAPOT,
					TeaSetFeature.WATER_JUG_20L,
					TeaSetFeature.THERMOS_FLASK,
					TeaSetFeature.TEACUP,
					TeaSetFeature.TEA_TRAY,
					TeaSetFeature.TEA_BOX,
					TeaSetFeature.TEA_CART
			);
		};
	}

	public static void clearCache() {
		CACHE.clear();
	}

	public static List<StationRecipe> getRecipes(StationId station) {
		return CACHE.computeIfAbsent(station, VnModStationRecipes::loadFromJson);
	}

	public static StationRecipe findFirstMatch(StationId station, ItemStack primaryInput) {
		if (primaryInput.isEmpty()) {
			return null;
		}
		for (StationRecipe recipe : getRecipes(station)) {
			if (recipe.inputs().isEmpty()) {
				continue;
			}
			for (ItemStack candidate : recipe.inputs().get(0)) {
				if (matchesInput(primaryInput, candidate)) {
					return recipe;
				}
			}
		}
		return null;
	}

	private static boolean matchesInput(ItemStack actual, ItemStack candidate) {
		if (!actual.is(candidate.getItem())) {
			return false;
		}
		if (actual.is(SpiceFeature.ROASTED_RICE)) {
			return RoastedRiceItem.getState(actual) == RoastedRiceItem.getState(candidate);
		}
		if (actual.is(SpiceFeature.GLASS_JAR_ITEM)) {
			return KitchenJarItem.getContents(actual) == KitchenJarItem.getContents(candidate);
		}
		if (actual.is(SpiceFeature.BASTING_BRUSH)) {
			return BastingBrushItem.isCoated(actual) == BastingBrushItem.isCoated(candidate);
		}
		return true;
	}

	private static List<StationRecipe> loadFromJson(StationId station) {
		String resourcePath = "/data/vnmod/station_recipes/" + station.path() + ".json";
		List<StationRecipe> result = new ArrayList<>();
		try (InputStream stream = VnModStationRecipes.class.getResourceAsStream(resourcePath)) {
			if (stream == null) {
				LOGGER.warn("Missing station recipe JSON: {}", resourcePath);
				return result;
			}
			try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
				JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
				JsonArray recipesArr = root.getAsJsonArray("recipes");
				if (recipesArr == null) {
					return result;
				}
				for (JsonElement elem : recipesArr) {
					if (!elem.isJsonObject()) {
						continue;
					}
					StationRecipe parsed = parseRecipe(elem.getAsJsonObject());
					if (parsed != null) {
						result.add(parsed);
					}
				}
			}
		} catch (Exception e) {
			LOGGER.error("Failed to load station recipes from {}", resourcePath, e);
		}
		return List.copyOf(result);
	}

	private static StationRecipe parseRecipe(JsonObject obj) {
		String id = obj.has("id") ? obj.get("id").getAsString() : "unnamed";
		String note = obj.has("note") ? obj.get("note").getAsString() : "";

		List<List<ItemStack>> inputs = new ArrayList<>();
		JsonArray inArr = obj.getAsJsonArray("inputs");
		if (inArr != null) {
			for (JsonElement slotElem : inArr) {
				List<ItemStack> slotStacks = new ArrayList<>();
				if (slotElem.isJsonArray()) {
					for (JsonElement alt : slotElem.getAsJsonArray()) {
						ItemStack st = parseStack(alt);
						if (!st.isEmpty()) {
							slotStacks.add(st);
						}
					}
				} else {
					ItemStack st = parseStack(slotElem);
					if (!st.isEmpty()) {
						slotStacks.add(st);
					}
				}
				if (!slotStacks.isEmpty()) {
					inputs.add(List.copyOf(slotStacks));
				}
			}
		}

		List<ItemStack> outputs = new ArrayList<>();
		JsonArray outArr = obj.getAsJsonArray("outputs");
		if (outArr != null) {
			for (JsonElement outElem : outArr) {
				ItemStack st = parseStack(outElem);
				if (!st.isEmpty()) {
					outputs.add(st);
				}
			}
		}

		if (inputs.isEmpty() || outputs.isEmpty()) {
			return null;
		}
		return new StationRecipe(id, List.copyOf(inputs), List.copyOf(outputs), note);
	}

	private static ItemStack parseStack(JsonElement elem) {
		if (elem == null || elem.isJsonNull()) {
			return ItemStack.EMPTY;
		}
		String itemId;
		int count = 1;
		String state = null;
		if (elem.isJsonPrimitive()) {
			itemId = elem.getAsString();
		} else if (elem.isJsonObject()) {
			JsonObject obj = elem.getAsJsonObject();
			if (!obj.has("item")) {
				return ItemStack.EMPTY;
			}
			itemId = obj.get("item").getAsString();
			count = obj.has("count") ? Math.max(1, obj.get("count").getAsInt()) : 1;
			state = obj.has("state") ? obj.get("state").getAsString() : null;
		} else {
			return ItemStack.EMPTY;
		}

		Item item = lookupItem(itemId);
		if (item == null || item == Items.AIR) {
			LOGGER.warn("Unknown item in station recipe JSON: {}", itemId);
			return ItemStack.EMPTY;
		}

		if (state != null) {
			if (item == SpiceFeature.ROASTED_RICE) {
				return switch (state) {
					case "hot" -> RoastedRiceItem.createHot(count);
					case "burnt" -> RoastedRiceItem.createBurnt(count);
					default -> RoastedRiceItem.createCooled(count);
				};
			}
			if (item == SpiceFeature.GLASS_JAR_ITEM) {
				ItemStack jar = switch (state) {
					case "oil" -> KitchenJarItem.createOilJar(KitchenJarItem.OIL_MAX_USES);
					case "scallion_oil" -> KitchenJarItem.createScallionOilJar(KitchenJarItem.SCALLION_OIL_MAX_USES);
					case "shrimp_paste" -> KitchenJarItem.createShrimpPasteJar(KitchenJarItem.SHRIMP_PASTE_MAX_USES);
					case "soy_milk" -> KitchenJarItem.createSoyMilkJar(KitchenJarItem.SOY_MILK_MAX_USES);
					case "chili_sauce" -> KitchenJarItem.createChiliSauceJar(KitchenJarItem.CHILI_SAUCE_MAX_USES);
					case "chili_salt" -> KitchenJarItem.createChiliSaltJar(KitchenJarItem.CHILI_SALT_MAX_USES);
					case "shrimp_chili_salt" -> KitchenJarItem.createShrimpChiliSaltJar(KitchenJarItem.SHRIMP_CHILI_SALT_MAX_USES);
					case "coconut_milk" -> KitchenJarItem.createCoconutMilkJar(KitchenJarItem.COCONUT_MILK_MAX_USES);
					default -> new ItemStack(item, count);
				};
				jar.setCount(count);
				return jar;
			}
			if (item == SpiceFeature.SQUEEZE_BOTTLE_ITEM) {
				ItemStack bottle = switch (state) {
					case "chili_sauce" -> SqueezeBottleItem.createChiliSauceBottle(SqueezeBottleItem.CHILI_SAUCE_MAX_USES);
					default -> new ItemStack(item, count);
				};
				bottle.setCount(count);
				return bottle;
			}
			if (item == TeaSetFeature.GLASS_CUP.asItem()) {
				ItemStack cup = switch (state) {
					case "ice_only" -> GlassCupItem.createStack(3, GlassLiquid.NONE);
					case "water" -> GlassCupItem.createStack(0, GlassLiquid.WATER);
					case "iced_water" -> GlassCupItem.createStack(3, GlassLiquid.WATER);
					case "sugar" -> GlassCupItem.createStack(0, GlassLiquid.SUGAR);
					case "iced_sugar" -> GlassCupItem.createStack(3, GlassLiquid.SUGAR);
					case "tea" -> GlassCupItem.createStack(0, GlassLiquid.TEA);
					case "iced_tea" -> GlassCupItem.createStack(3, GlassLiquid.TEA);
					case "sweet_tea" -> GlassCupItem.createStack(0, GlassLiquid.SWEET_TEA);
					case "iced_sweet_tea" -> GlassCupItem.createStack(3, GlassLiquid.SWEET_TEA);
					case "hot_soy_milk" -> GlassCupItem.createStack(0, GlassLiquid.HOT_SOY_MILK);
					case "cold_soy_milk" -> GlassCupItem.createStack(3, GlassLiquid.COLD_SOY_MILK);
					default -> new ItemStack(item, count);
				};
				cup.setCount(count);
				return cup;
			}
			if (item == SpiceFeature.TOFU && "fried".equals(state)) {
				return TofuItem.createFried(count);
			}
			if (item == SpiceFeature.BASTING_BRUSH && "coated".equals(state)) {
				ItemStack brush = new ItemStack(item, count);
				BastingBrushItem.setUses(brush, BastingBrushItem.MAX_USES);
				return brush;
			}
		}
		return new ItemStack(item, count);
	}

	public static Item lookupItem(String idStr) {
		Identifier id = Identifier.parse(idStr);
		//? if >=1.21.2 {
		return BuiltInRegistries.ITEM.getValue(id);
		//?} else {
		/*return BuiltInRegistries.ITEM.get(id);
		*///?}
	}
}
