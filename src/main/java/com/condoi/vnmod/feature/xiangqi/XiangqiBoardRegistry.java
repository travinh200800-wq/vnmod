package com.condoi.vnmod.feature.xiangqi;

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

public final class XiangqiBoardRegistry {
    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_BOARDS = new ConcurrentHashMap<>();

    private XiangqiBoardRegistry() {}

    public static void trackBoard(ServerLevel level, BlockPos pos) {
        ACTIVE_BOARDS.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet()).add(pos.immutable());
    }

    public static void untrackBoard(Level level, BlockPos pos) {
        Set<BlockPos> set = ACTIVE_BOARDS.get(level.dimension());
        if (set != null) {
            set.remove(pos);
        }
    }

    public static List<BlockPos> findNearbyBoards(ServerLevel level, BlockPos origin, double maxRadius) {
        Set<BlockPos> set = ACTIVE_BOARDS.get(level.dimension());
        if (set == null || set.isEmpty()) {
            return List.of();
        }
        double maxDistSq = maxRadius * maxRadius;
        List<BlockPos> result = new ArrayList<>();
        Iterator<BlockPos> it = set.iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next();
            if (!level.isLoaded(pos) || !level.getBlockState(pos).is(XiangqiFeature.XIANGQI_BOARD)) {
                it.remove();
                continue;
            }
            if (pos.distSqr(origin) <= maxDistSq) {
                result.add(pos);
            }
        }
        return result;
    }
}