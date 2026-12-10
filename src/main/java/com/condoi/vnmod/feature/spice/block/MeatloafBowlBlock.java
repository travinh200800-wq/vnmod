package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.MeatloafBowlBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Khuôn Trộn Chả Trứng (Vietnamese Stainless Steamed Egg Meatloaf Mixing Bowl):
 * Assemble authentic Chả Trứng WITHOUT any crafting table:
 *   1) Thịt Nạc Băm (minced_pork)
 *   2) Nấm Mèo Thái Sợi (sliced_wood_ear_mushroom)
 *   3) Miến Dong Cắt Khúc (chopped_glass_noodles)
 *   4) Hành Lá Cắt Nhỏ (chopped_scallion)
 *   5) Trứng Gà (minecraft:egg)
 *   -> Right-click empty hand to beat & mix evenly -> Right-click again to collect 2x Chả Trứng Sống (then steam on Pot + Bamboo Steamer!).
 */
public class MeatloafBowlBlock extends Block implements EntityBlock {
	public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 5);
	public static final BooleanProperty MIXED = BooleanProperty.create("mixed");

	private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 5.2, 13.0);

	public MeatloafBowlBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FILL, 0)
				.setValue(MIXED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FILL, MIXED);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MeatloafBowlBlockEntity(pos, state);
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
		if (!(level.getBlockEntity(pos) instanceof MeatloafBowlBlockEntity be)) {
			return false;
		}
		if (state.getValue(MIXED)) {
			return false;
		}
		boolean consume = !ModRegistry.isCreative(player);
		if (be.canAccept(stack)) {
			if (!level.isClientSide() && be.tryAddIngredient(stack, consume)) {
				level.playSound(null, pos,
						stack.is(Items.EGG) ? SoundEvents.EGG_THROW : SoundEvents.SLIME_SQUISH_SMALL,
						SoundSource.BLOCKS, 0.7f, 1.2f);
				if (player instanceof ServerPlayer sp) {
					if (be.isComplete()) {
						sp.sendSystemMessage(Component.translatable("message.vnmod.meatloaf_bowl.ready_to_mix"), true);
					} else {
						sp.sendSystemMessage(Component.translatable("message.vnmod.meatloaf_bowl.missing", be.getMissingText()), true);
					}
				}
			}
			return true;
		}
		return false;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof MeatloafBowlBlockEntity be)) {
			return InteractionResult.PASS;
		}
		if (be.isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			if (state.getValue(MIXED)) {
				boolean isBuffalo = be.getMode() == MeatloafBowlBlockEntity.MODE_BUFFALO_MARINADE;
				ModRegistry.giveItem(player, be.collectOutput());
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.1f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable(
							isBuffalo ? "message.vnmod.meatloaf_bowl.collected_buffalo" : "message.vnmod.meatloaf_bowl.collected"), true);
				}
			} else if (be.isComplete()) {
				// Beat & mix all 5 ingredients evenly!
				be.markMixed();
				level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.8f, 1.25f);
				if (player instanceof ServerPlayer sp) {
					sp.sendSystemMessage(Component.translatable("message.vnmod.meatloaf_bowl.mixed"), true);
				}
			} else if (player.isShiftKeyDown()) {
				// Return EVERY single ingredient already placed!
				List<ItemStack> items = be.drainIngredients();
				for (ItemStack it : items) {
					ModRegistry.giveItem(player, it);
				}
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7f, 1.1f);
			} else if (player instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.meatloaf_bowl.missing", be.getMissingText()), true);
			}
		}
		return InteractionResult.SUCCESS;
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MeatloafBowlBlockEntity be && !be.isEmpty()) {
			for (ItemStack drop : be.drainIngredients()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, drop);
			}
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
