//? if fabric && >=26.3 || neoforge && >=26.3 {
package com.condoi.vnmod.compat.rei;

import com.condoi.vnmod.VnMod;
import com.condoi.vnmod.compat.VnModStationRecipes;
import com.condoi.vnmod.compat.VnModStationRecipes.StationId;
import com.condoi.vnmod.compat.VnModStationRecipes.StationRecipe;
import java.util.EnumMap;
import java.util.Map;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.world.level.ItemLike;

//? if neoforge {
/*@me.shedaniel.rei.forge.REIPluginClient*/
//? }
public final class VnModReiPlugin implements REIClientPlugin {

	private static final Map<StationId, CategoryIdentifier<VnModStationReiDisplay>> CATEGORIES = new EnumMap<>(StationId.class);

	static {
		for (StationId station : StationId.values()) {
			CATEGORIES.put(station, CategoryIdentifier.of(VnMod.MOD_ID, station.path()));
		}
	}

	@Override
	public void registerCategories(CategoryRegistry registry) {
		for (StationId station : StationId.values()) {
			CategoryIdentifier<VnModStationReiDisplay> id = CATEGORIES.get(station);
			registry.add(new VnModStationReiCategory(id, station));
			for (ItemLike workstation : VnModStationRecipes.getWorkstations(station)) {
				registry.addWorkstations(id, EntryStacks.of(workstation));
			}
		}
	}

	@Override
	public void registerDisplays(DisplayRegistry registry) {
		for (StationId station : StationId.values()) {
			CategoryIdentifier<VnModStationReiDisplay> id = CATEGORIES.get(station);
			for (StationRecipe recipe : VnModStationRecipes.getRecipes(station)) {
				registry.add(new VnModStationReiDisplay(id, recipe));
			}
		}
	}
}
//? }
