package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.blockentity.TofuPressBlockEntity;
import com.condoi.vnmod.feature.spice.item.KitchenJarItem;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?}
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TofuPressBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<TofuPressBlock> CODEC = simpleCodec(TofuPressBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum PressStage implements StringRepresentable {
		EMPTY("empty"),
		MILK("milk"),
		PRESSING("pressing"),
		READY("ready");

		private final String name;
		PressStage(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<PressStage> STAGE = EnumProperty.create("stage", PressStage.class);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);

	public TofuPressBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(STAGE, PressStage.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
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
		return new TofuPressBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, SpiceFeature.TOFU_PRESS_BE, TofuPressBlockEntity::serverTick);
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return handleItemUse(stack, state, level, pos, player, hand);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return ModRegistry.toItemInteraction(handleItemUse(stack, state, level, pos, player, hand));
	}
	*///?}

	private InteractionResult handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (!(level.getBlockEntity(pos) instanceof TofuPressBlockEntity be)) {
			return ModRegistry.tryWithEmptyHand();
		}
		PressStage stage = state.getValue(STAGE);

		// 1. Pour Soy Milk from Glass Jar (soy_milk) into Empty Tofu Press!
		if (stage == PressStage.EMPTY && stack.is(SpiceFeature.GLASS_JAR_ITEM)
				&& KitchenJarItem.getContents(stack) == JarContents.SOY_MILK && KitchenJarItem.getUses(stack) > 0) {
			if (!level.isClientSide() && be.tryPourSoyMilk()) {
				if (!ModRegistry.isCreative(player)) {
					KitchenJarItem.consumeUses(stack, player, hand, 1);
				}
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.7f, 1.25f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.tofu_press.milk_added"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Add Coagulant (Lime or Coarse Salt) -> Start pressing with lid & stone!
		if (stage == PressStage.MILK && (stack.is(SpiceFeature.LIME) || stack.is(SpiceFeature.COARSE_SALT))) {
			if (!level.isClientSide() && be.tryStartPressing()) {
				if (!ModRegistry.isCreative(player)) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.8f, 1.0f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.tofu_press.pressing_started"), true);
				}
			}
			return InteractionResult.SUCCESS;
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof TofuPressBlockEntity be)) {
			return InteractionResult.PASS;
		}
		PressStage stage = state.getValue(STAGE);
		if (stage == PressStage.READY) {
			if (!level.isClientSide()) {
				ItemStack tofu = be.tryTakeTofu();
				if (!tofu.isEmpty()) {
					ModRegistry.giveItem(player, tofu);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.2f);
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (!level.isClientSide() && player instanceof ServerPlayer sp) {
			if (stage == PressStage.EMPTY) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.tofu_press.empty"), true);
			} else if (stage == PressStage.MILK) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.tofu_press.milk_added"), true);
			} else if (stage == PressStage.PRESSING) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.tofu_press.pressing", be.getPressPercent()), true);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
