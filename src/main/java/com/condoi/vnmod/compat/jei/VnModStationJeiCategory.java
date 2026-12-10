//? if jei {
package com.condoi.vnmod.compat.jei;

import com.condoi.vnmod.compat.VnModStationRecipes.StationId;
import com.condoi.vnmod.compat.VnModStationRecipes.StationRecipe;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.11 {
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
//?} else {
/*import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
*///?}

//? if >=1.21.11 {
public final class VnModStationJeiCategory extends AbstractRecipeCategory<StationRecipe> {

	private static final int WIDTH = 166;
	private static final int HEIGHT = 62;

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
	@SuppressWarnings("removal")
	public void setRecipe(IRecipeLayoutBuilder builder, StationRecipe recipe, IFocusGroup focuses) {
		List<List<ItemStack>> inputs = recipe.inputs();
		if (inputs.size() <= 2) {
			int startX = inputs.size() == 1 ? 22 : 10;
			for (int i = 0; i < inputs.size(); i++) {
				builder.addInputSlot(startX + i * 22, 12)
						.setStandardSlotBackground()
						.addItemStacks(inputs.get(i));
			}
		} else {
			for (int i = 0; i < inputs.size() && i < 6; i++) {
				int col = i % 3;
				int row = i / 3;
				builder.addInputSlot(4 + col * 19, 2 + row * 19)
						.setStandardSlotBackground()
						.addItemStacks(inputs.get(i));
			}
		}

		List<ItemStack> outputs = recipe.outputs();
		int outputStartX = outputs.size() == 1 ? 112 : 96;
		for (int i = 0; i < outputs.size() && i < 3; i++) {
			builder.addOutputSlot(outputStartX + i * 20, 12)
					.setStandardSlotBackground()
					.addItemStack(outputs.get(i));
		}
	}

	@Override
	@SuppressWarnings("removal")
	public void createRecipeExtras(IRecipeExtrasBuilder builder, StationRecipe recipe, IFocusGroup focuses) {
		builder.addRecipeArrow().setPosition(68, 12);
		if (recipe.noteKey() != null && !recipe.noteKey().isEmpty()) {
			builder.addText(Component.translatable(recipe.noteKey()), WIDTH - 8, 20)
					.setPosition(4, 42)
					.setColor(0xFF555555);
		}
	}
}
//?} else {
/*public final class VnModStationJeiCategory implements IRecipeCategory<StationRecipe> {

	private static final int WIDTH = 166;
	private static final int HEIGHT = 62;

	private final RecipeType<StationRecipe> recipeType;
	private final Component title;
	private final IDrawable icon;
	private final IDrawable slotDrawable;
	private final IDrawable arrowDrawable;

	public VnModStationJeiCategory(
			RecipeType<StationRecipe> recipeType,
			StationId station,
			IGuiHelper guiHelper
	) {
		this.recipeType = recipeType;
		this.title = Component.translatable(station.titleKey());
		this.icon = guiHelper.createDrawableItemLike(station.iconItem());
		this.slotDrawable = guiHelper.getSlotDrawable();
		this.arrowDrawable = guiHelper.getRecipeArrow();
	}

	@Override
	public RecipeType<StationRecipe> getRecipeType() {
		return recipeType;
	}

	@Override
	public Component getTitle() {
		return title;
	}

	@Override
	public int getWidth() {
		return WIDTH;
	}

	@Override
	public int getHeight() {
		return HEIGHT;
	}

	@Override
	public IDrawable getIcon() {
		return icon;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, StationRecipe recipe, IFocusGroup focuses) {
		List<List<ItemStack>> inputs = recipe.inputs();
		if (inputs.size() <= 2) {
			int startX = inputs.size() == 1 ? 22 : 10;
			for (int i = 0; i < inputs.size(); i++) {
				builder.addSlot(RecipeIngredientRole.INPUT, startX + i * 22, 12)
						.addItemStacks(inputs.get(i));
			}
		} else {
			for (int i = 0; i < inputs.size() && i < 6; i++) {
				int col = i % 3;
				int row = i / 3;
				builder.addSlot(RecipeIngredientRole.INPUT, 4 + col * 19, 2 + row * 19)
						.addItemStacks(inputs.get(i));
			}
		}

		List<ItemStack> outputs = recipe.outputs();
		int outputStartX = outputs.size() == 1 ? 112 : 96;
		for (int i = 0; i < outputs.size() && i < 3; i++) {
			builder.addSlot(RecipeIngredientRole.OUTPUT, outputStartX + i * 20, 12)
					.addItemStack(outputs.get(i));
		}
	}

	@Override
	public void draw(StationRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
		List<List<ItemStack>> inputs = recipe.inputs();
		if (inputs.size() <= 2) {
			int startX = inputs.size() == 1 ? 22 : 10;
			for (int i = 0; i < inputs.size(); i++) {
				slotDrawable.draw(guiGraphics, startX + i * 22 - 1, 11);
			}
		} else {
			for (int i = 0; i < inputs.size() && i < 6; i++) {
				int col = i % 3;
				int row = i / 3;
				slotDrawable.draw(guiGraphics, 4 + col * 19 - 1, 2 + row * 19 - 1);
			}
		}

		arrowDrawable.draw(guiGraphics, 68, 12);

		List<ItemStack> outputs = recipe.outputs();
		int outputStartX = outputs.size() == 1 ? 112 : 96;
		for (int i = 0; i < outputs.size() && i < 3; i++) {
			slotDrawable.draw(guiGraphics, outputStartX + i * 20 - 1, 11);
		}

		if (recipe.noteKey() != null && !recipe.noteKey().isEmpty()) {
			guiGraphics.drawWordWrap(
					Minecraft.getInstance().font,
					Component.translatable(recipe.noteKey()),
					4, 42, WIDTH - 8, 0xFF555555
			);
		}
	}
}
*///?}
//? }
