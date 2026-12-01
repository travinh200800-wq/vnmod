package com.condoi.vnmod.feature.teaset.blockentity;

import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.MixOutcome;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.TeacupItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Shared inventory & per-cup pouring logic for {@link TeaTrayBlockEntity},
 * {@link PlasticTableBlockEntity}, and {@link TeaCartBlockEntity}. Each cup slot stores its own
 * empty/filled ItemStack so returning an empty cup never auto-fills it, and pouring consumes 1 serving per cup.
 */
public final class TeaTrayStorage {
	public static final int MAX_CUPS = 8;

	private final NonNullList<ItemStack> items;
	private final int teapotSlot;
	private final int firstCupSlot;
	private final int maxCups;

	public TeaTrayStorage(NonNullList<ItemStack> items, int teapotSlot, int firstCupSlot) {
		this(items, teapotSlot, firstCupSlot, MAX_CUPS);
	}

	public TeaTrayStorage(NonNullList<ItemStack> items, int teapotSlot, int firstCupSlot, int maxCups) {
		this.items = items;
		this.teapotSlot = teapotSlot;
		this.firstCupSlot = firstCupSlot;
		this.maxCups = maxCups;
	}

	public boolean hasTeapot() {
		return !items.get(teapotSlot).isEmpty();
	}

	public int getTeapotServings() {
		return hasTeapot() ? AluminumTeapotItem.getServings(items.get(teapotSlot)) : 0;
	}

	public boolean hasBrewedTea() {
		return getTeapotServings() > 0;
	}

	public boolean hasCupAt(int cupIndex) {
		return cupIndex >= 0 && cupIndex < maxCups && !items.get(firstCupSlot + cupIndex).isEmpty();
	}

	public ItemStack getCupStackAt(int cupIndex) {
		return (cupIndex >= 0 && cupIndex < maxCups) ? items.get(firstCupSlot + cupIndex) : ItemStack.EMPTY;
	}

	public boolean isGlassCupAt(int cupIndex) {
		return hasCupAt(cupIndex) && items.get(firstCupSlot + cupIndex).is(TeaSetFeature.GLASS_CUP.asItem());
	}

	public boolean isCupFilledAt(int cupIndex) {
		if (!hasCupAt(cupIndex)) {
			return false;
		}
		ItemStack cup = items.get(firstCupSlot + cupIndex);
		return cup.is(TeaSetFeature.GLASS_CUP.asItem()) ? GlassCupItem.isDrinkable(cup) : TeacupItem.isFilled(cup);
	}

	public int getCupCount() {
		int count = 0;
		for (int i = 0; i < maxCups; i++) {
			if (hasCupAt(i)) {
				count++;
			}
		}
		return count;
	}

	public boolean hasAnyEmptyCup() {
		for (int i = 0; i < maxCups; i++) {
			if (!hasCupAt(i)) {
				continue;
			}
			ItemStack cup = items.get(firstCupSlot + i);
			if (cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
				if (GlassCupBlock.canPourHotTea(cup, false)) {
					return true;
				}
			} else if (!TeacupItem.isFilled(cup)) {
				return true;
			}
		}
		return false;
	}

	public boolean hasAnyFilledCup() {
		for (int i = 0; i < maxCups; i++) {
			if (hasCupAt(i) && isCupFilledAt(i)) {
				return true;
			}
		}
		return false;
	}

	public boolean consumeAnyFilledCup() {
		for (int i = maxCups - 1; i >= 0; i--) {
			int slot = firstCupSlot + i;
			ItemStack cup = items.get(slot);
			if (!cup.isEmpty() && cup.is(TeaSetFeature.TEACUP.asItem()) && TeacupItem.isFilled(cup)) {
				items.set(slot, new ItemStack(TeaSetFeature.TEACUP));
				return true;
			}
			if (!cup.isEmpty() && cup.is(TeaSetFeature.GLASS_CUP.asItem())
					&& (GlassCupItem.getLiquid(cup) == GlassLiquid.TEA || GlassCupItem.getLiquid(cup) == GlassLiquid.SWEET_TEA)) {
				items.set(slot, GlassCupItem.createAfterDrink(cup));
				return true;
			}
		}
		return false;
	}

	public boolean tryPlaceTeapot(ItemStack source, boolean consume) {
		if (hasTeapot() || source.isEmpty()) {
			return false;
		}
		items.set(teapotSlot, source.copyWithCount(1));
		if (consume) {
			source.shrink(1);
		}
		return true;
	}

	public boolean tryPlaceCup(ItemStack source, boolean consume) {
		if (source.isEmpty()) {
			return false;
		}
		for (int i = 0; i < maxCups; i++) {
			int slot = firstCupSlot + i;
			if (items.get(slot).isEmpty()) {
				ItemStack placedCup;
				if (source.is(TeaSetFeature.GLASS_CUP.asItem())) {
					placedCup = GlassCupItem.createStack(GlassCupItem.getIceUses(source), GlassCupItem.getLiquid(source));
				} else {
					placedCup = TeacupItem.isFilled(source)
							? TeacupItem.createFilledCup()
							: new ItemStack(TeaSetFeature.TEACUP);
				}
				items.set(slot, placedCup);
				if (consume) {
					source.shrink(1);
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * Attempts to mix an ingredient (Ice, 20L Water Jug, Sugar, or Hot Tea) into a placed glass cup.
	 */
	public boolean tryMixGlassIngredient(
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			ItemStack ingredient
	) {
		for (int i = 0; i < maxCups; i++) {
			int slot = firstCupSlot + i;
			ItemStack cup = items.get(slot);
			if (cup.isEmpty() || !cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
				continue;
			}
			MixOutcome outcome = GlassCupBlock.tryMixIngredient(
					level, pos, player, hand, ingredient,
					GlassCupItem.getIceUses(cup), GlassCupItem.getLiquid(cup));
			if (outcome == null) {
				return false;
			}
			if (outcome.changed()) {
				items.set(slot, GlassCupItem.createStack(outcome.iceUses(), outcome.liquid()));
				if (!level.isClientSide() && outcome.message() != null && player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(outcome.message(), true);
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * Pours hot tea into empty ceramic cups AND into glass cups containing filtered/sugar water or remaining ice,
	 * consuming 1 teapot serving per cup/glass poured.
	 *
	 * @return true if at least one cup or glass was filled
	 */
	public boolean tryPourCups() {
		if (!hasBrewedTea()) {
			return false;
		}
		ItemStack teapot = items.get(teapotSlot);
		int servings = AluminumTeapotItem.getServings(teapot);
		int poured = 0;

		for (int i = 0; i < maxCups && servings > 0; i++) {
			int slot = firstCupSlot + i;
			ItemStack cup = items.get(slot);
			if (cup.isEmpty()) {
				continue;
			}
			if (cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
				if (GlassCupBlock.canPourHotTea(cup, false)) {
					items.set(slot, GlassCupBlock.pourHotTeaIntoGlass(cup));
					servings--;
					poured++;
				}
			} else if (!TeacupItem.isFilled(cup)) {
				items.set(slot, TeacupItem.createFilledCup());
				servings--;
				poured++;
			}
		}

		if (poured <= 0) {
			return false;
		}

		AluminumTeapotItem.setServings(teapot, servings);
		return true;
	}

	public ItemStack tryTakeFilledCup() {
		for (int i = maxCups - 1; i >= 0; i--) {
			int slot = firstCupSlot + i;
			ItemStack cup = items.get(slot);
			if (!cup.isEmpty() && isCupFilledAt(i)) {
				items.set(slot, ItemStack.EMPTY);
				return cup;
			}
		}
		return ItemStack.EMPTY;
	}

	public record ServedCup(ItemStack drinkStack, boolean vacatesSlot) {
	}

	/**
	 * Serves 1 cup/glass for a villager customer:
	 * 1) takes an already-filled cup/glass if present, or
	 * 2) auto-pours 1 serving from the brewed teapot into an existing cup/glass (including lukewarm tea without ice), or
	 * 3) draws 1 serving directly from the brewed teapot until empty.
	 */
	public ServedCup tryServeCustomerCup() {
		ItemStack alreadyFilled = tryTakeFilledCup();
		if (!alreadyFilled.isEmpty()) {
			return new ServedCup(alreadyFilled, true);
		}
		if (!hasBrewedTea()) {
			return null;
		}
		ItemStack teapot = items.get(teapotSlot);
		int servings = AluminumTeapotItem.getServings(teapot);
		if (servings <= 0) {
			return null;
		}

		// Try auto-pouring into an existing cup/glass sitting on the tray (villagers can fill cold/plain tea too)
		for (int i = maxCups - 1; i >= 0; i--) {
			int slot = firstCupSlot + i;
			ItemStack cup = items.get(slot);
			if (cup.isEmpty()) {
				continue;
			}
			if (cup.is(TeaSetFeature.GLASS_CUP.asItem())) {
				if (GlassCupBlock.canPourHotTea(cup, true)) {
					items.set(slot, ItemStack.EMPTY);
					AluminumTeapotItem.setServings(teapot, servings - 1);
					return new ServedCup(GlassCupBlock.pourHotTeaIntoGlass(cup), true);
				}
			} else if (!TeacupItem.isFilled(cup)) {
				items.set(slot, ItemStack.EMPTY);
				AluminumTeapotItem.setServings(teapot, servings - 1);
				return new ServedCup(TeacupItem.createFilledCup(), true);
			}
		}

		// No pourable empty cup in slots — villager pours directly from the teapot
		AluminumTeapotItem.setServings(teapot, servings - 1);
		return new ServedCup(TeacupItem.createFilledCup(), false);
	}

	public boolean tryReturnEmptyCup(ItemStack emptyCup) {
		if (emptyCup.isEmpty()) {
			return false;
		}
		for (int i = 0; i < maxCups; i++) {
			int slot = firstCupSlot + i;
			if (items.get(slot).isEmpty()) {
				items.set(slot, emptyCup.copyWithCount(1));
				return true;
			}
		}
		return false;
	}

	public ItemStack tryTakeCup() {
		for (int i = maxCups - 1; i >= 0; i--) {
			int slot = firstCupSlot + i;
			ItemStack cup = items.get(slot);
			if (!cup.isEmpty()) {
				items.set(slot, ItemStack.EMPTY);
				return cup;
			}
		}
		return ItemStack.EMPTY;
	}

	public ItemStack tryTakeTeapot() {
		ItemStack teapot = items.get(teapotSlot);
		if (teapot.isEmpty()) {
			return ItemStack.EMPTY;
		}
		items.set(teapotSlot, ItemStack.EMPTY);
		return teapot;
	}
}
