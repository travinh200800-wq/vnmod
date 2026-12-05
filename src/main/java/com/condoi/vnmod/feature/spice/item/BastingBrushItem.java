package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModDurabilityUtil;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

/**
 * Unified Vietnamese Basting Brush (Cọ Quét Mỡ Hành):
 * - Single item (vnmod:basting_brush) whose 3D model, name & tooltip switch dynamically between
 *   Clean Brush and Scallion-Oil Coated Brush via CUSTOM_DATA + CUSTOM_MODEL_DATA!
 * - Each dip into Scallion Oil Jar coats the brush for 2 corn cobs (2/2 uses)!
 * - Brush onto Corn on Firewood/Ember Pile, Push Cart stove, Frying Pan, Cutting Board, or offhand!
 */
public class BastingBrushItem extends Item {
	public static final String TAG_COATED = "BrushCoated";
	public static final String TAG_USES = "BrushUses";
	public static final int MAX_USES = 2;

	public BastingBrushItem(Properties properties) {
		super(properties);
	}

	public static int getUses(ItemStack stack) {
		if (!stack.is(SpiceFeature.BASTING_BRUSH)) {
			return 0;
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return 0;
		}
		CompoundTag tag = data.copyTag();
		int uses = ModRegistry.getInt(tag, TAG_USES, 0);
		if (uses > 0) {
			return Math.min(getMaxUses(stack), uses);
		}
		return ModRegistry.getInt(tag, TAG_COATED, 0) > 0 ? 1 : 0;
	}

	public static boolean isCoated(ItemStack stack) {
		return getUses(stack) > 0;
	}

	public static int getMaxUses(ItemStack stack) {
		return VnModDurabilityUtil.getMaxUses(stack, MAX_USES);
	}

	public static void setUses(ItemStack stack, int uses) {
		int max = getMaxUses(stack);
		int clamped = Math.max(0, Math.min(max, uses));
		VnModDurabilityUtil.syncDurability(stack, clamped, max);
		if (clamped > 0) {
			CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
				tag.putInt(TAG_USES, clamped);
				tag.putInt(TAG_COATED, 1);
			});
			//? if >=1.21.4 {
			stack.set(DataComponents.CUSTOM_MODEL_DATA,
					new CustomModelData(List.of(), List.of(true), List.of(), List.of()));
			//?} else {
			/*stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
			*///?}
		} else {
			stack.remove(DataComponents.CUSTOM_DATA);
			stack.remove(DataComponents.CUSTOM_MODEL_DATA);
		}
	}

	public static void setCoated(ItemStack stack, boolean coated) {
		setUses(stack, coated ? getMaxUses(stack) : 0);
	}

	public static void consumeUse(ItemStack stack) {
		setUses(stack, getUses(stack) - 1);
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable(isCoated(stack)
				? "item.vnmod.basting_brush.coated"
				: "item.vnmod.basting_brush");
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
		int uses = getUses(stack);
		if (uses > 0) {
			tooltip.accept(Component.translatable("tooltip.vnmod.basting_brush.uses", uses, getMaxUses(stack)));
		}
	}
	//?} else {
	/*@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			List<Component> tooltip,
			TooltipFlag flag
	) {
		int uses = getUses(stack);
		if (uses > 0) {
			tooltip.add(Component.translatable("tooltip.vnmod.basting_brush.uses", uses, getMaxUses(stack)));
		}
	}
	*///?}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		InteractionResult res = handleUse(level, player, hand);
		return res == InteractionResult.PASS ? super.use(level, player, hand) : res;
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		InteractionResult res = handleUse(level, player, hand);
		return res == InteractionResult.PASS
				? super.use(level, player, hand)
				: ModRegistry.toUseResult(player.getItemInHand(hand), res);
	}
	*///?}

	private InteractionResult handleUse(Level level, Player player, InteractionHand hand) {
		ItemStack brush = player.getItemInHand(hand);
		InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		ItemStack other = player.getItemInHand(otherHand);
		boolean consume = !ModRegistry.isCreative(player);

		// 1. Clean brush + offhand Scallion Oil Jar -> dip 1/100 into coated brush (2/2 uses)!
		if (!isCoated(brush)
				&& KitchenJarItem.getContents(other) == JarContents.SCALLION_OIL
				&& KitchenJarItem.getUses(other) > 0) {
			if (!level.isClientSide()) {
				setCoated(brush, true);
				if (consume) {
					KitchenJarItem.consumeUses(other, player, otherHand, 1);
				}
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 0.7f, 1.3f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.brush.dipped"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Coated brush + offhand Roasted Corn -> Scallion Oil Roasted Corn!
		if (isCoated(brush) && other.is(SpiceFeature.ROASTED_CORN)) {
			if (!level.isClientSide()) {
				if (consume) {
					consumeUse(brush);
					other.shrink(1);
				}
				ModRegistry.giveItem(player, new ItemStack(SpiceFeature.SCALLION_OIL_ROASTED_CORN, 1));
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.HONEY_BLOCK_STEP, SoundSource.PLAYERS, 0.75f, 1.25f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER, player.getX(), player.getY() + 1.1, player.getZ(), 5, 0.2, 0.1, 0.2, 0.02);
				}
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.brush.applied_corn"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}
}
