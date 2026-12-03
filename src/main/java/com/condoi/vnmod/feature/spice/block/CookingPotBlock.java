package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.FirewoodPileBlockEntity;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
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
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Traditional Vietnamese Aluminum Cooking Pot (Nồi Luộc):
 * Fill with Water Bucket -> add up to 4 sweet potatoes -> boil over Campfire, Fire, Magma, or lit Firewood Pile!
 */
public class CookingPotBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<CookingPotBlock> CODEC = simpleCodec(CookingPotBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum PotStage implements StringRepresentable {
		EMPTY("empty"),
		WATER("water"),
		BOILING("boiling"),
		READY("ready");

		private final String name;

		PotStage(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<PotStage> STAGE = EnumProperty.create("stage", PotStage.class);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 8.0, 14.0);

	public CookingPotBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(STAGE, PotStage.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, STAGE);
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
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CookingPotBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
			Level level,
			BlockState state,
			BlockEntityType<T> blockEntityType
	) {
		return !level.isClientSide()
				? createTickerHelper(blockEntityType, SpiceFeature.COOKING_POT_BE, CookingPotBlockEntity::serverTick)
				: null;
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
		InteractionResult res = handleItemUse(stack, state, level, pos, player, hand);
		if (res != InteractionResult.PASS) {
			return res;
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
		InteractionResult res = handleItemUse(stack, state, level, pos, player, hand);
		if (res != InteractionResult.PASS) {
			return ModRegistry.toItemInteraction(res);
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}
	*///?}

	private InteractionResult handleItemUse(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand
	) {
		PotStage stage = state.getValue(STAGE);

		// 1. Fill empty pot with Water Bucket
		if (stage == PotStage.EMPTY && stack.is(Items.WATER_BUCKET)) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(STAGE, PotStage.WATER), Block.UPDATE_ALL);
				if (!ModRegistry.isCreative(player)) {
					player.setItemInHand(hand, new ItemStack(Items.BUCKET));
				}
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Add raw sweet potato into pot with water
		if (FirewoodPileBlockEntity.getTypeCode(stack) > 0) {
			if (stage == PotStage.EMPTY) {
				if (!level.isClientSide() && player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.cooking_pot.need_water"), true);
				}
				return InteractionResult.SUCCESS;
			}
			if ((stage == PotStage.WATER || stage == PotStage.BOILING)
					&& level.getBlockEntity(pos) instanceof CookingPotBlockEntity be) {
				if (!level.isClientSide()) {
					if (be.tryAddPotato(stack)) {
						if (!ModRegistry.isCreative(player)) stack.shrink(1);
						if (stage == PotStage.WATER) {
							level.setBlock(pos, state.setValue(STAGE, PotStage.BOILING), Block.UPDATE_ALL);
						}
						level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.5f, 1.3f);
						if (player instanceof ServerPlayer sp) {
							String key = CookingPotBlockEntity.isHeated(level, pos)
									? "message.vnmod.cooking_pot.boiling"
									: "message.vnmod.cooking_pot.need_heat";
							sp.sendSystemMessage(Component.translatable(key, be.getItemCount(), CookingPotBlockEntity.MAX_SLOTS), true);
						}
					} else if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.cooking_pot.full"), true);
					}
				}
				return InteractionResult.SUCCESS;
			}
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
		PotStage stage = state.getValue(STAGE);
		if (stage != PotStage.BOILING && stage != PotStage.READY) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CookingPotBlockEntity be) {
			ItemStack taken = be.tryTakeOne();
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.1f);
				if (be.isEmpty()) {
					// Boiled water evaporates after batch finishes; raw removal keeps water
					PotStage next = stage == PotStage.READY ? PotStage.EMPTY : PotStage.WATER;
					level.setBlock(pos, state.setValue(STAGE, next), Block.UPDATE_ALL);
				}
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && !ModRegistry.isCreative(player)) {
			if (level.getBlockEntity(pos) instanceof CookingPotBlockEntity be) {
				for (ItemStack drop : be.drainAll()) {
					popResource(level, pos, drop);
				}
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}
}
