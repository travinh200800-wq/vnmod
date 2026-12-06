package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.RicePaperRackBlockEntity;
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
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Phên Tre Phơi Bánh Tráng (Traditional Vietnamese Bamboo Rice Paper Drying Rack):
 * Holds up to 3 sheets of Wet Rice Paper (Bánh Tráng Ướt) and sun-dries them outdoors into crisp Bánh Tráng Khô!
 */
public class RicePaperRackBlock extends Block implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final IntegerProperty SHEETS = IntegerProperty.create("sheets", 0, 3);
	public static final BooleanProperty DRIED = BooleanProperty.create("dried");

	private static final VoxelShape SHAPE = Block.box(0.5, 0.0, 0.5, 15.5, 11.0, 15.5);

	public RicePaperRackBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(SHEETS, 0)
				.setValue(DRIED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SHEETS, DRIED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new RicePaperRackBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return type == SpiceFeature.RICE_PAPER_RACK_BE
				? (lvl, p, st, be) -> RicePaperRackBlockEntity.serverTick(lvl, p, st, (RicePaperRackBlockEntity) be)
				: null;
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		return handleItemUse(stack, state, level, pos, player)
				? InteractionResult.SUCCESS
				: ModRegistry.tryWithEmptyHand();
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		return handleItemUse(stack, state, level, pos, player)
				? ItemInteractionResult.SUCCESS
				: ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	private boolean handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
		if (stack.is(SpiceFeature.RICE_PAPER)) {
			if (!level.isClientSide() && player instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.rice_paper_rack.already_dry"), true);
			}
			return true;
		}
		if (stack.is(SpiceFeature.WET_RICE_PAPER)) {
			int cur = state.getValue(SHEETS);
			boolean wasDried = state.getValue(DRIED);
			if (wasDried && cur > 0) {
				// Auto-collect dried rice paper and place the new wet sheet seamlessly!
				if (!level.isClientSide()) {
					ModRegistry.giveItem(player, new ItemStack(SpiceFeature.RICE_PAPER, cur));
					cur = 0;
				}
			}
			if (cur < 3) {
				if (!level.isClientSide()) {
					int next = cur + 1;
					level.setBlock(pos, state.setValue(SHEETS, next).setValue(DRIED, false), Block.UPDATE_ALL);
					if (level.getBlockEntity(pos) instanceof RicePaperRackBlockEntity be) {
						be.resetDryTicks();
					}
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);
					boolean sunny = level.canSeeSky(pos.above()) && !level.isRaining() && level.getSkyDarken() < 4;
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable(
								sunny ? "message.vnmod.rice_paper_rack.placed" : "message.vnmod.rice_paper_rack.need_sun",
								next), true);
					}
				}
				return true;
			}
		}
		return false;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		int cur = state.getValue(SHEETS);
		if (cur <= 0) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			boolean dried = state.getValue(DRIED);
			ItemStack out = new ItemStack(dried ? SpiceFeature.RICE_PAPER : SpiceFeature.WET_RICE_PAPER, cur);
			ModRegistry.giveItem(player, out);
			level.setBlock(pos, state.setValue(SHEETS, 0).setValue(DRIED, false), Block.UPDATE_ALL);
			if (level.getBlockEntity(pos) instanceof RicePaperRackBlockEntity be) {
				be.resetDryTicks();
			}
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.75f, 1.15f);
			if (!dried && player instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.rice_paper_rack.still_wet"), true);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && !ModRegistry.isCreative(player)) {
			int cur = state.getValue(SHEETS);
			if (cur > 0) {
				popResource(level, pos, new ItemStack(state.getValue(DRIED) ? SpiceFeature.RICE_PAPER : SpiceFeature.WET_RICE_PAPER, cur));
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}
}
