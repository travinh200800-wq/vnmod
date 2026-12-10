package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.SmokingRackBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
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
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.EntityBlock;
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
import org.jetbrains.annotations.Nullable;

/**
 * Giàn Gác Bếp / Giàn Phơi Hun Khói (Floating Legless Horizontal Rack):
 * - Hangs horizontally in mid-air with NO legs (y = 11..14).
 * - Place up to 4 pieces of Thịt Trâu Ướp flat on top of the rack.
 * - Detects any lit Campfire or hot Firewood Pile in a 3x3x3 area below (dx=-1..1, dz=-1..1, dy=1..3)!
 */
public class SmokingRackBlock extends Block implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty SMOKING = BooleanProperty.create("smoking");

	private static final VoxelShape SHAPE_NORTH = Block.box(0.0, 9.0, 8.5, 16.0, 15.5, 16.0);
	private static final VoxelShape SHAPE_SOUTH = Block.box(0.0, 9.0, 0.0, 16.0, 15.5, 7.5);
	private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 9.0, 0.0, 7.5, 15.5, 16.0);
	private static final VoxelShape SHAPE_WEST  = Block.box(8.5, 9.0, 0.0, 16.0, 15.5, 16.0);

	public SmokingRackBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(SMOKING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SMOKING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction clicked = context.getClickedFace();
		Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
		return this.defaultBlockState()
				.setValue(FACING, facing)
				.setValue(SMOKING, hasHeatSourceBelow(context.getLevel(), context.getClickedPos()));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case SOUTH -> SHAPE_SOUTH;
			case EAST -> SHAPE_EAST;
			case WEST -> SHAPE_WEST;
			default -> SHAPE_NORTH;
		};
	}

	/**
	 * Scans a 3-wide x 3-deep x 3-high zone below the rack (dx=-1..1, dz=-1..1, dy=1..3)
	 * for a lit Campfire or hot Firewood Pile.
	 */
	public static boolean hasHeatSourceBelow(Level level, BlockPos pos) {
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dy = 1; dy <= 3; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					cursor.set(pos.getX() + dx, pos.getY() - dy, pos.getZ() + dz);
					BlockState below = level.getBlockState(cursor);
					if (below.getBlock() instanceof CampfireBlock
							&& below.hasProperty(CampfireBlock.LIT)
							&& below.getValue(CampfireBlock.LIT)) {
						return true;
					}
					if (below.getBlock() instanceof FirewoodPileBlock
							&& below.hasProperty(FirewoodPileBlock.STAGE)
							&& below.getValue(FirewoodPileBlock.STAGE).isHot()) {
						return true;
					}
				}
			}
		}
		return false;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new SmokingRackBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return type == SpiceFeature.SMOKING_RACK_BE
				? (lvl, p, st, be) -> SmokingRackBlockEntity.serverTick(lvl, p, st, (SmokingRackBlockEntity) be)
				: null;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(SMOKING)) return;
		if (random.nextInt(2) == 0) {
			double x = pos.getX() + 0.25 + random.nextDouble() * 0.5;
			double y = pos.getY() + 0.92;
			double z = pos.getZ() + 0.25 + random.nextDouble() * 0.5;
			level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0.0, 0.045, 0.0);
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return handleItemUse(stack, level, pos, player)
				? InteractionResult.SUCCESS
				: super.useItemOn(stack, state, level, pos, player, hand, hit);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return handleItemUse(stack, level, pos, player)
				? ItemInteractionResult.SUCCESS
				: ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	private boolean handleItemUse(ItemStack stack, Level level, BlockPos pos, Player player) {
		if (!(level.getBlockEntity(pos) instanceof SmokingRackBlockEntity be)) {
			return false;
		}
		if (SmokingRackBlockEntity.canSmoke(stack)) {
			if (!level.isClientSide()) {
				if (be.tryHang(stack)) {
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 0.95f);
					if (!hasHeatSourceBelow(level, pos)) {
						sendActionBar(player, Component.translatable("message.vnmod.smoking_rack.need_fire"));
					}
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.smoking_rack.full"));
				}
			}
			return true;
		}
		return false;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof SmokingRackBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			ItemStack taken = be.takeOne();
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7f, 1.1f);
				return InteractionResult.SUCCESS;
			}
			if (!hasHeatSourceBelow(level, pos)) {
				sendActionBar(player, Component.translatable("message.vnmod.smoking_rack.need_fire"));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SmokingRackBlockEntity be) {
			for (int i = 0; i < SmokingRackBlockEntity.MAX_SLOTS; i++) {
				ItemStack st = be.getDisplayStack(i);
				if (!st.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, st);
				}
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
