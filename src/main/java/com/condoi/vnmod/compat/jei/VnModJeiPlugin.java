//? if <=1.21.1 || (fabric || neoforge) && (==1.21.5 || ==1.21.8 || ==1.21.11 || ==26.1.2 || ==26.2 || >=26.3) {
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
import net.minecraft.world.item.ItemStack;
*///?}
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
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
}
//? }
