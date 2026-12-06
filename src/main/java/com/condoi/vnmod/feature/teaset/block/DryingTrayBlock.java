package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.blockentity.DryingTrayBlockEntity;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Woven bamboo sun-drying tray (Mẹt Phơi). Place under open daylight to dry
 * tobacco, rustic tobacco, tea leaves, or fresh sunflower seeds in 10 minutes.
 */
public class DryingTrayBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<DryingTrayBlock> CODEC = simpleCodec(DryingTrayBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}
	public enum DryingContent implements StringRepresentable {
		NONE("none"),
		TOBACCO_FRESH("tobacco_fresh"),
		TOBACCO_DRIED("tobacco_dried"),
		RUSTIC_FRESH("rustic_fresh"),
		RUSTIC_DRIED("rustic_dried"),
		TEA_FRESH("tea_fresh"),
		TEA_DRIED("tea_dried"),
		SUNFLOWER_FRESH("sunflower_fresh"),
		SUNFLOWER_DRIED("sunflower_dried"),
		ROASTED_RICE_HOT("roasted_rice_hot"),
		ROASTED_RICE_COOLED("roasted_rice_cooled"),
		WOOD_EAR_FRESH("wood_ear_fresh"),
		WOOD_EAR_DRIED("wood_ear_dried"),
		ARROWROOT_STARCH("arrowroot_starch"),
		GLASS_NOODLES("glass_noodles"),
		CHILI_FRESH("chili_fresh"),
		CHILI_DRIED("chili_dried"),
		RICE_PAPER_WET("rice_paper_wet"),
		RICE_PAPER_DRIED("rice_paper_dried"),
		SHRIMP_BOILED("shrimp_boiled"),
		SHRIMP_DRIED("shrimp_dried"),
		PEPPER_GREEN("pepper_green"),
		PEPPER_BLACK("pepper_black");

		private final String name;

		DryingContent(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<DryingContent> CONTENT = EnumProperty.create("content", DryingContent.class);
	private static final VoxelShape SHAPE = Block.box(0.5, 0.0, 0.5, 15.5, 1.8, 15.5);

	public DryingTrayBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(CONTENT, DryingContent.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONTENT);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DryingTrayBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
			Level level,
			BlockState state,
			BlockEntityType<T> blockEntityType
	) {
		return !level.isClientSide()
				? createTickerHelper(blockEntityType, TeaSetFeature.DRYING_TRAY_BE, DryingTrayBlockEntity::serverTick)
				: null;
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
		if (!(level.getBlockEntity(pos) instanceof DryingTrayBlockEntity trayBe)) {
			return InteractionResult.PASS;
		}

		if (DryingTrayBlockEntity.findSpecForFresh(stack) != null) {
			if (!level.isClientSide() && trayBe.tryAddFresh(stack, !ModRegistry.isCreative(player))) {
				level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.7f, 1.15f);
				sendActionBar(player, Component.translatable("message.vnmod.drying_tray.placed",
						trayBe.getCount(), trayBe.getProgressPercent()));
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.CONSUME;
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof DryingTrayBlockEntity trayBe) || trayBe.isEmpty()) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			if (trayBe.isDried() || player.isShiftKeyDown()) {
				ItemStack taken = trayBe.tryTakeAll();
				if (!taken.isEmpty()) {
					int count = taken.getCount();
					ModRegistry.giveItem(player, taken);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.15f);
					sendActionBar(player, Component.translatable("message.vnmod.drying_tray.collected", count));
				}
				return InteractionResult.SUCCESS;
			}

			int pct = trayBe.getProgressPercent();
			int secs = trayBe.getRemainingSeconds();
			String timeStr = String.format("%d:%02d", secs / 60, secs % 60);
			if (trayBe.canSunDry(level, pos)) {
				sendActionBar(player, Component.translatable("message.vnmod.drying_tray.drying", pct, timeStr));
			} else {
				sendActionBar(player, Component.translatable("message.vnmod.drying_tray.need_sun", pct));
			}
		}

		return InteractionResult.SUCCESS;
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DryingTrayBlockEntity trayBe) {
			trayBe.preRemoveSideEffects(pos, state);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	//? if >=1.21.9 {
	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		return getAnalogOutput(level, pos);
	}
	//?} else {
	/*@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
		return getAnalogOutput(level, pos);
	}
	*///?}

	private static int getAnalogOutput(Level level, BlockPos pos) {
		if (level.getBlockEntity(pos) instanceof DryingTrayBlockEntity trayBe && !trayBe.isEmpty()) {
			return trayBe.isDried() ? 15 : 1 + Math.round(trayBe.getProgressPercent() * 0.13f);
		}
		return 0;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
