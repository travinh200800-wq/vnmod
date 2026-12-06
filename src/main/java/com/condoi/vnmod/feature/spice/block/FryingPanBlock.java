package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.FryingPanBlockEntity;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.item.BastingBrushItem;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * Vietnamese Cast-Iron Frying Pan (Chảo):
 * Place on Campfire, Fire, Magma, hot Firewood Pile, or Tea Cart charcoal stove!
 */
public class FryingPanBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<FryingPanBlock> CODEC = simpleCodec(FryingPanBlock::new);
	*///?}
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	private static final VoxelShape SHAPE = Block.box(2.5, 0.0, 2.5, 13.5, 3.0, 13.5);

	public FryingPanBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	//? if <26.3 {
	/*@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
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
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FryingPanBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, SpiceFeature.FRYING_PAN_BE, FryingPanBlockEntity::serverTick);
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
		if (!(level.getBlockEntity(pos) instanceof FryingPanBlockEntity be)) {
			return ModRegistry.tryWithEmptyHand();
		}
		InteractionResult res = handlePanItemUse(be.getPanState(), level, pos, stack, player, hand, be::sync);
		return res == InteractionResult.PASS ? ModRegistry.tryWithEmptyHand() : res;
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
		if (!(level.getBlockEntity(pos) instanceof FryingPanBlockEntity be)) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		return ModRegistry.toItemInteraction(handlePanItemUse(be.getPanState(), level, pos, stack, player, hand, be::sync));
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof FryingPanBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (player.isShiftKeyDown() && be.getPanState().isEmpty()) {
			if (!level.isClientSide()) {
				level.removeBlock(pos, false);
				ModRegistry.giveItem(player, new ItemStack(SpiceFeature.FRYING_PAN_ITEM));
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.1f);
			}
			return InteractionResult.SUCCESS;
		}
		return handlePanEmptyHandUse(be.getPanState(), level, pos, player, be::sync);
	}

	public static InteractionResult handlePanItemUse(
			FryingPanBlockEntity.PanState pan,
			Level level,
			BlockPos soundPos,
			ItemStack stack,
			Player player,
			InteractionHand hand,
			Runnable onSync
	) {
		boolean consume = !ModRegistry.isCreative(player);

		// 1-3. Unified Glass Jar (Empty / Oil / Scallion Oil) interactions with Frying Pan
		if (stack.is(SpiceFeature.GLASS_JAR_ITEM)) {
			JarContents contents = KitchenJarItem.getContents(stack);
			if (contents == JarContents.EMPTY) {
				if (pan.tryTakeRoastedShrimpSalt()) {
				if (!level.isClientSide()) {
					if (consume) stack.shrink(1);
					ModRegistry.giveItem(player, KitchenJarItem.createShrimpChiliSaltJar(KitchenJarItem.SHRIMP_CHILI_SALT_MAX_USES));
					onSync.run();
					level.playSound(null, soundPos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.75f, 1.25f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.jar.filled_shrimp_chili_salt"), true);
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (contents == JarContents.EMPTY && pan.hasScallionOil()) {
					if (!level.isClientSide()) {
						pan.setHasLardOil(false);
						ItemStack oilJar = KitchenJarItem.createOilJar(KitchenJarItem.OIL_MAX_USES);
						if (consume) stack.shrink(1);
						ModRegistry.giveItem(player, oilJar);
						onSync.run();
						level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85f, 1.15f);
						if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.vnmod.pan.oil_scooped"), true);
					}
					return InteractionResult.SUCCESS;
				}
				if (pan.hasScallionOil()) {
					if (!level.isClientSide() && pan.scoopScallionOil()) {
						ItemStack sJar = KitchenJarItem.createScallionOilJar(KitchenJarItem.SCALLION_OIL_PER_PAN);
						if (consume) stack.shrink(1);
						ModRegistry.giveItem(player, sJar);
						onSync.run();
						level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85f, 1.2f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.pan.scallion_oil_scooped",
									KitchenJarItem.SCALLION_OIL_PER_PAN, KitchenJarItem.SCALLION_OIL_MAX_USES), true);
						}
					}
					return InteractionResult.SUCCESS;
				}
			} else if (contents == JarContents.SCALLION_OIL && pan.hasScallionOil()) {
				int cur = KitchenJarItem.getUses(stack);
				if (cur < KitchenJarItem.SCALLION_OIL_MAX_USES) {
					if (!level.isClientSide() && pan.scoopScallionOil()) {
						int next = Math.min(KitchenJarItem.SCALLION_OIL_MAX_USES, cur + KitchenJarItem.SCALLION_OIL_PER_PAN);
						if (stack.getCount() <= 1) {
							KitchenJarItem.setState(stack, JarContents.SCALLION_OIL, next);
						} else {
							stack.shrink(1);
							ModRegistry.giveItem(player, KitchenJarItem.createScallionOilJar(next));
						}
						onSync.run();
						level.playSound(null, soundPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85f, 1.2f);
						if (player instanceof ServerPlayer sp) {
							sp.sendSystemMessage(Component.translatable("message.vnmod.pan.scallion_oil_scooped",
									next, KitchenJarItem.SCALLION_OIL_MAX_USES), true);
						}
					}
					return InteractionResult.SUCCESS;
				}
			} else if (contents == JarContents.OIL) {
				int uses = KitchenJarItem.getUses(stack);
				if (uses >= KitchenJarItem.OIL_COST_PER_SCALLION_PAN && pan.pourFryingOil()) {
					if (!level.isClientSide()) {
						if (consume) {
							KitchenJarItem.consumeUses(stack, player, hand, KitchenJarItem.OIL_COST_PER_SCALLION_PAN);
						}
						onSync.run();
						level.playSound(null, soundPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.15f);
						if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.vnmod.pan.oil_poured"), true);
					}
					return InteractionResult.SUCCESS;
				}
			}
		}

		// 3b. Coated Basting Brush -> brush scallion oil directly onto corn in the pan!
		if (stack.is(SpiceFeature.BASTING_BRUSH) && BastingBrushItem.isCoated(stack) && pan.hasBrushableCorn()) {
			if (!level.isClientSide() && pan.tryBrushCorn()) {
				if (consume) {
					BastingBrushItem.consumeUse(stack);
				}
				onSync.run();
				level.playSound(null, soundPos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.BLOCKS, 0.75f, 1.25f);
				level.playSound(null, soundPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.22f, 1.55f);
				if (level instanceof ServerLevel sl) {
					sl.sendParticles(ParticleTypes.COMPOSTER, soundPos.getX() + 0.5, soundPos.getY() + 0.35, soundPos.getZ() + 0.5, 6, 0.14, 0.05, 0.14, 0.02);
				}
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.brush.applied_pan"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 4. Chopped Scallion into oiled pan -> start frying Scallion Oil (Mỡ Hành)!
		if (stack.is(SpiceFeature.CHOPPED_SCALLION) && pan.hasFryingOil() && !pan.isFryingScallion() && !pan.hasScallionOil()) {
			if (!level.isClientSide() && pan.startScallionOilFry()) {
				if (consume) stack.shrink(1);
				onSync.run();
				level.playSound(null, soundPos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.7f, 1.4f);
				if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.vnmod.pan.frying_scallion_oil"), true);
			}
			return InteractionResult.SUCCESS;
		}

		// 5. Normal pan frying (meats, corn, sweet potatoes, pork fat -> cracklings + lard oil)
		if (!pan.hasFryingOil() && !pan.isFryingScallion() && !pan.hasScallionOil() && FryingPanBlockEntity.getFoodCode(stack) > 0) {
			if (!level.isClientSide() && pan.tryAdd(stack)) {
				if (consume) stack.shrink(1);
				onSync.run();
				level.playSound(null, soundPos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6f, 1.35f);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	public static InteractionResult handlePanEmptyHandUse(
			FryingPanBlockEntity.PanState pan,
			Level level,
			BlockPos soundPos,
			Player player,
			Runnable onSync
	) {
		if (pan.isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			ItemStack taken = pan.tryTakeOne();
			if (!taken.isEmpty()) {
				ModRegistry.giveItem(player, taken);
				onSync.run();
				level.playSound(null, soundPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.15f);
			}
		}
		return InteractionResult.SUCCESS;
	}

	//? if >=1.21.5 {
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (level.getBlockEntity(pos) instanceof FryingPanBlockEntity be) {
			for (ItemStack drop : be.drainAll()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, drop);
			}
		}
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}
	//?} else {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FryingPanBlockEntity be) {
			for (ItemStack drop : be.drainAll()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, drop);
			}
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
