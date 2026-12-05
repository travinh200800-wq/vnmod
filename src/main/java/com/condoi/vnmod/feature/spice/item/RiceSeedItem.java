package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.block.RiceCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Paddy Rice Seeds (Hạt Thóc) — strictly underwater planting only:
 * - Right-click the surface of shallow 1-block water OR the submerged Mud/Dirt/Clay/Farmland below it!
 * - Cannot be planted on dry land.
 */
public class RiceSeedItem extends BlockItem {
	public RiceSeedItem(Block block, Properties properties) {
		super(block, properties);
	}

	private boolean tryPlantInWater(Level level, Player player, ItemStack stack, BlockPos waterPos) {
		BlockState cur = level.getBlockState(waterPos);
		if (!cur.is(Blocks.WATER) || !cur.getFluidState().isSource()) {
			return false;
		}
		if (!level.getFluidState(waterPos.above()).isEmpty()) {
			return false;
		}
		if (!RiceCropBlock.isPaddySoil(level.getBlockState(waterPos.below()))) {
			return false;
		}
		if (!level.isClientSide()) {
			BlockState riceState = getBlock().defaultBlockState()
					.setValue(RiceCropBlock.AGE, 0)
					.setValue(RiceCropBlock.WATERLOGGED, true);
			level.setBlock(waterPos, riceState, Block.UPDATE_ALL);
			level.gameEvent(GameEvent.BLOCK_PLACE, waterPos, GameEvent.Context.of(player, riceState));
			level.playSound(null, waterPos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.9f, 1.05f);
			level.playSound(null, waterPos, SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.BLOCKS, 0.25f, 1.35f);
			if (player != null && !ModRegistry.isCreative(player)) {
				stack.shrink(1);
			}
		}
		return true;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos clicked = context.getClickedPos();
		Player player = context.getPlayer();
		// Clicking submerged mud/dirt/clay/farmland under 1 block of water -> plant directly in water!
		if (tryPlantInWater(level, player, context.getItemInHand(), clicked.above())) {
			return InteractionResult.SUCCESS;
		}
		// Never allow dry-land planting — show gentle hint!
		if (!level.isClientSide() && player instanceof ServerPlayer sp) {
			sp.sendSystemMessage(Component.translatable("message.vnmod.rice.need_water"), true);
		}
		return InteractionResult.PASS;
	}

	//? if >=1.21.2 {
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (hit.getType() == HitResult.Type.BLOCK) {
			if (tryPlantInWater(level, player, player.getItemInHand(hand), hit.getBlockPos())) {
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.PASS;
	}
	//?} else {
	/*@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (hit.getType() == HitResult.Type.BLOCK) {
			if (tryPlantInWater(level, player, player.getItemInHand(hand), hit.getBlockPos())) {
				return ModRegistry.toUseResult(player.getItemInHand(hand), InteractionResult.SUCCESS);
			}
		}
		return InteractionResultHolder.pass(player.getItemInHand(hand));
	}
	*///?}
}
