package com.condoi.vnmod.feature.tobacco.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.item.FireStarterItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.tobacco.blockentity.BambooPipeBlockEntity;
import com.condoi.vnmod.feature.tobacco.item.BambooPipeItem;
import com.condoi.vnmod.feature.tobacco.item.RusticTobaccoPouchItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Placeable bamboo water pipe block (điếu cày).
 * Players can refill water, pack shredded rustic tobacco, smoke directly, or Shift+Right-Click to pick it up.
 */
public class BambooPipeBlock extends HorizontalDirectionalBlock implements EntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<BambooPipeBlock> CODEC = simpleCodec(BambooPipeBlock::new);

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	*///?}
	private static final VoxelShape SHAPE_NS = Block.box(6.0, 0.0, 0.2, 10.0, 5.0, 15.8);
	private static final VoxelShape SHAPE_EW = Block.box(0.2, 0.0, 6.0, 15.8, 5.0, 10.0);

	public BambooPipeBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new BambooPipeBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (level.getBlockEntity(pos) instanceof BambooPipeBlockEntity pipeBe) {
			pipeBe.loadFromStack(stack);
		}
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(FACING).getAxis() == Direction.Axis.X ? SHAPE_EW : SHAPE_NS;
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
		return handleItemUse(stack, state, level, pos, player, hand, hitResult);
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
		return ModRegistry.toItemInteraction(handleItemUse(stack, state, level, pos, player, hand, hitResult));
	}
	*///?}

	private InteractionResult handleItemUse(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof BambooPipeBlockEntity pipeBe)) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			return pickUpPipe(level, pos, player, pipeBe);
		}

		if (stack.is(TeaSetFeature.WATER_JUG_20L.asItem()) && pipeBe.getWater() < BambooPipeItem.MAX_WATER) {
			boolean consume = !ModRegistry.isCreative(player);
			if (WaterJugItem.getWater(stack) < WaterJugItem.PIPE_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.empty"));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide() && (!consume || WaterJugItem.tryConsume(stack, WaterJugItem.PIPE_COST))) {
				pipeBe.setWater(BambooPipeItem.MAX_WATER);
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.refilled",
						BambooPipeItem.MAX_WATER, BambooPipeItem.MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		if (stack.is(Items.POTION) && pipeBe.getWater() < BambooPipeItem.MAX_WATER) {
			if (!level.isClientSide()) {
				pipeBe.setWater(BambooPipeItem.MAX_WATER);
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
					ModRegistry.giveItem(player, new ItemStack(Items.GLASS_BOTTLE));
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.refilled",
						BambooPipeItem.MAX_WATER, BambooPipeItem.MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		boolean isLooseTobacco = stack.is(TobaccoFeature.RUSTIC_TOBACCO_SHREDDED);
		boolean isTobaccoPouch = stack.is(TobaccoFeature.RUSTIC_TOBACCO_POUCH)
				&& RusticTobaccoPouchItem.getStored(stack) > 0;
		if ((isLooseTobacco || isTobaccoPouch) && !pipeBe.isLoaded()) {
			if (pipeBe.getWater() <= 0) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.no_water"));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide()) {
				if (!ModRegistry.isCreative(player)) {
					if (isLooseTobacco) {
						stack.shrink(1);
					} else {
						RusticTobaccoPouchItem.tryConsumeOne(stack);
					}
				}
				pipeBe.setLoaded(true);
				level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.8f, 1.1f);
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.loaded_block"));
			}
			return InteractionResult.SUCCESS;
		}

		if (FireStarterItem.isFireStarter(stack)) {
			return trySmokePlacedPipe(level, pos, player, pipeBe, () -> {
				if (!ModRegistry.isCreative(player)) {
					ModRegistry.hurtAndBreak(stack, 1, player, hand);
				}
				return true;
			});
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof BambooPipeBlockEntity pipeBe)) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			return pickUpPipe(level, pos, player, pipeBe);
		}

		return trySmokePlacedPipe(level, pos, player, pipeBe, () -> FireStarterItem.consumeFireStarterCharge(player));
	}

	private static InteractionResult trySmokePlacedPipe(
			Level level,
			BlockPos pos,
			Player player,
			BambooPipeBlockEntity pipeBe,
			java.util.function.BooleanSupplier consumeIgnition
	) {
		if (pipeBe.getWater() <= 0) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.no_water"));
			}
			return InteractionResult.SUCCESS;
		}

		if (!pipeBe.isLoaded()) {
			if (!level.isClientSide()) {
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.no_tobacco"));
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
			if (!consumeIgnition.getAsBoolean()) {
				sendActionBar(player, Component.translatable("message.vnmod.smoking.need_lighter"));
				return InteractionResult.CONSUME;
			}
			level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.55f, 1.1f);
			BambooPipeItem.applySmokeEffects(serverLevel, player);
			if (!ModRegistry.isCreative(player)) {
				pipeBe.setWater(pipeBe.getWater() - 1);
			}
			pipeBe.setLoaded(false);
		}

		return InteractionResult.SUCCESS;
	}

	public static InteractionResult handleShiftPickup(Player player, Level level, BlockPos pos, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		if (!(level.getBlockState(pos).getBlock() instanceof BambooPipeBlock)) {
			return InteractionResult.PASS;
		}
		if (level.getBlockEntity(pos) instanceof BambooPipeBlockEntity pipeBe) {
			return pickUpPipe(level, pos, player, pipeBe);
		}
		return InteractionResult.PASS;
	}

	private static InteractionResult pickUpPipe(Level level, BlockPos pos, Player player, BambooPipeBlockEntity pipeBe) {
		if (!level.isClientSide()) {
			ItemStack picked = pipeBe.toItemStack();
			level.removeBlock(pos, false);
			ModRegistry.giveItem(player, picked);
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
		}
		return InteractionResult.SUCCESS;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
