//? if fabric && >=26.3 || neoforge && >=26.3 {
package com.condoi.vnmod.compat.jei;

import com.condoi.vnmod.compat.VnModStationRecipes.StationId;
import com.condoi.vnmod.compat.VnModStationRecipes.StationRecipe;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class VnModStationJeiCategory extends AbstractRecipeCategory<StationRecipe> {

	private static final int WIDTH = 152;
	private static final int HEIGHT = 52;

	public VnModStationJeiCategory(
			IRecipeType<StationRecipe> recipeType,
			StationId station,
			IGuiHelper guiHelper
	) {
		super(
				recipeType,
				Component.translatable(station.titleKey()),
				guiHelper.createDrawableItemLike(station.iconItem()),
				WIDTH,
				HEIGHT
		);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, StationRecipe recipe, IFocusGroup focuses) {
		List<List<ItemStack>> inputs = recipe.inputs();
		int inputStartX = inputs.size() == 1 ? 18 : 6;
		for (int i = 0; i < inputs.size() && i < 2; i++) {
			builder.addInputSlot(inputStartX + i * 22, 10)
					.setStandardSlotBackground()
					.addItemStacks(inputs.get(i));
		}

		List<ItemStack> outputs = recipe.outputs();
		int outputStartX = outputs.size() == 1 ? 104 : (outputs.size() == 2 ? 92 : 84);
		for (int i = 0; i < outputs.size() && i < 3; i++) {
			builder.addOutputSlot(outputStartX + i * 22, 10)
					.setOutputSlotBackground()
					.addItemStacks(List.of(outputs.get(i)));
		}
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, StationRecipe recipe, IFocusGroup focuses) {
		builder.addRecipeArrow().setPosition(54, 10);
		if (recipe.noteKey() != null && !recipe.noteKey().isEmpty()) {
			builder.addText(Component.translatable(recipe.noteKey()), WIDTH - 8, 12)
					.setPosition(4, 36)
					.setColor(0xFF555555);
		}
	}
}
//? }
