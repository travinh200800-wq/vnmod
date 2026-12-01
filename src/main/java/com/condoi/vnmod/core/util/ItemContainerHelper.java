package com.condoi.vnmod.core.util;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Shared stack-storage helpers for GUI-less Shulker-style containers (TeaBox, TobaccoJar).
 */
public final class ItemContainerHelper {
	private ItemContainerHelper() {
	}

	public static int countItems(NonNullList<ItemStack> stacks) {
		int total = 0;
		for (ItemStack stack : stacks) {
			if (!stack.isEmpty()) {
				total += stack.getCount();
			}
		}
		return total;
	}

	public static int insertItem(
			NonNullList<ItemStack> stacks,
			Item targetItem,
			int maxToMove,
			boolean consumeSource,
			ItemStack sourceStack
	) {
		if (maxToMove <= 0 || sourceStack.isEmpty()) {
			return 0;
		}
		int remaining = Math.min(maxToMove, sourceStack.getCount());
		int inserted = insertCount(stacks, targetItem, remaining);
		if (inserted > 0 && consumeSource) {
			sourceStack.shrink(inserted);
		}
		return inserted;
	}

	public static int insertCount(NonNullList<ItemStack> stacks, Item targetItem, int count) {
		if (count <= 0) {
			return 0;
		}
		int remaining = count;
		int inserted = 0;
		int maxStack = targetItem.getDefaultMaxStackSize();

		for (int i = 0; i < stacks.size() && remaining > 0; i++) {
			ItemStack slot = stacks.get(i);
			if (!slot.isEmpty() && slot.is(targetItem) && slot.getCount() < maxStack) {
				int move = Math.min(remaining, maxStack - slot.getCount());
				slot.grow(move);
				remaining -= move;
				inserted += move;
			}
		}

		for (int i = 0; i < stacks.size() && remaining > 0; i++) {
			if (stacks.get(i).isEmpty()) {
				int move = Math.min(remaining, maxStack);
				stacks.set(i, new ItemStack(targetItem, move));
				remaining -= move;
				inserted += move;
			}
		}

		return inserted;
	}

	public static ItemStack takeStack(NonNullList<ItemStack> stacks) {
		for (int i = stacks.size() - 1; i >= 0; i--) {
			ItemStack slot = stacks.get(i);
			if (!slot.isEmpty()) {
				stacks.set(i, ItemStack.EMPTY);
				return slot;
			}
		}
		return ItemStack.EMPTY;
	}

	public static int takeUpTo(NonNullList<ItemStack> stacks, int maxTake) {
		if (maxTake <= 0) {
			return 0;
		}
		int remaining = maxTake;
		int taken = 0;
		for (int i = stacks.size() - 1; i >= 0 && remaining > 0; i--) {
			ItemStack slot = stacks.get(i);
			if (!slot.isEmpty()) {
				int move = Math.min(remaining, slot.getCount());
				slot.shrink(move);
				if (slot.isEmpty()) {
					stacks.set(i, ItemStack.EMPTY);
				}
				remaining -= move;
				taken += move;
			}
		}
		return taken;
	}
}
