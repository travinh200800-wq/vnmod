package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.CookingPotBlockEntity;
import com.condoi.vnmod.feature.spice.blockentity.RicePaperSteamerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Nồi Tráng Bánh Vải Mùng (Traditional Vietnamese Rice Paper Steamer):
 * 1) Place over heat (Firewood Pile / Campfire / Fire / Magma).
 * 2) Fill with Water Bucket (EMPTY -> WATER).
 * 3) Spread Rice Flour (Bột Gạo) onto the taut white cloth (WATER -> BATTER).
 * 4) Steams 4 seconds -> translucent steamed sheet (READY) -> right-click to peel 2x Bánh Tráng Ướt!
 */
public class RicePaperSteamerBlock extends Block implements EntityBlock {
	public enum SteamerStage implements StringRepresentable {
		EMPTY("empty"),
		WATER("water"),
		BATTER("batter"),
		READY("ready");

		private final String name;
		SteamerStage(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
	}

	public static final EnumProperty<SteamerStage> STAGE = EnumProperty.create("stage", SteamerStage.class);
	private static final VoxelShape SHAPE = Block.box(1.5, 0.0, 1.5, 14.5, 10.0, 14.5);

	public RicePaperSteamerBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, SteamerStage.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new RicePaperSteamerBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return type == SpiceFeature.RICE_PAPER_STEAMER_BE
				? (lvl, p, st, be) -> RicePaperSteamerBlockEntity.serverTick(lvl, p, st, (RicePaperSteamerBlockEntity) be)
				: null;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		SteamerStage st = state.getValue(STAGE);
		if (st != SteamerStage.EMPTY && CookingPotBlockEntity.isHeated(level, pos) && random.nextInt(3) == 0) {
			level.addParticle(ParticleTypes.CLOUD,
					pos.getX() + 0.3 + random.nextDouble() * 0.4,
					pos.getY() + 0.68,
					pos.getZ() + 0.3 + random.nextDouble() * 0.4,
					0.0, 0.035, 0.0);
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		return handleItemUse(stack, state, level, pos, player, hand)
				? InteractionResult.SUCCESS
				: super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		return handleItemUse(stack, state, level, pos, player, hand)
				? ItemInteractionResult.SUCCESS
				: ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	private boolean handleItemUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (!(level.getBlockEntity(pos) instanceof RicePaperSteamerBlockEntity be)) {
			return false;
		}
		SteamerStage stage = state.getValue(STAGE);
		if (stack.is(Items.WATER_BUCKET) && stage == SteamerStage.EMPTY) {
			if (!level.isClientSide()) {
				be.fillWater(8); // 8 sheets per bucket of water
				level.setBlock(pos, state.setValue(STAGE, SteamerStage.WATER), Block.UPDATE_ALL);
				if (!ModRegistry.isCreative(player)) {
					player.setItemInHand(hand, new ItemStack(Items.BUCKET));
				}
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.9f, 1.0f);
				sendActionBar(player, Component.translatable("message.vnmod.rice_paper_steamer.water_filled"));
			}
			return true;
		}
		if (stack.is(SpiceFeature.RICE_FLOUR)) {
			if (!level.isClientSide()) {
				if (stage == SteamerStage.EMPTY) {
					sendActionBar(player, Component.translatable("message.vnmod.rice_paper_steamer.need_water"));
					return true;
				}
				if (!CookingPotBlockEntity.isHeated(level, pos)) {
					sendActionBar(player, Component.translatable("message.vnmod.rice_paper_steamer.need_heat"));
					return true;
				}
				if (stage == SteamerStage.WATER) {
					be.startSteaming();
					level.setBlock(pos, state.setValue(STAGE, SteamerStage.BATTER), Block.UPDATE_ALL);
					if (!ModRegistry.isCreative(player)) stack.shrink(1);
					level.playSound(null, pos, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.7f, 1.2f);
					sendActionBar(player, Component.translatable("message.vnmod.rice_paper_steamer.steaming"));
				}
			}
			return true;
		}
		return false;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof RicePaperSteamerBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			SteamerStage stage = state.getValue(STAGE);
			if (stage == SteamerStage.READY) {
				ModRegistry.giveItem(player, new ItemStack(SpiceFeature.WET_RICE_PAPER, 2));
				boolean hasWater = be.consumeWaterCharge();
				level.setBlock(pos, state.setValue(STAGE, hasWater ? SteamerStage.WATER : SteamerStage.EMPTY), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.2f);
				return InteractionResult.SUCCESS;
			}
			if (stage == SteamerStage.EMPTY) {
				sendActionBar(player, Component.translatable("message.vnmod.rice_paper_steamer.need_water"));
			} else if (!CookingPotBlockEntity.isHeated(level, pos)) {
				sendActionBar(player, Component.translatable("message.vnmod.rice_paper_steamer.need_heat"));
			}
		}
		return InteractionResult.SUCCESS;
	}

	private static void sendActionBar(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
