package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.block.KitchenJarBlock.JarContents;
import com.condoi.vnmod.feature.spice.blockentity.FishSauceJarBlockEntity;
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
import net.minecraft.world.item.Items;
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

public class FishSauceJarBlock extends BaseEntityBlock {
	//? if <26.3 {
	/*public static final MapCodec<FishSauceJarBlock> CODEC = simpleCodec(FishSauceJarBlock::new);

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	*///?}

	public enum JarStage implements StringRepresentable {
		EMPTY("empty"),
		LOADING("loading"),
		FERMENTING("fermenting"),
		READY("ready"),
		READY_SHRIMP_PASTE("ready_shrimp_paste"),
		READY_MSG("ready_msg");

		private final String name;
		JarStage(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<JarStage> STAGE = EnumProperty.create("stage", JarStage.class);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 15.0, 14.0);

	public FishSauceJarBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(STAGE, JarStage.EMPTY));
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
		return new FishSauceJarBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, SpiceFeature.FISH_SAUCE_JAR_BE, FishSauceJarBlockEntity::serverTick);
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return handleItemUse(stack, state, level, pos, player);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return ModRegistry.toItemInteraction(handleItemUse(stack, state, level, pos, player));
	}
	*///?}

	private InteractionResult handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
		if (!(level.getBlockEntity(pos) instanceof FishSauceJarBlockEntity be)) {
			return ModRegistry.tryWithEmptyHand();
		}
		boolean consume = !ModRegistry.isCreative(player);
		JarStage stage = state.getValue(STAGE);

		// 1a. Collect ready Fish Sauce with Glass Bottle!
		if (stage == JarStage.READY && stack.is(Items.GLASS_BOTTLE)) {
			if (!level.isClientSide()) {
				ItemStack collected = be.tryCollectOutput();
				if (!collected.isEmpty()) {
					if (consume) stack.shrink(1);
					ModRegistry.giveItem(player, collected);
					level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85f, 1.05f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.fish_sauce_jar.bottled", be.getOutputRemaining()), true);
					}
				}
			}
			return InteractionResult.SUCCESS;
		}
		// 1b. Collect ready Shrimp Paste with empty vnmod:glass_jar!
		if (stage == JarStage.READY_SHRIMP_PASTE && stack.is(SpiceFeature.GLASS_JAR_ITEM)
				&& KitchenJarItem.getContents(stack) == JarContents.EMPTY) {
			if (!level.isClientSide()) {
				ItemStack collected = be.tryCollectOutput();
				if (!collected.isEmpty()) {
					if (consume) stack.shrink(1);
					ModRegistry.giveItem(player, collected);
					level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85f, 0.95f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.fish_sauce_jar.shrimp_paste_bottled", be.getOutputRemaining()), true);
					}
				}
			}
			return InteractionResult.SUCCESS;
		}

		// 2. Add raw fish, raw shrimp, or coarse salt
		if (FishSauceJarBlockEntity.isFish(stack) || FishSauceJarBlockEntity.isShrimp(stack) || stack.is(SpiceFeature.COARSE_SALT) || stack.is(Items.SUGAR) || FishSauceJarBlockEntity.isMsgStarch(stack)) {
			if (!level.isClientSide()) {
				if (be.tryAddIngredient(stack, consume)) {
					level.playSound(null, pos, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.65f, 1.15f);
					if (player instanceof ServerPlayer sp) {
						if (be.getStage() == JarStage.FERMENTING) {
							String key = (be.getBatchType() == FishSauceJarBlockEntity.BATCH_SHRIMP_PASTE)
									? "message.vnmod.fish_sauce_jar.shrimp_paste_started"
									: (be.getBatchType() == FishSauceJarBlockEntity.BATCH_MSG
											? "message.vnmod.fish_sauce_jar.msg_started"
											: "message.vnmod.fish_sauce_jar.started");
							sp.sendSystemMessage(Component.translatable(key), true);
						} else {
							sendStatus(sp, be);
						}
					}
				} else if (player instanceof ServerPlayer sp) {
					sendStatus(sp, be);
				}
			}
			return InteractionResult.SUCCESS;
		}

		return ModRegistry.tryWithEmptyHand();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof FishSauceJarBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (state.getValue(STAGE) == JarStage.READY_MSG) {
			if (!level.isClientSide()) {
				ItemStack collected = be.tryCollectOutput();
				if (!collected.isEmpty()) {
					ModRegistry.giveItem(player, collected);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.75f, 1.15f);
					if (player instanceof ServerPlayer sp) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.fish_sauce_jar.msg_collected", be.getOutputRemaining()), true);
					}
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (!level.isClientSide() && player instanceof ServerPlayer sp) {
			sendStatus(sp, be);
		}
		return InteractionResult.SUCCESS;
	}

	private static void sendStatus(ServerPlayer sp, FishSauceJarBlockEntity be) {
		switch (be.getStage()) {
			case EMPTY, LOADING -> {
				String key = (be.getBatchType() == FishSauceJarBlockEntity.BATCH_SHRIMP_PASTE)
						? "message.vnmod.fish_sauce_jar.loading_shrimp"
						: "message.vnmod.fish_sauce_jar.loading";
				sp.sendSystemMessage(Component.translatable(key,
						be.getMainCount(), FishSauceJarBlockEntity.REQUIRED_MAIN,
						be.getSaltCount(), FishSauceJarBlockEntity.REQUIRED_SALT), true);
			}
			case FERMENTING -> {
				String key = (be.getBatchType() == FishSauceJarBlockEntity.BATCH_SHRIMP_PASTE)
						? "message.vnmod.fish_sauce_jar.fermenting_shrimp"
						: "message.vnmod.fish_sauce_jar.fermenting";
				sp.sendSystemMessage(Component.translatable(key, be.getFermentPercent()), true);
			}
			case READY -> sp.sendSystemMessage(Component.translatable("message.vnmod.fish_sauce_jar.ready",
					be.getOutputRemaining()), true);
			case READY_MSG -> sp.sendSystemMessage(Component.translatable("message.vnmod.fish_sauce_jar.msg_ready", be.getOutputRemaining()), true);
			case READY_SHRIMP_PASTE -> sp.sendSystemMessage(Component.translatable("message.vnmod.fish_sauce_jar.ready_shrimp_paste",
					be.getOutputRemaining()), true);
		}
	}
}
