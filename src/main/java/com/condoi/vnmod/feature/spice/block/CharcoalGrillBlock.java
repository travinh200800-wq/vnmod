package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.CharcoalGrillBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Bếp Nướng Than Hoa (Vietnamese Street Charcoal Grill):
 * - Fuel with Coal/Charcoal to glow red-hot (LIT = true).
 * - Holds up to 4 items on the iron grate (Sườn Heo -> Sườn Nướng, Bắp, Khoai Lang, Thịt...).
 */
public class CharcoalGrillBlock extends Block implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 13.0, 15.0);

	public CharcoalGrillBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, LIT);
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
		return new CharcoalGrillBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return type == SpiceFeature.CHARCOAL_GRILL_BE
				? (lvl, p, st, be) -> CharcoalGrillBlockEntity.serverTick(lvl, p, st, (CharcoalGrillBlockEntity) be)
				: null;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) return;
		if (random.nextInt(3) == 0) {
			double x = pos.getX() + 0.25 + random.nextDouble() * 0.5;
			double y = pos.getY() + 0.85;
			double z = pos.getZ() + 0.25 + random.nextDouble() * 0.5;
			level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.03, 0.0);
			if (random.nextInt(3) == 0) {
				level.addParticle(ParticleTypes.FLAME, x, pos.getY() + 0.65, z, 0.0, 0.01, 0.0);
			}
		}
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
		return handleItemUse(stack, state, level, pos, player)
				? InteractionResult.SUCCESS
				: super.useItemOn(stack, state, level, pos, player, hand, hitResult);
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
		return handleItemUse(stack, state, level, pos, player)
				? ItemInteractionResult.SUCCESS
				: ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	private boolean handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
		if (!(level.getBlockEntity(pos) instanceof CharcoalGrillBlockEntity be)) {
			return false;
		}
		if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
			if (!level.isClientSide()) {
				be.addFuel(2400);
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.6f, 1.1f);
				sendActionBar(player, Component.translatable("message.vnmod.charcoal_grill.fueled"));
			}
			return true;
		}
		if (CharcoalGrillBlockEntity.getCode(stack) != 0) {
			if (!level.isClientSide()) {
				if (be.tryPlace(stack)) {
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
					if (!state.getValue(LIT)) {
						sendActionBar(player, Component.translatable("message.vnmod.charcoal_grill.need_fuel"));
					}
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.charcoal_grill.full"));
				}
			}
			return true;
		}
		return false;
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof CharcoalGrillBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			ItemStack taken = be.takeOne();
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7f, 1.1f);
				return InteractionResult.SUCCESS;
			}
			if (!state.getValue(LIT)) {
				sendActionBar(player, Component.translatable("message.vnmod.charcoal_grill.need_fuel"));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CharcoalGrillBlockEntity be) {
			for (int i = 0; i < CharcoalGrillBlockEntity.MAX_SLOTS; i++) {
				ItemStack st = be.getDisplayStack(i);
				if (!st.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5, st);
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
