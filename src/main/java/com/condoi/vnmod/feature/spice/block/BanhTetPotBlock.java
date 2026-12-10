package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.BanhTetPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Nồi To Đế Dày Nấu Bánh Tét 3D (Heavy-Bottomed Vietnamese Cauldron for Boiling Bánh Tét):
 * - Holds up to 6 Raw Bánh Tét rolls at once!
 * - Place over Bếp Củi (FirewoodPile lit), Campfire, Fire, or Magma Block.
 * - Add Raw Bánh Tét -> Pour Water Bucket -> Close heavy lid with empty hand -> Boils -> Collect Cooked Bánh Tét!
 */
public class BanhTetPotBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<BanhTetPotBlock> CODEC = simpleCodec(BanhTetPotBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum PotStage implements StringRepresentable {
		EMPTY("empty"),
		LOADED("loaded"),
		WATER("water"),
		BOILING("boiling"),
		DONE("done");

		private final String name;
		PotStage(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<PotStage> STAGE = EnumProperty.create("stage", PotStage.class);
	public static final BooleanProperty LID = BooleanProperty.create("lid");
	private static final VoxelShape SHAPE = Block.box(0.5, 0.0, 0.5, 15.5, 14.5, 15.5);

	public BanhTetPotBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(STAGE, PotStage.EMPTY)
				.setValue(LID, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, STAGE, LID);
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
		return new BanhTetPotBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, SpiceFeature.BANH_TET_POT_BE, BanhTetPotBlockEntity::serverTick);
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return handleInteract(stack, state, level, pos, player, hand);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		InteractionResult res = handleInteract(stack, state, level, pos, player, hand);
		return res.consumesAction() ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		return handleInteract(ItemStack.EMPTY, state, level, pos, player, InteractionHand.MAIN_HAND);
	}

	private static InteractionResult handleInteract(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (!(level.getBlockEntity(pos) instanceof BanhTetPotBlockEntity be)) {
			return InteractionResult.PASS;
		}
		PotStage stage = state.getValue(STAGE);
		boolean hasLid = state.getValue(LID);

		// 1. Collect cooked Bánh Tét when done!
		if (stage == PotStage.DONE) {
			if (!level.isClientSide()) {
				if (hasLid) {
					level.setBlock(pos, state.setValue(LID, false), Block.UPDATE_ALL);
					level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.7f, 1.1f);
				}
				ItemStack cooked = be.takeCookedBanhTet();
				if (!cooked.isEmpty()) {
					ModRegistry.giveItem(player, cooked);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.9f, 1.0f);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Add Raw Bánh Tét or Bánh Chưng (up to 6 per batch when lid is open and not boiling)
		boolean isRawTet = stack.is(SpiceFeature.RAW_BANH_TET);
		boolean isRawChung = stack.is(SpiceFeature.RAW_BANH_CHUNG);
		if ((isRawTet || isRawChung) && !hasLid && (stage == PotStage.EMPTY || stage == PotStage.LOADED || stage == PotStage.WATER)) {
			if (!level.isClientSide()) {
				if (be.tryAddRawBanh(isRawChung)) {
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.8f, 0.95f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.banh_tet_pot_loaded",
								be.getCount(), BanhTetPotBlockEntity.MAX_ROLLS), true);
					}
				} else if (player instanceof ServerPlayer sp) {
					String key = (be.getCount() >= BanhTetPotBlockEntity.MAX_ROLLS)
							? "message.vnmod.banh_tet_pot_full"
							: "message.vnmod.banh_tet_pot_mismatch";
					sp.sendSystemMessage(Component.translatable(key), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 3. Pour Water Bucket
		if (stack.is(Items.WATER_BUCKET) && !hasLid && (stage == PotStage.EMPTY || stage == PotStage.LOADED)) {
			if (!level.isClientSide() && be.tryAddWater()) {
				if (!ModRegistry.isCreative(player)) {
					player.setItemInHand(hand, new ItemStack(Items.BUCKET));
				}
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.9f, 1.0f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.banh_tet_pot_close_lid"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 4. Empty hand: toggle heavy lid or show boiling progress!
		if (stack.isEmpty()) {
			if (!level.isClientSide()) {
				if (stage == PotStage.BOILING) {
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.banh_tet_pot_boiling",
								be.getCookPercent(), be.getCount()), true);
					}
				} else {
					boolean nextLid = !hasLid;
					level.setBlock(pos, state.setValue(LID, nextLid), Block.UPDATE_ALL);
					level.playSound(null, pos, nextLid ? SoundEvents.IRON_TRAPDOOR_CLOSE : SoundEvents.IRON_TRAPDOOR_OPEN,
							SoundSource.BLOCKS, 0.75f, 0.95f);
					if (nextLid && player instanceof ServerPlayer sp) {
						if (be.getCount() <= 0) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.banh_tet_pot_need_rolls"), true);
						} else if (!be.hasWater()) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.banh_tet_pot_need_water"), true);
						} else if (!CookingPotBlockEntity.isHeated(level, pos)) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.banh_tet_pot_need_fire"), true);
						} else {
							sp.sendSystemMessage(Component.translatable("message.vnmod.banh_tet_pot_started"), true);
						}
					}
				}
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}
}
