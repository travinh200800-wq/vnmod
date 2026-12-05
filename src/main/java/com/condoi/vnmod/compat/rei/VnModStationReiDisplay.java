//? if fabric && >=26.3 || neoforge && >=26.3 {
package com.condoi.vnmod.compat.rei;

import com.condoi.vnmod.compat.VnModStationRecipes.StationRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class VnModStationReiDisplay implements Display {

	private final CategoryIdentifier<VnModStationReiDisplay> categoryId;
	private final StationRecipe recipe;
	private final List<EntryIngredient> inputs;
	private final List<EntryIngredient> outputs;

	public VnModStationReiDisplay(CategoryIdentifier<VnModStationReiDisplay> categoryId, StationRecipe recipe) {
		this.categoryId = categoryId;
		this.recipe = recipe;

		List<EntryIngredient> inList = new ArrayList<>();
		for (List<ItemStack> slotStacks : recipe.inputs()) {
			inList.add(EntryIngredients.ofItemStacks(slotStacks));
		}
		this.inputs = List.copyOf(inList);

		List<EntryIngredient> outList = new ArrayList<>();
		for (ItemStack outStack : recipe.outputs()) {
			outList.add(EntryIngredients.of(outStack));
		}
		this.outputs = List.copyOf(outList);
	}

	public StationRecipe recipe() {
		return recipe;
	}

	@Override
	public List<EntryIngredient> getInputEntries() {
		return inputs;
	}

	@Override
	public List<EntryIngredient> getOutputEntries() {
		return outputs;
	}

	@Override
	public CategoryIdentifier<?> getCategoryIdentifier() {
		return categoryId;
	}

	@Override
	public Optional<Identifier> getDisplayLocation() {
		return Optional.empty();
	}

	@Override
	public @Nullable DisplaySerializer<? extends Display> getSerializer() {
		return null;
	}
}
//? }
