//? if jei {
package com.condoi.vnmod.compat.jei;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.compat.VnModStationRecipes;
import com.condoi.vnmod.compat.VnModStationRecipes.StationId;
import com.condoi.vnmod.compat.VnModStationRecipes.StationRecipe;
import java.util.EnumMap;
import java.util.Map;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
//? if >=1.21.11 {
import mezz.jei.api.recipe.types.IRecipeType;
//?} else {
/*import mezz.jei.api.recipe.RecipeType;
*///?}
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

@JeiPlugin
public final class VnModJeiPlugin implements IModPlugin {

	private static final Identifier UID = Identifier.fromNamespaceAndPath(VnMod.MOD_ID, "jei_plugin");
	//? if >=1.21.11 {
	private static final Map<StationId, IRecipeType<StationRecipe>> TYPES = new EnumMap<>(StationId.class);

	static {
		for (StationId station : StationId.values()) {
			TYPES.put(station, IRecipeType.create(VnMod.MOD_ID, station.path(), StationRecipe.class));
		}
	}
	//?} else {
	/*private static final Map<StationId, RecipeType<StationRecipe>> TYPES = new EnumMap<>(StationId.class);

	static {
		for (StationId station : StationId.values()) {
			TYPES.put(station, RecipeType.create(VnMod.MOD_ID, station.path(), StationRecipe.class));
		}
	}
	*///?}

	@Override
	public Identifier getPluginUid() {
		return UID;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
		for (StationId station : StationId.values()) {
			registration.addRecipeCategories(new VnModStationJeiCategory(TYPES.get(station), station, guiHelper));
		}
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		for (StationId station : StationId.values()) {
			registration.addRecipes(TYPES.get(station), VnModStationRecipes.getRecipes(station));
		}
		registerItemInfos(registration);
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		for (StationId station : StationId.values()) {
			//? if >=1.21.11 {
			IRecipeType<StationRecipe> type = TYPES.get(station);
			for (ItemLike workstation : VnModStationRecipes.getWorkstations(station)) {
				registration.addCraftingStation(type, workstation);
			}
			//?} else {
			/*RecipeType<StationRecipe> type = TYPES.get(station);
			for (ItemLike workstation : VnModStationRecipes.getWorkstations(station)) {
				registration.addRecipeCatalyst(new ItemStack(workstation), type);
			}
			*///?}
		}
	}

	private static void registerItemInfos(IRecipeRegistration registration) {
		// Key workstations & signature items
		addInfo(registration, "vnmod:fish_sauce_jar", "jei.vnmod.info.fish_sauce_jar");
		addInfo(registration, "vnmod:com_tam_suon_bi_cha", "jei.vnmod.info.com_tam_suon_bi_cha");
		addInfo(registration, "vnmod:plastic_plate", "jei.vnmod.info.plastic_plate");
		addInfo(registration, "vnmod:plate", "jei.vnmod.info.plate");
		addInfo(registration, "vnmod:meatloaf_bowl", "jei.vnmod.info.meatloaf_bowl");
		addInfo(registration, "vnmod:glass_cup", "jei.vnmod.info.glass_cup");
		addInfo(registration, "vnmod:tea_cart", "jei.vnmod.info.tea_cart");
		addInfo(registration, "vnmod:water_jug_20l", "jei.vnmod.info.water_jug_20l");

		// Natural salt ore & river shrimp
		addInfo(registration, "vnmod:salt_ore", "jei.vnmod.info.salt_ore");
		addInfo(registration, "vnmod:deepslate_salt_ore", "jei.vnmod.info.salt_ore");
		addInfo(registration, "vnmod:raw_salt", "jei.vnmod.info.raw_salt");
		addInfo(registration, "vnmod:raw_shrimp", "jei.vnmod.info.raw_shrimp");

		// Wild spices & vegetables
		addInfo(registration, "vnmod:chili_pepper", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:garlic", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:shallot", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:scallion", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:chives", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:ginger", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:galangal", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:turmeric", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:lemongrass", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:lemongrass_leaf", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:cucumber", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:tomato", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:corn", "jei.vnmod.info.wild_spices");
		addInfo(registration, "vnmod:wood_ear_mushroom", "jei.vnmod.info.wood_ear_mushroom");

		// Pepper vines
		addInfo(registration, "vnmod:green_peppercorn", "jei.vnmod.info.pepper_vine");
		addInfo(registration, "vnmod:red_peppercorn", "jei.vnmod.info.pepper_vine");
		addInfo(registration, "vnmod:pink_peppercorn", "jei.vnmod.info.pepper_vine");

		// Rice, beans, peanuts, arrowroot & sweet potatoes
		addInfo(registration, "vnmod:rice_panicle", "jei.vnmod.info.rice_panicle");
		addInfo(registration, "vnmod:soybean", "jei.vnmod.info.beans_peanuts");
		addInfo(registration, "vnmod:mung_bean", "jei.vnmod.info.beans_peanuts");
		addInfo(registration, "vnmod:red_bean", "jei.vnmod.info.beans_peanuts");
		addInfo(registration, "vnmod:black_bean", "jei.vnmod.info.beans_peanuts");
		addInfo(registration, "vnmod:peanut", "jei.vnmod.info.beans_peanuts");
		addInfo(registration, "vnmod:arrowroot", "jei.vnmod.info.arrowroot");
		addInfo(registration, "vnmod:white_sweet_potato", "jei.vnmod.info.sweet_potato");
		addInfo(registration, "vnmod:yellow_sweet_potato", "jei.vnmod.info.sweet_potato");
		addInfo(registration, "vnmod:purple_sweet_potato", "jei.vnmod.info.sweet_potato");
		addInfo(registration, "vnmod:honey_sweet_potato", "jei.vnmod.info.sweet_potato");
		addInfo(registration, "vnmod:sweet_potato_leaves", "jei.vnmod.info.sweet_potato");

		// Fruit trees (Mango & Lime)
		addInfo(registration, "vnmod:green_mango", "jei.vnmod.info.mango_tree");
		addInfo(registration, "vnmod:ripe_mango", "jei.vnmod.info.mango_tree");
		addInfo(registration, "vnmod:mango_log", "jei.vnmod.info.mango_tree");
		addInfo(registration, "vnmod:stripped_mango_log", "jei.vnmod.info.mango_tree");
		addInfo(registration, "vnmod:mango_leaves", "jei.vnmod.info.mango_tree");
		addInfo(registration, "vnmod:lime", "jei.vnmod.info.lime_tree");
		addInfo(registration, "vnmod:lime_leaf", "jei.vnmod.info.lime_tree");
		addInfo(registration, "vnmod:lime_sapling", "jei.vnmod.info.lime_tree");

		// Tea & Tobacco leaves
		addInfo(registration, "vnmod:fresh_tea_leaf", "jei.vnmod.info.tea_tobacco");
		addInfo(registration, "vnmod:tea_seeds", "jei.vnmod.info.tea_tobacco");
		addInfo(registration, "vnmod:fresh_tobacco_leaf", "jei.vnmod.info.tea_tobacco");
		addInfo(registration, "vnmod:tobacco_seeds", "jei.vnmod.info.tea_tobacco");
		addInfo(registration, "vnmod:fresh_rustic_tobacco_leaf", "jei.vnmod.info.tea_tobacco");
		addInfo(registration, "vnmod:rustic_tobacco_seeds", "jei.vnmod.info.tea_tobacco");

		// Coconut tree, wood, thatch & coconut processing
		addInfo(registration, "vnmod:green_coconut", "jei.vnmod.info.coconut_tree");
		addInfo(registration, "vnmod:medium_coconut", "jei.vnmod.info.coconut_tree");
		addInfo(registration, "vnmod:coconut", "jei.vnmod.info.coconut_tree");
		addInfo(registration, "vnmod:coconut_log", "jei.vnmod.info.coconut_tree");
		addInfo(registration, "vnmod:stripped_coconut_log", "jei.vnmod.info.coconut_tree");
		addInfo(registration, "vnmod:coconut_leaves", "jei.vnmod.info.coconut_tree");
		addInfo(registration, "vnmod:coconut_sapling", "jei.vnmod.info.coconut_tree");
		addInfo(registration, "vnmod:coconut_leaf_block", "jei.vnmod.info.coconut_thatch");
		addInfo(registration, "vnmod:coconut_grater", "jei.vnmod.info.coconut_grater");
		addInfo(registration, "vnmod:coconut_milk_press", "jei.vnmod.info.coconut_milk_press");
		addInfo(registration, "vnmod:halved_coconut", "jei.vnmod.info.coconut_grater");
		addInfo(registration, "vnmod:grated_coconut", "jei.vnmod.info.coconut_milk_press");
		addInfo(registration, "vnmod:coconut_shell", "jei.vnmod.info.coconut_grater");
		addInfo(registration, "vnmod:coconut_pulp", "jei.vnmod.info.coconut_milk_press");

		// Pandan & Banh Tet
		addInfo(registration, "vnmod:pandan_plant", "jei.vnmod.info.pandan_plant");
		addInfo(registration, "vnmod:pandan_leaf", "jei.vnmod.info.pandan_plant");
		addInfo(registration, "vnmod:banh_tet_mat", "jei.vnmod.info.banh_tet_mat");
		addInfo(registration, "vnmod:banh_tet_pot", "jei.vnmod.info.banh_tet_pot");
		addInfo(registration, "vnmod:raw_banh_tet", "jei.vnmod.info.banh_tet_pot");
		addInfo(registration, "vnmod:banh_tet", "jei.vnmod.info.banh_tet");
		addInfo(registration, "vnmod:banh_tet_slice", "jei.vnmod.info.banh_tet");
		addInfo(registration, "vnmod:dong_leaf_plant", "jei.vnmod.info.dong_leaf");
		addInfo(registration, "vnmod:dong_leaf", "jei.vnmod.info.dong_leaf");
		addInfo(registration, "vnmod:banh_chung_mold", "jei.vnmod.info.banh_chung_mold");
		addInfo(registration, "vnmod:raw_banh_chung", "jei.vnmod.info.banh_tet_pot");
		addInfo(registration, "vnmod:banh_chung", "jei.vnmod.info.banh_chung");
		addInfo(registration, "vnmod:banh_chung_piece", "jei.vnmod.info.banh_chung");
		addInfo(registration, "vnmod:pandan_shoot", "jei.vnmod.info.pandan_plant");
		addInfo(registration, "vnmod:glutinous_rice_seeds", "jei.vnmod.info.glutinous_rice");
		addInfo(registration, "vnmod:glutinous_rice_panicle", "jei.vnmod.info.glutinous_rice");
		addInfo(registration, "vnmod:glutinous_rice", "jei.vnmod.info.glutinous_rice");
		addInfo(registration, "vnmod:rice_sack", "jei.vnmod.info.rice_sack");
		addInfo(registration, "vnmod:glass_jar", "jei.vnmod.info.glass_jar");
		addInfo(registration, "vnmod:squeeze_bottle", "jei.vnmod.info.glass_jar");
		addInfo(registration, "vnmod:bamboo_pipe", "jei.vnmod.info.bamboo_pipe");
		addInfo(registration, "vnmod:tobacco_jar", "jei.vnmod.info.bamboo_pipe");
		addInfo(registration, "vnmod:trading_counter", "jei.vnmod.info.villager_stalls");
		addInfo(registration, "vnmod:spice_stall", "jei.vnmod.info.villager_stalls");
		addInfo(registration, "vnmod:com_tam_cabinet", "jei.vnmod.info.villager_stalls");
		addInfo(registration, "vnmod:fruit_stand", "jei.vnmod.info.villager_stalls");
		addInfo(registration, "vnmod:artisan_workbench", "jei.vnmod.info.villager_stalls");
		addInfo(registration, "vnmod:sauce_barrel_rack", "jei.vnmod.info.villager_stalls");
		addInfo(registration, "vnmod:tea_stall_counter", "jei.vnmod.info.villager_stalls");

		// Burnt & butchered helpers
		addInfo(registration, "vnmod:burnt_corn", "jei.vnmod.info.burnt_food");
		addInfo(registration, "vnmod:burnt_sweet_potato", "jei.vnmod.info.burnt_food");
	}

	private static void addInfo(IRecipeRegistration registration, String itemId, String langKey) {
		Item item = VnModStationRecipes.lookupItem(itemId);
		if (item != null && item != Items.AIR) {
			registration.addItemStackInfo(new ItemStack(item), Component.translatable(langKey));
		}
	}
}
//? }
