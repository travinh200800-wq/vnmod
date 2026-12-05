//? if fabric && >=26.3 || neoforge && >=26.3 {
package com.condoi.vnmod.compat.rei;

import com.condoi.vnmod.compat.VnModStationRecipes.StationId;
import java.util.ArrayList;
import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;

public final class VnModStationReiCategory implements DisplayCategory<VnModStationReiDisplay> {

	private final CategoryIdentifier<VnModStationReiDisplay> categoryId;
	private final StationId station;
	private final Renderer icon;

	public VnModStationReiCategory(CategoryIdentifier<VnModStationReiDisplay> categoryId, StationId station) {
		this.categoryId = categoryId;
		this.station = station;
		this.icon = EntryStacks.of(station.iconItem());
	}

	@Override
	public CategoryIdentifier<? extends VnModStationReiDisplay> getCategoryIdentifier() {
		return categoryId;
	}

	@Override
	public Component getTitle() {
		return Component.translatable(station.titleKey());
	}

	@Override
	public Renderer getIcon() {
		return icon;
	}

	@Override
	public int getDisplayWidth(VnModStationReiDisplay display) {
		return 160;
	}

	@Override
	public int getDisplayHeight() {
		return 56;
	}

	@Override
	public List<Widget> setupDisplay(VnModStationReiDisplay display, Rectangle bounds) {
		List<Widget> widgets = new ArrayList<>();
		widgets.add(Widgets.createRecipeBase(bounds));

		int baseX = bounds.x;
		int baseY = bounds.y;

		List<EntryIngredient> inputs = display.getInputEntries();
		int inStartX = inputs.size() == 1 ? baseX + 22 : baseX + 10;
		for (int i = 0; i < inputs.size() && i < 2; i++) {
			widgets.add(Widgets.createSlot(new Point(inStartX + i * 22, baseY + 11))
					.entries(inputs.get(i))
					.markInput());
		}

		widgets.add(Widgets.createArrow(new Point(baseX + 58, baseY + 11)).animationDurationTicks(160));

		List<EntryIngredient> outputs = display.getOutputEntries();
		int outStartX = outputs.size() == 1 ? baseX + 108 : (outputs.size() == 2 ? baseX + 96 : baseX + 88);
		for (int i = 0; i < outputs.size() && i < 3; i++) {
			Point p = new Point(outStartX + i * 22, baseY + 11);
			widgets.add(Widgets.createResultSlotBackground(p));
			widgets.add(Widgets.createSlot(p)
					.entries(outputs.get(i))
					.disableBackground()
					.markOutput());
		}

		String noteKey = display.recipe().noteKey();
		if (noteKey != null && !noteKey.isEmpty()) {
			widgets.add(Widgets.createLabel(new Point(bounds.getCenterX(), baseY + 40), Component.translatable(noteKey))
					.centered()
					.noShadow()
					.color(0xFF404040, 0xFFBBBBBB));
		}

		return widgets;
	}
}
//? }
