package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.SteamerBlockEntity;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Xửng Hấp Tre (Vietnamese Bamboo Steamer):
 * - Place directly on top of a boiling CookingPotBlock (or another steaming SteamerBlock!).
 * - Holds up to 4 items (Hỗn Hợp Chả Trứng -> Chả Trứng, Da Heo -> Da Heo Luộc, Bắp, Khoai Lang).
 * - Shift+Right-Click toggles lid; closes lid to steam food in 12 seconds!
 */
public class SteamerBlock extends Block implements EntityBlock {
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	public static final BooleanProperty STEAMING = BooleanProperty.create("steaming");

	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 8.0, 14.0);

	public SteamerBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(OPEN, true)
				.setValue(STEAMING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(OPEN, STEAMING);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new SteamerBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return type == SpiceFeature.STEAMER_BE
				? (lvl, p, st, be) -> SteamerBlockEntity.serverTick(lvl, p, st, (SteamerBlockEntity) be)
				: null;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(STEAMING)) return;
		if (random.nextInt(3) == 0) {
			double x = pos.getX() + 0.3 + random.nextDouble() * 0.4;
			double y = pos.getY() + 0.55;
			double z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
			level.addParticle(ParticleTypes.CLOUD, x, y, z, 0.0, 0.04, 0.0);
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
		if (stack.is(SpiceFeature.STEAMER_ITEM)) {
			BlockPos above = pos.above();
			if (level.getBlockState(above).canBeReplaced()) {
				if (!level.isClientSide()) {
					if (state.hasProperty(OPEN) && !state.getValue(OPEN)) {
						level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
					}
					level.setBlock(above, SpiceFeature.STEAMER.defaultBlockState(), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) {
						stack.shrink(1);
					}
					level.playSound(null, above, SoundEvents.BAMBOO_WOOD_PLACE, SoundSource.BLOCKS, 0.9f, 1.0f);
				}
				return true;
			}
			return false;
		}
		if (!(level.getBlockEntity(pos) instanceof SteamerBlockEntity be)) {
			return false;
		}
		if (SteamerBlockEntity.getCode(stack) != 0) {
			if (!level.isClientSide()) {
				if (!state.getValue(OPEN)) {
					level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
				}
				if (be.tryPlace(stack)) {
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_PLACE, SoundSource.BLOCKS, 0.8f, 1.15f);
					if (!SteamerBlockEntity.hasSteamSource(level, pos)) {
						sendActionBar(player, Component.translatable("message.vnmod.steamer.need_pot"));
					} else {
						sendActionBar(player, Component.translatable("message.vnmod.steamer.close_lid"));
					}
				} else {
					sendActionBar(player, Component.translatable("message.vnmod.steamer.full"));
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
		if (!(level.getBlockEntity(pos) instanceof SteamerBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			if (player.isShiftKeyDown()) {
				boolean nowOpen = !state.getValue(OPEN);
				level.setBlock(pos, state.setValue(OPEN, nowOpen), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8f, nowOpen ? 1.2f : 0.9f);
				if (!nowOpen && !SteamerBlockEntity.hasSteamSource(level, pos)) {
					sendActionBar(player, Component.translatable("message.vnmod.steamer.need_pot"));
				}
				return InteractionResult.SUCCESS;
			}
			if (!state.getValue(OPEN)) {
				// Opening closed lid
				level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.8f, 1.1f);
				return InteractionResult.SUCCESS;
			}
			ItemStack taken = be.takeOne();
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7f, 1.1f);
				return InteractionResult.SUCCESS;
			}
			// Empty & open -> close lid
			level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8f, 0.9f);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SteamerBlockEntity be) {
			for (int i = 0; i < SteamerBlockEntity.MAX_SLOTS; i++) {
				ItemStack st = be.getDisplayStack(i);
				if (!st.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, st);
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
