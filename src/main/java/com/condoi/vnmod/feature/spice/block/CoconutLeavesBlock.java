package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
//? if >=1.21.5 {
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
//?} else {
/*import net.minecraft.world.level.block.LeavesBlock;
*///?}
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * True 3D Coconut Palm Crown (Tán Lá Dừa 3D):
 * - Break with Silk Touch -> drops 1 Tán Lá Dừa block
 * - Break or right-click natural crown with 3 mod knives or any Sword -> drops 5-9 Lá Dừa (coconut_leaf)
 * - Naturally grows hanging CoconutFruitBlock clusters under the crown on the top CoconutLog!
 */
//? if >=1.21.5 {
public class CoconutLeavesBlock extends TintedParticleLeavesBlock {
	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

	public CoconutLeavesBlock(Properties properties) {
		super(0.01f, properties);
	}
//?} else {
/*public class CoconutLeavesBlock extends LeavesBlock {
	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

	public CoconutLeavesBlock(Properties properties) {
		super(properties);
	}
*///?}

	private static boolean isKnifeOrSword(ItemStack stack) {
		if (stack.isEmpty()) return false;
		return stack.is(SpiceFeature.SMALL_KITCHEN_KNIFE)
				|| stack.is(SpiceFeature.SLICING_KNIFE)
				|| stack.is(SpiceFeature.CLEAVER_KNIFE)
				|| stack.is(ItemTags.SWORDS);
	}

	private static boolean hasSilkTouch(Level level, ItemStack stack) {
		if (stack.isEmpty()) return false;
		var holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SILK_TOUCH).orElse(null);
		return holder != null && EnchantmentHelper.getItemEnchantmentLevel(holder, stack) > 0;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	//? if >=26.3 {
	@Override
	public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
		//?} else {
	/*@Override
	public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
	*///?}
		if (level.isClientSide() || ModRegistry.isCreative(player)) {
			return;
		}
		if (hasSilkTouch(level, tool)) {
			Block.popResource(level, pos, new ItemStack(SpiceFeature.COCONUT_LEAVES_ITEM, 1));
		} else if (!state.getValue(PERSISTENT) && isKnifeOrSword(tool)) {
			int leavesCount = 1 + level.getRandom().nextInt(2); // 1-2 lá dừa mỗi khối tán
			Block.popResource(level, pos, new ItemStack(SpiceFeature.COCONUT_LEAF, leavesCount));
		} else if (!state.getValue(PERSISTENT) && level.getRandom().nextInt(4) == 0) {
			Block.popResource(level, pos, new ItemStack(SpiceFeature.COCONUT_SAPLING_ITEM, 1));
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!state.getValue(PERSISTENT) && isKnifeOrSword(stack)) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				int leavesCount = 1 + sl.getRandom().nextInt(2);
				Block.popResource(sl, pos, new ItemStack(SpiceFeature.COCONUT_LEAF, leavesCount));
				if (sl.getRandom().nextInt(5) == 0) {
					Block.popResource(sl, pos, new ItemStack(SpiceFeature.COCONUT_SAPLING_ITEM, 1));
				}
				sl.removeBlock(pos, false);
				sl.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.9f, 1.0f);
				if (!ModRegistry.isCreative(player) && stack.isDamageableItem()) {
					stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
				}
			}
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!state.getValue(PERSISTENT) && isKnifeOrSword(stack)) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				int leavesCount = 1 + sl.getRandom().nextInt(2);
				Block.popResource(sl, pos, new ItemStack(SpiceFeature.COCONUT_LEAF, leavesCount));
				if (sl.getRandom().nextInt(5) == 0) {
					Block.popResource(sl, pos, new ItemStack(SpiceFeature.COCONUT_SAPLING_ITEM, 1));
				}
				sl.removeBlock(pos, false);
				sl.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.9f, 1.0f);
				if (!ModRegistry.isCreative(player) && stack.isDamageableItem()) {
					stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
				}
			}
			return ItemInteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	*///?}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return super.isRandomlyTicking(state) || !state.getValue(PERSISTENT);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		super.randomTick(state, level, pos, random);
		if (!level.getBlockState(pos).is(this)) {
			return;
		}
		if (state.getValue(PERSISTENT) || random.nextInt(100) != 0) {
			return;
		}
		BlockPos topTrunk = pos.below();
		if (!level.getBlockState(topTrunk).is(SpiceFeature.COCONUT_LOG)) {
			return;
		}
		int existingClusters = 0;
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (level.getBlockState(topTrunk.relative(dir)).is(SpiceFeature.COCONUT_FRUIT)) {
				existingClusters++;
			}
		}
		if (existingClusters >= 2) {
			return;
		}
		Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
		Direction chosen = dirs[random.nextInt(dirs.length)];
		BlockPos hangPos = topTrunk.relative(chosen);
		if (level.getBlockState(hangPos).isAir()) {
			level.setBlock(hangPos, SpiceFeature.COCONUT_FRUIT.defaultBlockState()
					.setValue(CoconutFruitBlock.AGE, 0)
					.setValue(CoconutFruitBlock.COUNT, 1)
					.setValue(CoconutFruitBlock.FACING, chosen), Block.UPDATE_ALL);
		}
	}
}
