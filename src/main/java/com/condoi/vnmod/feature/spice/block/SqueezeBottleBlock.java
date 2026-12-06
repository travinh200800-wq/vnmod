package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.blockentity.SqueezeBottleBlockEntity;
import com.condoi.vnmod.feature.spice.item.SqueezeBottleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Reusable Vietnamese Street-Food Squeeze Bottle (Chai Xịt Tương):
 * Supports multiple sauces cleanly via {@link BottleContents} (currently EMPTY & CHILI_SAUCE;
 * easily extensible for Tomato Sauce, Soy Sauce, Hoisin, Mayo, etc.).
 * Placeable on tables in 3D and preserves exact contents + remaining squeezes on pickup/break.
 */
public class SqueezeBottleBlock extends Block implements EntityBlock {
	public enum BottleContents implements StringRepresentable {
		EMPTY("empty"),
		CHILI_SAUCE("chili_sauce");

		private final String name;

		BottleContents(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	public static final EnumProperty<BottleContents> CONTENTS = EnumProperty.create("contents", BottleContents.class);
	private static final VoxelShape SHAPE = Block.box(5.2, 0.0, 5.2, 10.8, 11.6, 10.8);

	public SqueezeBottleBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(CONTENTS, BottleContents.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONTENTS);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new SqueezeBottleBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SqueezeBottleBlockEntity be) {
			BottleContents contents = SqueezeBottleItem.getContents(stack);
			if (state.getValue(CONTENTS) != contents) {
				level.setBlock(pos, state.setValue(CONTENTS, contents), Block.UPDATE_ALL);
			}
			be.setUses(SqueezeBottleItem.getUses(stack));
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		return ModRegistry.tryWithEmptyHand();
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SqueezeBottleBlockEntity be) {
			ItemStack out = be.toBottleItem(state);
			be.markPickedUp();
			level.removeBlock(pos, false);
			ModRegistry.giveItem(player, out);
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7f, 1.15f);
		}
		return InteractionResult.SUCCESS;
	}

	//? if <1.21.5 {
	/*@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SqueezeBottleBlockEntity be && !be.isPickedUp()) {
			be.markPickedUp();
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, be.toBottleItem(state));
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	*///?}
}
