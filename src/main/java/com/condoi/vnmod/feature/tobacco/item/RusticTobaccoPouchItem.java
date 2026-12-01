package com.condoi.vnmod.feature.tobacco.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
/*import java.util.List;
*///?}
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Portable pouch holding up to 64 pinches of dried shredded rustic tobacco (Gói Đựng Thuốc Lào).
 * Supports Bundle-like inventory drag-packing, Shift+Right-Click bulk packing, Right-Click dispensing,
 * and direct loading into a Bamboo Pipe.
 */
public class RusticTobaccoPouchItem extends Item {
	public static final int MAX_CAPACITY = 64;
	private static final int BAR_COLOR = 0x8BA83A;
	private static final String TAG_STORED = "Stored";

	public RusticTobaccoPouchItem(Properties properties) {
		super(properties);
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return handleUse(level, player, hand);
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		return ModRegistry.toUseResult(player.getItemInHand(hand), handleUse(level, player, hand));
	}
	*///?}

	private InteractionResult handleUse(Level level, Player player, InteractionHand hand) {
		ItemStack pouch = player.getItemInHand(hand);

		if (player.isShiftKeyDown()) {
			if (!level.isClientSide()) {
				int packed = packFromInventory(player, pouch);
				if (packed > 0) {
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.pouch.packed",
							packed, getStored(pouch), MAX_CAPACITY));
				} else if (getStored(pouch) >= MAX_CAPACITY) {
					sendActionBar(player, Component.translatable("message.vnmod.pouch.full",
							getStored(pouch), MAX_CAPACITY));
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.no_tobacco"));
				}
			}
			return InteractionResult.SUCCESS;
		}

		int stored = getStored(pouch);
		if (stored > 0) {
			if (!level.isClientSide()) {
				setStored(pouch, stored - 1);
				ModRegistry.giveItem(player, new ItemStack(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED));
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.PLAYERS, 0.8f, 1.1f);
				sendActionBar(player, Component.translatable("message.vnmod.pouch.taken",
						getStored(pouch), MAX_CAPACITY));
			}
			return InteractionResult.SUCCESS;
		}

		// Convenience when empty: pack from inventory on right-click
		if (!level.isClientSide()) {
			int packed = packFromInventory(player, pouch);
			if (packed > 0) {
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.pouch.packed",
						packed, getStored(pouch), MAX_CAPACITY));
			} else {
				sendActionBar(player, Component.translatable("message.vnmod.pouch.empty"));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack pouch, Slot slot, ClickAction action, Player player) {
		if (action == ClickAction.SECONDARY && !slot.hasItem()) {
			int stored = getStored(pouch);
			if (stored > 0) {
				ItemStack single = new ItemStack(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED);
				if (slot.mayPlace(single)) {
					slot.setByPlayer(single);
					setStored(pouch, stored - 1);
					player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
					return true;
				}
			}
			return false;
		}

		ItemStack slotStack = slot.getItem();
		if (slotStack.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED)
				&& (action == ClickAction.PRIMARY || action == ClickAction.SECONDARY)) {
			int stored = getStored(pouch);
			int space = MAX_CAPACITY - stored;
			if (space <= 0) {
				return false;
			}
			int wanted = action == ClickAction.SECONDARY ? 1 : space;
			ItemStack taken = slot.safeTake(slotStack.getCount(), wanted, player);
			if (!taken.isEmpty()) {
				setStored(pouch, stored + taken.getCount());
				player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
				return true;
			}
		}

		return false;
	}

	@Override
	public boolean overrideOtherStackedOnMe(
			ItemStack pouch,
			ItemStack other,
			Slot slot,
			ClickAction action,
			Player player,
			SlotAccess access
	) {
		if (!slot.allowModification(player)) {
			return false;
		}

		if (other.isEmpty() && action == ClickAction.SECONDARY) {
			int stored = getStored(pouch);
			if (stored > 0) {
				access.set(new ItemStack(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED));
				setStored(pouch, stored - 1);
				player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
				return true;
			}
			return false;
		}

		if (other.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED)
				&& (action == ClickAction.PRIMARY || action == ClickAction.SECONDARY)) {
			int stored = getStored(pouch);
			int space = MAX_CAPACITY - stored;
			if (space <= 0) {
				return false;
			}
			int move = Math.min(space, action == ClickAction.SECONDARY ? 1 : other.getCount());
			if (move > 0) {
				other.shrink(move);
				setStored(pouch, stored + move);
				player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
				return true;
			}
		}

		return false;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return getStored(stack) > 0;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(getStored(stack) * 13.0f / MAX_CAPACITY);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return BAR_COLOR;
	}

	//? if >=1.21.5 {
	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay display,
			Consumer<Component> tooltip,
			TooltipFlag flag
	) {
		addTooltipLines(stack, tooltip);
	}
	//?} else {
	/*@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			List<Component> tooltip,
			TooltipFlag flag
	) {
		addTooltipLines(stack, tooltip::add);
	}
	*///?}

	private static void addTooltipLines(ItemStack stack, Consumer<Component> tooltip) {
		tooltip.accept(Component.translatable("tooltip.vnmod.pouch.stored", getStored(stack), MAX_CAPACITY));
		tooltip.accept(Component.translatable("tooltip.vnmod.pouch.guide"));
		tooltip.accept(Component.translatable("tooltip.vnmod.pouch.pipe"));
	}

	private static int packFromInventory(Player player, ItemStack pouch) {
		int stored = getStored(pouch);
		int space = MAX_CAPACITY - stored;
		if (space <= 0) {
			return 0;
		}
		int packed = 0;
		for (int i = 0; i < player.getInventory().getContainerSize() && space > 0; i++) {
			ItemStack slotStack = player.getInventory().getItem(i);
			if (slotStack.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED) && !slotStack.isEmpty()) {
				int move = Math.min(space, slotStack.getCount());
				if (!ModRegistry.isCreative(player)) {
					slotStack.shrink(move);
				}
				space -= move;
				packed += move;
			}
		}
		if (packed > 0) {
			setStored(pouch, stored + packed);
		}
		return packed;
	}

	public static int getStored(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data == null ? 0 : Mth.clamp(ModRegistry.getInt(data.copyTag(), TAG_STORED, 0), 0, MAX_CAPACITY);
	}

	public static void setStored(ItemStack stack, int amount) {
		int clamped = Mth.clamp(amount, 0, MAX_CAPACITY);
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_STORED, clamped));
	}

	public static boolean tryConsumeOne(ItemStack stack) {
		int stored = getStored(stack);
		if (stored <= 0) {
			return false;
		}
		setStored(stack, stored - 1);
		return true;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
