//? if fabric && >=26.3 || neoforge && >=26.3 {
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
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;

@JeiPlugin
public final class VnModJeiPlugin implements IModPlugin {

	private static final Identifier UID = Identifier.fromNamespaceAndPath(VnMod.MOD_ID, "jei_plugin");
	private static final Map<StationId, IRecipeType<StationRecipe>> TYPES = new EnumMap<>(StationId.class);

	static {
		for (StationId station : StationId.values()) {
			TYPES.put(station, IRecipeType.create(VnMod.MOD_ID, station.path(), StationRecipe.class));
		}
	}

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
			IRecipeType<StationRecipe> type = TYPES.get(station);
			for (ItemLike workstation : VnModStationRecipes.getWorkstations(station)) {
				registration.addCraftingStation(type, workstation);
			}
		}
	}
}
//? }
