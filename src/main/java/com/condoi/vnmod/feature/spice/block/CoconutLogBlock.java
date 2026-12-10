package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Full-cube Woody Coconut Palm Log (Gỗ Dừa):
 * - Right-click with any Axe to strip into Stripped Coconut Log (Gỗ Dừa Bóc Vỏ).
 */
public class CoconutLogBlock extends RotatedPillarBlock {
	public CoconutLogBlock(Properties properties) {
		super(properties);
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(ItemTags.AXES)) {
			if (!level.isClientSide()) {
				level.setBlock(pos, SpiceFeature.STRIPPED_COCONUT_LOG.defaultBlockState().setValue(AXIS, state.getValue(AXIS)), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);
			}
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(ItemTags.AXES)) {
			if (!level.isClientSide()) {
				level.setBlock(pos, SpiceFeature.STRIPPED_COCONUT_LOG.defaultBlockState().setValue(AXIS, state.getValue(AXIS)), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);
			}
			return ItemInteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	*///?}
}
