package com.condoi.vnmod.feature.teaset;

import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight per-dimension index of active loaded sidewalk tea stall anchors
 * ({@code tea_cart}, {@code tea_tray}, and {@code plastic_table_red}) so villagers find stalls without world scanning.
 */
public final class TeaStallRegistry {
	private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_CARTS = new ConcurrentHashMap<>();
	private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_STALL_ANCHORS = new ConcurrentHashMap<>();

	private TeaStallRegistry() {
	}

	public static void trackCart(ServerLevel level, BlockPos pos) {
		BlockPos imm = pos.immutable();
		ACTIVE_CARTS.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet()).add(imm);
		ACTIVE_STALL_ANCHORS.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet()).add(imm);
	}

	public static void trackStallAnchor(ServerLevel level, BlockPos pos) {
		ACTIVE_STALL_ANCHORS.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet()).add(pos.immutable());
	}

	public static void untrackCart(Level level, BlockPos pos) {
		Set<BlockPos> carts = ACTIVE_CARTS.get(level.dimension());
		if (carts != null) {
			carts.remove(pos);
		}
		Set<BlockPos> anchors = ACTIVE_STALL_ANCHORS.get(level.dimension());
		if (anchors != null) {
			anchors.remove(pos);
		}
	}

	public static List<BlockPos> findNearbyStallAnchors(ServerLevel level, BlockPos origin, double maxRadius) {
		Set<BlockPos> set = ACTIVE_STALL_ANCHORS.get(level.dimension());
		if (set == null || set.isEmpty()) {
			return List.of();
		}

		double maxDistSq = maxRadius * maxRadius;
		List<BlockPos> result = new ArrayList<>();
		Iterator<BlockPos> it = set.iterator();
		while (it.hasNext()) {
			BlockPos pos = it.next();
			if (!level.isLoaded(pos)) {
				it.remove();
				continue;
			}
			var state = level.getBlockState(pos);
			if (!state.is(TeaSetFeature.TEA_CART)
					&& !state.is(TeaSetFeature.TEA_TRAY)
					&& !state.is(TeaSetFeature.PLASTIC_TABLE_RED)) {
				it.remove();
				continue;
			}
			if (pos.distSqr(origin) <= maxDistSq) {
				result.add(pos);
			}
		}
		return result;
	}

	public static List<BlockPos> findNearbyCarts(ServerLevel level, BlockPos origin, double maxRadius) {
		Set<BlockPos> set = ACTIVE_CARTS.get(level.dimension());
		if (set == null || set.isEmpty()) {
			return List.of();
		}

		double maxDistSq = maxRadius * maxRadius;
		List<BlockPos> result = new ArrayList<>();
		Iterator<BlockPos> it = set.iterator();
		while (it.hasNext()) {
			BlockPos pos = it.next();
			if (!level.isLoaded(pos) || !level.getBlockState(pos).is(TeaSetFeature.TEA_CART)) {
				it.remove();
				continue;
			}
			if (pos.distSqr(origin) <= maxDistSq) {
				result.add(pos);
			}
		}
		return result;
	}

	public static BlockPos findNearestPlayerCart(ServerLevel level, BlockPos origin, double maxRadius) {
		List<BlockPos> carts = findNearbyCarts(level, origin, maxRadius);
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (BlockPos pos : carts) {
			if (level.getBlockEntity(pos) instanceof TeaCartBlockEntity cart && cart.isPlayerOwned()) {
				double d = pos.distSqr(origin);
				if (d < bestDist) {
					bestDist = d;
					best = pos;
				}
			}
		}
		return best;
	}
}
