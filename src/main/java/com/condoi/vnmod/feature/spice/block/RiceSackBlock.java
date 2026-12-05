package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.RiceSackBlockEntity;
import com.condoi.vnmod.feature.spice.item.RiceSackItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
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
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vietnamese 3D Burlap Rice Sack (Bao Đựng Gạo - 128 capacity):
 * - Placeable block with Closed (tied) and Open (rolled-down collar showing Brown/White Rice inside!) states.
 * - Closed sack: Right-Click to Open; Shift+Right-Click (or mine) to pick up preserving exact NBT!
 * - Open sack: Right-Click with Brown/White Rice to deposit (up to 128); empty hand to scoop 16 out;
 *   Shift+Right-Click empty hand to Close!
 */
public class RiceSackBlock extends Block implements EntityBlock {
	public enum SackContent implements StringRepresentable {
		EMPTY("empty"),
		BROWN_RICE("brown_rice"),
		WHITE_RICE("white_rice");

		private final String name;

		SackContent(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<SackContent> CONTENT = EnumProperty.create("content", SackContent.class);
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

	private static final VoxelShape SHAPE_CLOSED = Block.box(2.2, 0.0, 2.6, 13.8, 15.0, 13.4);
	private static final VoxelShape SHAPE_OPEN   = Block.box(2.0, 0.0, 2.2, 14.0, 12.8, 13.8);

	public RiceSackBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(CONTENT, SackContent.EMPTY)
				.setValue(OPEN, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, CONTENT, OPEN);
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
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(OPEN) ? SHAPE_OPEN : SHAPE_CLOSED;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new RiceSackBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof RiceSackBlockEntity be) {
			SackContent c = RiceSackItem.getContent(stack);
			int amt = RiceSackItem.getCount(stack);
			be.setCount(amt);
			if (state.getValue(CONTENT) != c) {
				level.setBlock(pos, state.setValue(CONTENT, c), Block.UPDATE_ALL);
			}
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		return handleItemUse(stack, state, level, pos, player, hand);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		return ModRegistry.toItemInteraction(handleItemUse(stack, state, level, pos, player, hand));
	}
	*///?}

	private InteractionResult handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (!(level.getBlockEntity(pos) instanceof RiceSackBlockEntity be)) {
			return ModRegistry.tryWithEmptyHand();
		}
		boolean isBrown = stack.is(SpiceFeature.BROWN_RICE);
		boolean isWhite = stack.is(SpiceFeature.WHITE_RICE);
		if (isBrown || isWhite) {
			if (!state.getValue(OPEN)) {
				if (!level.isClientSide() && player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.rice_sack.open_first"), true);
				}
				return InteractionResult.SUCCESS;
			}
			SackContent incoming = isBrown ? SackContent.BROWN_RICE : SackContent.WHITE_RICE;
			if (!level.isClientSide()) {
				int added = be.tryDeposit(incoming, stack, !ModRegistry.isCreative(player));
				if (added > 0) {
					level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.75f, 1.25f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.rice_sack.deposited",
								added, be.getCount(), RiceSackItem.MAX_CAPACITY), true);
					}
				} else if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.rice_sack.full_or_mismatch",
							be.getCount(), RiceSackItem.MAX_CAPACITY), true);
				}
			}
			return InteractionResult.SUCCESS;
		}
		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof RiceSackBlockEntity be)) {
			return InteractionResult.PASS;
		}
		boolean isOpen = state.getValue(OPEN);
		if (!level.isClientSide()) {
			if (!isOpen) {
				if (player.isShiftKeyDown()) {
					// Pick up closed sack preserving all NBT (up to 128 rice)!
					ItemStack sackStack = be.toSackItem(state);
					be.markPickedUp();
					level.removeBlock(pos, false);
					ModRegistry.giveItem(player, sackStack);
					level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 0.7f, 1.1f);
				} else {
					// Open the sack mouth!
					level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
					level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.75f, 1.2f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.rice_sack.opened",
								be.getCount(), RiceSackItem.MAX_CAPACITY), true);
					}
				}
				return InteractionResult.SUCCESS;
			} else {
				if (player.isShiftKeyDown() || be.getCount() <= 0) {
					// Close the sack mouth!
					level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_ALL);
					level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.75f, 0.95f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.rice_sack.closed"), true);
					}
				} else {
					// Scoop up to 16 rice out of open sack!
					ItemStack scooped = be.tryWithdraw(16);
					if (!scooped.isEmpty()) {
						ModRegistry.giveItem(player, scooped);
						level.playSound(null, pos, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.65f, 1.25f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.rice_sack.withdrawn",
									scooped.getCount(), be.getCount(), RiceSackItem.MAX_CAPACITY), true);
						}
					}
				}
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof RiceSackBlockEntity be && !be.isPickedUp()) {
			if (!ModRegistry.isCreative(player) || be.getCount() > 0) {
				ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, be.toSackItem(state));
				drop.setDefaultPickUpDelay();
				level.addFreshEntity(drop);
			}
			be.markPickedUp();
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RiceSackBlockEntity be && !be.isPickedUp()) {
			be.markPickedUp();
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, be.toSackItem(state));
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
