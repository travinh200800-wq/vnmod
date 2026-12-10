package com.condoi.vnmod.feature.spice.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.spice.SpiceFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Hanging 3D Coconut Cluster (Chùm Trái Dừa 1-3 trái treo dưới tán Cây Dừa):
 * - age=0: Dừa non (xanh), age=1: Dừa già (chín nâu)
 * - count=1..3: số trái trên chùm -> hái sẽ nhận đúng số trái tương ứng!
 * - Khi dừa già chín, lâu lâu có thể rụng xuống — nếu có người/mob đứng bên dưới sẽ bị rơi trúng đầu!
 */
public class CoconutFruitBlock extends Block {
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 2);
	public static final IntegerProperty COUNT = IntegerProperty.create("count", 1, 3);
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	private static final VoxelShape SHAPE = Block.box(3.0, 2.0, 3.0, 13.0, 15.5, 13.0);

	public CoconutFruitBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(AGE, 0)
				.setValue(COUNT, 1)
				.setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, COUNT, FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction clicked = context.getClickedFace();
		Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
		return this.defaultBlockState().setValue(FACING, facing);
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


	public static net.minecraft.world.item.Item getCoconutItemForAge(int age) {
		if (age <= 0) return SpiceFeature.GREEN_COCONUT;
		if (age == 1) return SpiceFeature.MEDIUM_COCONUT;
		return SpiceFeature.COCONUT;
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		boolean supported = level.getBlockState(pos.above()).is(SpiceFeature.COCONUT_LEAVES)
				|| level.getBlockState(pos.north()).is(SpiceFeature.COCONUT_LOG)
				|| level.getBlockState(pos.south()).is(SpiceFeature.COCONUT_LOG)
				|| level.getBlockState(pos.east()).is(SpiceFeature.COCONUT_LOG)
				|| level.getBlockState(pos.west()).is(SpiceFeature.COCONUT_LOG);
		if (!supported) {
			int count = state.getValue(COUNT);
			level.removeBlock(pos, false);
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5,
					new ItemStack(getCoconutItemForAge(state.getValue(AGE)), count));
			return;
		}

		int age = state.getValue(AGE);
		int count = state.getValue(COUNT);

		// Grow more coconuts (1 -> 2 -> 3) and ripen through 3 stages: 0 (Xanh) -> 1 (Nây) -> 2 (Khô)
		if (age < 2) {
			if (count < 3 && random.nextInt(4) == 0) {
				level.setBlock(pos, state.setValue(COUNT, count + 1), Block.UPDATE_ALL);
			} else if (random.nextInt(5) == 0) {
				level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_ALL);
			}
			return;
		}

		// Ripe coconuts occasionally fall — and can bonk whoever is standing underneath!
		AABB belowBox = new AABB(
				pos.getX() - 0.6, pos.getY() - 10.0, pos.getZ() - 0.6,
				pos.getX() + 1.6, pos.getY(), pos.getZ() + 1.6
		);
		List<LivingEntity> entitiesBelow = level.getEntitiesOfClass(LivingEntity.class, belowBox);
		boolean someoneBelow = !entitiesBelow.isEmpty();

		if ((someoneBelow && random.nextInt(4) == 0) || random.nextInt(14) == 0) {
			dropOneCoconut(level, pos, state, entitiesBelow);
		}
	}

	private static void dropOneCoconut(ServerLevel level, BlockPos pos, BlockState state, List<LivingEntity> entitiesBelow) {
		int count = state.getValue(COUNT);
		if (count <= 1) {
			level.removeBlock(pos, false);
		} else {
			level.setBlock(pos, state.setValue(COUNT, count - 1), Block.UPDATE_ALL);
		}

		// Find landing height or victim standing directly below
		if (!entitiesBelow.isEmpty()) {
			LivingEntity victim = entitiesBelow.get(0);
			//? if >=1.21.2 {
			victim.hurtServer(level, level.damageSources().fall(), 3.0f);
			//?} else {
			/*victim.hurt(level.damageSources().fall(), 3.0f);
			*///?}
			level.playSound(null, victim.blockPosition(), SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 1.0f, 0.75f);
			level.sendParticles(ParticleTypes.CRIT,
					victim.getX(), victim.getEyeY() + 0.2, victim.getZ(),
					8, 0.25, 0.15, 0.25, 0.05);
			if (victim instanceof ServerPlayer sp) {
				sp.sendSystemMessage(Component.translatable("message.vnmod.coconut_bonk"), true);
			}
			Containers.dropItemStack(level, victim.getX(), victim.getY() + 0.3, victim.getZ(),
					new ItemStack(SpiceFeature.COCONUT, 1));
		} else {
			BlockPos land = pos.below();
			for (int dy = 1; dy <= 10; dy++) {
				BlockPos check = pos.below(dy);
				if (!level.getBlockState(check).isAir()) {
					land = check.above();
					break;
				}
				land = check;
			}
			level.playSound(null, land, SoundEvents.WOOD_FALL, SoundSource.BLOCKS, 0.85f, 0.9f);
			Containers.dropItemStack(level, land.getX() + 0.5, land.getY() + 0.15, land.getZ() + 0.5,
					new ItemStack(SpiceFeature.COCONUT, 1));
		}
	}

	//? if >=26.3 {
	@Override
	public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
		//?} else {
	/*@Override
	public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
	*///?}
		if (!level.isClientSide() && !ModRegistry.isCreative(player)) {
			Block.popResource(level, pos, new ItemStack(getCoconutItemForAge(state.getValue(AGE)), state.getValue(COUNT)));
		}
	}

	//? if >=1.21.2 {
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL) && (state.getValue(AGE) < 2 || state.getValue(COUNT) < 3)) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				sl.levelEvent(1505, pos, 0);
				int curCount = state.getValue(COUNT);
				int curAge = state.getValue(AGE);
				int nextCount = Math.min(3, curCount + 1);
				int nextAge = curCount >= 2 ? Math.min(2, curAge + 1) : curAge;
				sl.setBlock(pos, state.setValue(COUNT, nextCount).setValue(AGE, nextAge), Block.UPDATE_ALL);
			}
			return InteractionResult.SUCCESS;
		}
		harvestCoconuts(level, pos, state, player);
		return InteractionResult.SUCCESS;
	}
	//?} else {
	/*@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.BONE_MEAL) && (state.getValue(AGE) < 2 || state.getValue(COUNT) < 3)) {
			if (!level.isClientSide() && level instanceof ServerLevel sl) {
				if (!ModRegistry.isCreative(player)) stack.shrink(1);
				sl.levelEvent(1505, pos, 0);
				int curCount = state.getValue(COUNT);
				int curAge = state.getValue(AGE);
				int nextCount = Math.min(3, curCount + 1);
				int nextAge = curCount >= 2 ? Math.min(2, curAge + 1) : curAge;
				sl.setBlock(pos, state.setValue(COUNT, nextCount).setValue(AGE, nextAge), Block.UPDATE_ALL);
			}
			return ItemInteractionResult.SUCCESS;
		}
		harvestCoconuts(level, pos, state, player);
		return ItemInteractionResult.SUCCESS;
	}
	*///?}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		harvestCoconuts(level, pos, state, player);
		return InteractionResult.SUCCESS;
	}

	public static void harvestCoconuts(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()) {
			int count = state.getValue(COUNT);
			ModRegistry.giveItem(player, new ItemStack(getCoconutItemForAge(state.getValue(AGE)), count));
			level.removeBlock(pos, false);
			level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.85f, 1.15f);
		}
	}
}
