package com.condoi.vnmod.feature.teaset.block;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.entity.SeatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Red sidewalk plastic stool (ghế nhựa vỉa hè) that players can sit on by right-clicking.
 */
public class PlasticStoolBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(2.4, 0.0, 2.4, 13.6, 8.0, 13.6);
	private static final double SEAT_Y_OFFSET = 0.42;

	public PlasticStoolBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (player.isShiftKeyDown() || player.isPassenger()) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			List<SeatEntity> existingSeats = level.getEntitiesOfClass(SeatEntity.class, new AABB(pos));
			SeatEntity seat;
			if (!existingSeats.isEmpty()) {
				seat = existingSeats.getFirst();
				if (!seat.getPassengers().isEmpty()) {
					return InteractionResult.CONSUME;
				}
			} else {
				seat = ModRegistry.createEntity(TeaSetFeature.SEAT_ENTITY, level);
				if (seat == null) {
					return InteractionResult.PASS;
				}
				seat.setPos(pos.getX() + 0.5, pos.getY() + SEAT_Y_OFFSET, pos.getZ() + 0.5);
				level.addFreshEntity(seat);
			}

			ModRegistry.startRiding(player, seat);
		}

		return InteractionResult.SUCCESS;
	}
}
