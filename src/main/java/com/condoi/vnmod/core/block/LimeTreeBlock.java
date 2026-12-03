package com.condoi.vnmod.core.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.core.VnModHarvestConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * Permanent Lime Tree (Cây Chanh):
 * - Grows from Lime Seeds (age 0) -> Young Tree (age 1) -> Mature Tree (age 2) -> Blossoms (age 3) -> Limes (age 4).
 * - Right-click at age 4 harvests limes and keeps the mature tree at age 2.
 * - Right-click with Shears at age >= 2 cuts Lime Leaves (max 10 cuts per 5-minute cycle;
 *   whether you cut 1-9 times or all 10 times, 5 minutes after the first cut it auto-refills back to 10).
 */
public class LimeTreeBlock extends VnCropBlock {
	private static final int MATURE_TREE_AGE = 2;
	private static final int MAX_SHEAR_CUTS = 10;
	private static final long SHEAR_RECHARGE_TICKS = 5L * 60L * 20L; // 5 minutes = 6000 ticks

	private static final WeakHashMap<ServerLevel, Map<Long, ShearState>> SHEAR_STATES = new WeakHashMap<>();

	private static final class ShearState {
		int remaining = MAX_SHEAR_CUTS;
		long rechargeAtTick = 0L;
	}

	private final Supplier<Item> fruitSupplier;
	private final Supplier<Item> leafSupplier;

	public LimeTreeBlock(
			Properties properties,
			Supplier<Item> seedSupplier,
			Supplier<Item> fruitSupplier,
			Supplier<Item> leafSupplier,
			VoxelShape[] shapes
	) {
		super(properties, seedSupplier, fruitSupplier, shapes);
		this.fruitSupplier = fruitSupplier;
		this.leafSupplier = leafSupplier;
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (stack.is(Items.SHEARS)) {
			return handleShearLeaves(stack, state, level, pos, player, hand);
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (stack.is(Items.SHEARS)) {
			return ModRegistry.toItemInteraction(handleShearLeaves(stack, state, level, pos, player, hand));
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}
	*///?}

	private InteractionResult handleShearLeaves(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand
	) {
		if (getAge(state) < MATURE_TREE_AGE) {
			if (!level.isClientSide() && player instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.lime_tree.too_young"), true);
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
			Map<Long, ShearState> worldMap = SHEAR_STATES.computeIfAbsent(serverLevel, k -> new HashMap<>());
			ShearState shearState = worldMap.computeIfAbsent(pos.asLong(), k -> new ShearState());
			long now = serverLevel.getGameTime();

			// Auto-refill back to 10 after 5 minutes (even if only 1-9 cuts were used)
			if (shearState.remaining < MAX_SHEAR_CUTS && now >= shearState.rechargeAtTick) {
				shearState.remaining = MAX_SHEAR_CUTS;
			}

			if (shearState.remaining <= 0) {
				long secondsLeft = Math.max(1L, (shearState.rechargeAtTick - now + 19L) / 20L);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.lime_tree.shears_cooldown", secondsLeft), true);
				}
				return InteractionResult.SUCCESS;
			}

			// First cut in a fresh cycle starts the 5-minute recharge window
			if (shearState.remaining == MAX_SHEAR_CUTS) {
				shearState.rechargeAtTick = now + SHEAR_RECHARGE_TICKS;
			}

			shearState.remaining--;
			int count = VnModHarvestConfig.get(this).rollSecondary(serverLevel.getRandom());
			popResource(serverLevel, pos, new ItemStack(leafSupplier.get(), count));
			serverLevel.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0f, 0.95f + serverLevel.getRandom().nextFloat() * 0.1f);
			ModRegistry.hurtAndBreak(stack, 1, player, hand);
			serverLevel.gameEvent(GameEvent.SHEAR, pos, GameEvent.Context.of(player, state));

			if (player instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.lime_tree.sheared", shearState.remaining, MAX_SHEAR_CUTS), true);
			}
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!isMaxAge(state)) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			int count = VnModHarvestConfig.get(this).rollPrimary(level.getRandom());
			popResource(level, pos, new ItemStack(fruitSupplier.get(), count));
			level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0f, 0.9f + level.getRandom().nextFloat() * 0.2f);
			BlockState regrownState = getStateForAge(MATURE_TREE_AGE);
			level.setBlock(pos, regrownState, Block.UPDATE_CLIENTS);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, regrownState));
		}

		return InteractionResult.SUCCESS;
	}
}
