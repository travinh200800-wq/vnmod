package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import com.condoi.vnmod.feature.spice.blockentity.MangoFruitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Hanging 3D Mango Fruit (Trái Xoài treo dưới tán lá Xoài):
 * - age=0: Xoài non
 * - age=1: Xoài Xanh (green_mango)
 * - age=2: Xoài Chín Vàng (ripe_mango)
 */
public class MangoFruitBlock extends Block implements EntityBlock {
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 2);
	private static final VoxelShape SHAPE = Block.box(5.0, 5.5, 5.0, 11.0, 16.0, 11.0);

	public MangoFruitBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return state.getValue(AGE) < 2;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!level.getBlockState(pos.above()).is(SpiceFeature.MANGO_LEAVES)) {
			level.destroyBlock(pos, true);
			return;
		}
		int age = state.getValue(AGE);
		if (age < 2 && random.nextInt(4) == 0) {
			level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_ALL);
		}
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MangoFruitBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return type == SpiceFeature.MANGO_FRUIT_BE
				? (lvl, p, st, be) -> MangoFruitBlockEntity.serverTick(lvl, p, st, (MangoFruitBlockEntity) be)
				: null;
	}

	public static ItemStack harvestMango(Level level, BlockPos pos, BlockState state) {
		int age = state.getValue(AGE);
		if (age <= 0) return ItemStack.EMPTY;
		ItemStack fruit = new ItemStack(age >= 2 ? SpiceFeature.RIPE_MANGO : SpiceFeature.GREEN_MANGO);
		level.setBlock(pos, state.setValue(AGE, 0), Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.BLOCKS, 0.8f, 1.25f);
		return fruit;
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL) && state.getValue(AGE) < 2) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_ALL);
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.levelEvent(1505, pos, 0);
			}
			return InteractionResult.SUCCESS;
		}
		return ModRegistry.tryWithEmptyHand();
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL) && state.getValue(AGE) < 2) {
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_ALL);
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				level.levelEvent(1505, pos, 0);
			}
			return ItemInteractionResult.SUCCESS;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(AGE) <= 0) return InteractionResult.PASS;
		if (!level.isClientSide()) {
			ItemStack fruit = harvestMango(level, pos, state);
			if (!fruit.isEmpty()) {
				ModRegistry.giveItem(player, fruit);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
