package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.item.CookingPotItem;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.block.GlassCupBlock.GlassLiquid;
import com.condoi.vnmod.feature.teaset.blockentity.WaterJugBlockEntity;
import com.condoi.vnmod.feature.teaset.item.AluminumTeapotItem;
import com.condoi.vnmod.feature.teaset.item.GlassCupItem;
import com.condoi.vnmod.feature.teaset.item.WaterJugItem;
import com.condoi.vnmod.feature.tobacco.TobaccoFeature;
import com.condoi.vnmod.feature.tobacco.item.BambooPipeItem;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Placeable 40L purified water dispenser jug (Bình Nước Lọc 40L).
 * Pours filtered water into glass cups (1), teapots (2), and bamboo pipes (1);
 * refilled with Water Buckets (+20 each, 2 buckets = full) or Water Bottles (+5).
 */
public class WaterJugBlock extends BaseEntityBlock {
	public interface JugWaterAccessor {
		int getWater();
		boolean tryConsume(int amount);
		int addWater(int amount);
	}
	//? if <26.3 {
	/*public static final MapCodec<WaterJugBlock> CODEC = simpleCodec(WaterJugBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	private static final VoxelShape SHAPE = Block.box(3.5, 0.0, 3.5, 12.5, 23.5, 12.5);

	public WaterJugBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new WaterJugBlockEntity(pos, state);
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
		if (!(level.getBlockEntity(pos) instanceof WaterJugBlockEntity jugBe)) {
			return InteractionResult.PASS;
		}
		JugWaterAccessor accessor = new JugWaterAccessor() {
			@Override public int getWater() { return jugBe.getWater(); }
			@Override public boolean tryConsume(int amount) { return jugBe.tryConsume(amount); }
			@Override public int addWater(int amount) { return jugBe.addWater(amount); }
		};
		InteractionResult res = handleJugItemInteraction(accessor, stack, level, pos, player, hand, null);
		return res != InteractionResult.PASS ? res : ModRegistry.tryWithEmptyHand();
	}

	/**
	 * Shared interaction logic for both standalone {@link WaterJugBlock} and a jug placed on {@link PlasticTableBlock}.
	 */
	public static InteractionResult handleJugItemInteraction(
			JugWaterAccessor jug,
			ItemStack stack,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			Runnable onMutated
	) {
		boolean consume = !ModRegistry.isCreative(player);

		// 1. Pour filtered water into held glass cup (1 unit)
		if (stack.is(TeaSetFeature.GLASS_CUP.asItem()) && GlassCupItem.getLiquid(stack) == GlassLiquid.NONE) {
			if (jug.getWater() < WaterJugItem.GLASS_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.empty"));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide() && (!consume || jug.tryConsume(WaterJugItem.GLASS_COST))) {
				if (onMutated != null) onMutated.run();
				int iceUses = GlassCupItem.getIceUses(stack);
				ItemStack filled = GlassCupItem.createStack(iceUses, GlassLiquid.WATER);
				if (consume) {
					if (stack.getCount() == 1) {
						player.setItemInHand(hand, filled);
					} else {
						stack.shrink(1);
						ModRegistry.giveItem(player, filled);
					}
				} else {
					ModRegistry.giveItem(player, filled);
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.25f);
				sendActionBar(player, Component.translatable("message.vnmod.water_jug.poured_glass",
						jug.getWater(), WaterJugItem.MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Fill empty aluminum teapot with filtered water (2 units)
		if (stack.is(TeaSetFeature.ALUMINUM_TEAPOT.asItem()) && AluminumTeapotItem.isCompletelyEmpty(stack)) {
			if (jug.getWater() < WaterJugItem.TEAPOT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							WaterJugItem.TEAPOT_COST, jug.getWater()));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide() && (!consume || jug.tryConsume(WaterJugItem.TEAPOT_COST))) {
				if (onMutated != null) onMutated.run();
				AluminumTeapotItem.setHasWater(stack, true);
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.1f);
				sendActionBar(player, Component.translatable("message.vnmod.teapot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		// 2b. Fill empty cooking pot with filtered water (2 units)
		if (stack.is(SpiceFeature.COOKING_POT_ITEM) && CookingPotItem.isEmpty(stack)) {
			if (jug.getWater() < WaterJugItem.POT_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.not_enough",
							WaterJugItem.POT_COST, jug.getWater()));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide() && (!consume || jug.tryConsume(WaterJugItem.POT_COST))) {
				if (onMutated != null) onMutated.run();
				CookingPotItem.setHasWater(stack, true);
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.05f);
				sendActionBar(player, Component.translatable("message.vnmod.cooking_pot.water_filled"));
			}
			return InteractionResult.SUCCESS;
		}

		// 3. Refill held Bamboo Pipe with filtered water (1 unit)
		if (stack.is(TobaccoFeature.BAMBOO_PIPE) && BambooPipeItem.getWater(stack) < BambooPipeItem.MAX_WATER) {
			if (jug.getWater() < WaterJugItem.PIPE_COST) {
				if (!level.isClientSide()) {
					sendActionBar(player, Component.translatable("message.vnmod.water_jug.empty"));
				}
				return InteractionResult.CONSUME;
			}
			if (!level.isClientSide() && (!consume || jug.tryConsume(WaterJugItem.PIPE_COST))) {
				if (onMutated != null) onMutated.run();
				BambooPipeItem.setWater(stack, BambooPipeItem.MAX_WATER);
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.bamboo_pipe.refilled",
						BambooPipeItem.MAX_WATER, BambooPipeItem.MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		// 4. Refill jug from Water Bucket (+20, 2 buckets = 40 full) or Water Bottle (+5)
		if (stack.is(Items.WATER_BUCKET) && jug.getWater() < WaterJugItem.MAX_WATER) {
			if (!level.isClientSide()) {
				jug.addWater(WaterJugItem.BUCKET_REFILL);
				if (onMutated != null) onMutated.run();
				if (consume) {
					player.setItemInHand(hand, new ItemStack(Items.BUCKET));
				}
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.water_jug.refilled",
						jug.getWater(), WaterJugItem.MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		if (stack.is(Items.POTION) && jug.getWater() < WaterJugItem.MAX_WATER) {
			if (!level.isClientSide()) {
				jug.addWater(WaterJugItem.BOTTLE_REFILL);
				if (onMutated != null) onMutated.run();
				if (consume) {
					stack.shrink(1);
					ModRegistry.giveItem(player, new ItemStack(Items.GLASS_BOTTLE));
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.water_jug.refilled",
						jug.getWater(), WaterJugItem.MAX_WATER));
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof WaterJugBlockEntity jugBe) {
			sendActionBar(player, Component.translatable("message.vnmod.water_jug.status",
					jugBe.getWater(), WaterJugItem.MAX_WATER));
		}
		return InteractionResult.SUCCESS;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
