package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.GrindingMillBlockEntity;
import com.condoi.vnmod.feature.spice.item.RoastedRiceItem;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vietnamese Electric Multi-Purpose Mill (Máy Xay Điện Đa Năng):
 * Auto-grinds Paddy, Brown Rice, Cooled Roasted Rice, and Black/Pink Pepper
 * using very low Redstone (1 dust = 32 grinds) or an optional Solar Panel!
 */
public class GrindingMillBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<GrindingMillBlock> CODEC = simpleCodec(GrindingMillBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty SOLAR = BooleanProperty.create("solar");
	public enum MillContent implements StringRepresentable {
		EMPTY("empty"),
		PADDY("paddy"),
		BROWN_RICE("brown_rice"),
		WHITE_RICE("white_rice"),
		ROASTED_RICE("roasted_rice"),
		THINH("thinh"),
		PEPPER("pepper"),
		GROUND_PEPPER("ground_pepper"),
		FRESH_CHILI("fresh_chili"),
		GROUND_CHILI("ground_chili"),
		DRIED_CHILI("dried_chili"),
		CHILI_POWDER("chili_powder"),
		CHILI_SALT("chili_salt"),
		SHRIMP_CHILI_SALT("shrimp_chili_salt"),
		PORK("pork");

		private final String name;
		MillContent(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<MillContent> CONTENT = EnumProperty.create("content", MillContent.class);
	private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 15.6, 13.0);

	public GrindingMillBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(SOLAR, false).setValue(CONTENT, MillContent.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SOLAR, CONTENT);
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
		return new GrindingMillBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return !level.isClientSide()
				? createTickerHelper(type, SpiceFeature.GRINDING_MILL_BE, GrindingMillBlockEntity::serverTick)
				: null;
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
		if (!(level.getBlockEntity(pos) instanceof GrindingMillBlockEntity be)) {
			return ModRegistry.tryWithEmptyHand();
		}
		boolean consume = !ModRegistry.isCreative(player);

		// 1. Attach Solar Panel (Daylight Detector)
		if (stack.is(Items.DAYLIGHT_DETECTOR) && !state.getValue(SOLAR)) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(SOLAR, true), Block.UPDATE_ALL);
				if (consume) stack.shrink(1);
				level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.55f, 1.3f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.mill.solar_attached"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Charge Redstone Dust (+32 grinds per dust, max 128!)
		if (stack.is(Items.REDSTONE)) {
			if (!level.isClientSide() && be.tryAddRedstone(stack, consume)) {
				level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7f, 1.25f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.mill.redstone_charged",
							be.getRedstoneCharge(), GrindingMillBlockEntity.MAX_REDSTONE_CHARGE), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 3. Hot Roasted Rice hint
		if (RoastedRiceItem.isHot(stack)) {
			if (!level.isClientSide() && player instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.mill.need_cool"), true);
			}
			return InteractionResult.SUCCESS;
		}

		// 3b. Load multi-ingredient Muối Ớt / Muối Tôm into Electric Mill!
		if (be.canAcceptSpiceSaltMix(stack)) {
			if (!level.isClientSide() && be.tryAddSpiceSaltMix(stack, consume)) {
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.25f);
				if (player instanceof ServerPlayer sp) {
					if (be.isPendingShrimpMix()) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.mortar.shrimp_salt_missing", be.getMissingShrimpSaltText()), true);
					} else {
						sp.sendSystemMessage(Component.translatable("message.vnmod.mill.mix_ready"), true);
					}
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 4. Load any grindable input (Paddy, Brown Rice, Cooled Roasted Rice, Black/Pink Pepper)
		if (GrindingMillBlockEntity.resolveInputType(stack) != GrindingMillBlockEntity.TYPE_NONE) {
			if (!level.isClientSide()) {
				int added = be.tryAddInput(stack, consume);
				if (added > 0) {
					level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.mill.loaded",
								be.getInputCount(), GrindingMillBlockEntity.MAX_INPUT), true);
					}
				}
			}
			return InteractionResult.SUCCESS;
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof GrindingMillBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			if (be.getOutputCount() > 0) {
				ItemStack out = be.takeAllOutput();
				ModRegistry.giveItem(player, out);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.2f);
				return InteractionResult.SUCCESS;
			}
			if (be.getInputCount() > 0) {
				int ground = be.manualGrindStep();
				if (ground > 0) {
					level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.65f, 1.1f);
					if (level instanceof ServerLevel sl) {
						sl.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5, 4, 0.14, 0.05, 0.14, 0.02);
					}
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.mill.manual_ground",
								be.getOutputCount(), be.getInputCount()), true);
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (player instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.mill.status",
						state.getValue(SOLAR) ? "ON" : "OFF", be.getRedstoneCharge(), GrindingMillBlockEntity.MAX_REDSTONE_CHARGE), true);
			}
		}
		return InteractionResult.SUCCESS;
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof GrindingMillBlockEntity be) {
			be.dropStored(pos, state);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
