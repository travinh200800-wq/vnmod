package com.condoi.vnmod.core.block;

import com.condoi.vnmod.core.VnModHarvestConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Dual-harvest crop (Shallot+Scallion, Lemongrass+Lemongrass Leaf) with config-driven yields.
 */
public class ShallotCropBlock extends VnCropBlock {
	private static final int REGROW_AGE = 1;

	private final Supplier<Item> seedSupplier;
	private final Supplier<Item> primarySupplier;
	private final Supplier<Item> secondarySupplier;

	public ShallotCropBlock(
			Properties properties,
			Supplier<Item> seedSupplier,
			Supplier<Item> primarySupplier,
			Supplier<Item> secondarySupplier,
			VoxelShape[] shapes
	) {
		super(properties, seedSupplier, primarySupplier, shapes);
		this.seedSupplier = seedSupplier;
		this.primarySupplier = primarySupplier;
		this.secondarySupplier = secondarySupplier;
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
			RandomSource random = level.getRandom();
			VnModHarvestConfig.DropEntry cfg = VnModHarvestConfig.get(this);
			popResource(level, pos, new ItemStack(primarySupplier.get(), cfg.rollPrimary(random)));
			popResource(level, pos, new ItemStack(secondarySupplier.get(), cfg.rollSecondary(random)));
			if (random.nextFloat() < cfg.seedChance) {
				popResource(level, pos, new ItemStack(seedSupplier.get(), 1));
			}

			level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0f, 0.9f + random.nextFloat() * 0.2f);
			BlockState regrown = getStateForAge(REGROW_AGE);
			level.setBlock(pos, regrown, Block.UPDATE_CLIENTS);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, regrown));
		}
		return InteractionResult.SUCCESS;
	}
}
