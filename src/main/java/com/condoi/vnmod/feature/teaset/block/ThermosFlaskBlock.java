package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.blockentity.ThermosFlaskBlockEntity;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.ThermosFlaskItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
 * Placed Rang Dong vacuum thermos flask (Phích Nước Rạng Đông).
 */
public class ThermosFlaskBlock extends HorizontalDirectionalBlock implements EntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<ThermosFlaskBlock> CODEC = simpleCodec(ThermosFlaskBlock::new);

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	*///?}
	private static final VoxelShape SHAPE = Block.box(5.1, 0.0, 5.1, 10.9, 13.6, 10.9);

	public ThermosFlaskBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (level.getBlockEntity(pos) instanceof ThermosFlaskBlockEntity flaskBe) {
			flaskBe.loadFromStack(stack);
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ThermosFlaskBlockEntity(pos, state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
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
		if (!(level.getBlockEntity(pos) instanceof ThermosFlaskBlockEntity flaskBe)) {
			return InteractionResult.PASS;
		}

		if (stack.is(SpiceFeature.COOKING_POT_ITEM)) {
			if (CookingPotItem.hasBoilingWater(stack) && flaskBe.getCharges() < ThermosFlaskItem.MAX_CHARGES) {
				if (!level.isClientSide()) {
					flaskBe.setCharges(ThermosFlaskItem.MAX_CHARGES);
					CookingPotItem.setHasBoilingWater(stack, false);
					level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.filled",
							ThermosFlaskItem.MAX_CHARGES, ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}
			if (CookingPotItem.isEmpty(stack)) {
				if (flaskBe.getCharges() > 0) {
					if (!level.isClientSide() && flaskBe.tryConsumeOne()) {
						CookingPotItem.setHasBoilingWater(stack, true);
						level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.85f, 1.2f);
						sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.thermos_poured",
								flaskBe.getCharges(), ThermosFlaskItem.MAX_CHARGES));
					}
					return InteractionResult.SUCCESS;
				}
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.thermos.empty"));
				}
				return InteractionResult.CONSUME;
			}
		}

		if (stack.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem())) {
			// Boiling teapot -> fills thermos flask (3 charges)
			if (AluminumTeapotItem.hasBoilingWater(stack) && flaskBe.getCharges() < ThermosFlaskItem.MAX_CHARGES) {
				if (!level.isClientSide()) {
					flaskBe.setCharges(ThermosFlaskItem.MAX_CHARGES);
					AluminumTeapotItem.setHasBoilingWater(stack, false);
					level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.thermos.filled",
							ThermosFlaskItem.MAX_CHARGES, ThermosFlaskItem.MAX_CHARGES));
				}
				return InteractionResult.SUCCESS;
			}

			// Empty teapot -> receives 1 boiling-water charge from thermos
			if (AluminumTeapotItem.isCompletelyEmpty(stack)) {
				if (flaskBe.getCharges() > 0) {
					if (!level.isClientSide() && flaskBe.tryConsumeOne()) {
						AluminumTeapotItem.setHasBoilingWater(stack, true);
						level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.2f);
						sendActionBar(player, Component.translatable("message.vnmod.thermos.poured_to_pot",
								flaskBe.getCharges(), ThermosFlaskItem.MAX_CHARGES));
					}
					return InteractionResult.SUCCESS;
				}
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.thermos.empty"));
				}
				return InteractionResult.CONSUME;
			}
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
		if (!(level.getBlockEntity(pos) instanceof ThermosFlaskBlockEntity flaskBe)) {
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown()) {
			if (!level.isClientSide()) {
				ItemStack picked = flaskBe.toItemStack();
				level.removeBlock(pos, false);
				ModRegistry.giveItem(player, picked);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide()) {
			sendActionBar(player, Component.translatable("tooltip.vnmod.thermos.charges",
					flaskBe.getCharges(), ThermosFlaskItem.MAX_CHARGES));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()
				&& player.isCreative()
				&& level.getBlockEntity(pos) instanceof ThermosFlaskBlockEntity flaskBe
				&& flaskBe.getCharges() > 0) {
			ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, flaskBe.toItemStack());
			drop.setDefaultPickUpDelay();
			level.addFreshEntity(drop);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	//? if >=1.21.9 {
	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		return getAnalogOutput(level, pos);
	}
	//?} else {
	/*@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
		return getAnalogOutput(level, pos);
	}
	*///?}

	private static int getAnalogOutput(Level level, BlockPos pos) {
		if (level.getBlockEntity(pos) instanceof ThermosFlaskBlockEntity flaskBe) {
			return flaskBe.getCharges() * 5;
		}
		return 0;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
