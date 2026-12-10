package com.condoi.vnmod.feature.xiangqi;

import com.condoi.vnmod.core.ModRegistry;
import com.condoi.vnmod.feature.teaset.TeaSetFeature;
import com.condoi.vnmod.feature.teaset.TeaStallRegistry;
import com.condoi.vnmod.feature.teaset.blockentity.TeaCartBlockEntity;
import com.condoi.vnmod.feature.teaset.entity.SeatEntity;
import com.condoi.vnmod.feature.trader.VillagerTeaSocialHandler;
import com.condoi.vnmod.feature.xiangqi.blockentity.XiangqiBoardBlockEntity;
import com.condoi.vnmod.feature.xiangqi.logic.XiangqiBoardState;
import com.condoi.vnmod.feature.xiangqi.logic.XiangqiVillagerAI;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class VillagerXiangqiHandler {
    private enum Phase {
        IDLE,
        WALKING_TO_BOARD,
        PLAYING,
        POST_GAME
    }

    private static final class ChessSession {
        Phase phase = Phase.IDLE;
        BlockPos boardPos;
        BlockPos stoolPos;
        int thinkTicks = 0;
        int idleOpponentTicks = 0;
        int walkTicks = 0;
        int sessionPlayTicks = 0;
        int cooldownTicks = 60;
    }

    private static final Map<Villager, ChessSession> SESSIONS = new WeakHashMap<>();
    private static final Map<BlockPos, Long> RESERVED_STOOLS = new ConcurrentHashMap<>();

    private static final double BOARD_SEARCH_RADIUS = 32.0;
    private static final double CART_SEARCH_RADIUS = 24.0;
    private static final int BOARD_RENTAL_EMERALDS = 1;
    // Cứ mỗi 90 giây (1800 ticks) ngồi đánh cờ sẽ trả thêm 1 Ngọc Lục Bảo tiền thuê bàn
    private static final int RENTAL_INTERVAL_TICKS = 1800;

    private VillagerXiangqiHandler() {}

    public static void tickVillager(Villager villager, ServerLevel level) {
        if (!villager.isAlive() || villager.isBaby()) return;

        ChessSession session = SESSIONS.computeIfAbsent(villager, k -> new ChessSession());

        if (villager.getTradingPlayer() != null || villager.getLastHurtByMob() != null) {
            if (session.phase != Phase.IDLE) {
                endSession(villager, level, session, 140);
            }
            return;
        }

        if (session.phase == Phase.IDLE || session.phase == Phase.WALKING_TO_BOARD) {
            if (villager.isSleeping() || VillagerTeaSocialHandler.isHoldingSocialProp(villager)) {
                if (session.phase != Phase.IDLE) {
                    endSession(villager, level, session, 120);
                }
                return;
            }
        }

        switch (session.phase) {
            case IDLE -> tickIdle(villager, level, session);
            case WALKING_TO_BOARD -> tickWalking(villager, level, session);
            case PLAYING -> tickPlaying(villager, level, session);
            case POST_GAME -> tickPostGame(villager, level, session);
        }
    }

    public static void endSession(Villager villager) {
        ChessSession session = SESSIONS.get(villager);
        if (session != null && session.phase != Phase.IDLE) {
            Level level = villager.level();
            endSession(villager, level instanceof ServerLevel sl ? sl : null, session, 120);
        }
    }

    private static void tickIdle(Villager villager, ServerLevel level, ChessSession session) {
        if (session.cooldownTicks > 0) {
            session.cooldownTicks--;
            return;
        }
        if ((villager.getId() + level.getGameTime()) % 25 != 0 || !level.hasNearbyAlivePlayer(villager.getX(), villager.getY(), villager.getZ(), 56.0)) return;

        List<BlockPos> boards = XiangqiBoardRegistry.findNearbyBoards(level, villager.blockPosition(), BOARD_SEARCH_RADIUS);
        if (boards.isEmpty()) {
            session.cooldownTicks = 80;
            return;
        }

        long now = level.getGameTime();
        RESERVED_STOOLS.entrySet().removeIf(e -> e.getValue() < now);

        boards.sort((a, b) -> Double.compare(a.distSqr(villager.blockPosition()), b.distSqr(villager.blockPosition())));

        for (BlockPos boardPos : boards) {
            if (!(level.getBlockEntity(boardPos) instanceof XiangqiBoardBlockEntity be)) continue;
            be.cleanupDisconnectedPlayers(level);
            if (!be.hasOpenAiSlot()) continue;

            boolean hasWaitingHuman = be.hasHumanPlayer() || hasNearbyPlayer(level, boardPos, 4.5);
            //? if >=26.1 {
            long clockTime = level.getOverworldClockTime();
            //?} else {
            /*long clockTime = level.getDayTime();
            *///?}
            long tod = Math.floorMod(clockTime, 24000L);
            boolean isNoonPeak = tod >= 4500L && tod < 8500L;
            boolean isAfternoon = tod >= 8500L && tod <= 13800L;
            float chessChance = isNoonPeak ? 0.75f : (isAfternoon ? 0.35f : 0.10f);
            if (!hasWaitingHuman && villager.getRandom().nextFloat() > chessChance) continue;

            BlockPos freeStool = findFreeStoolNearBoard(level, boardPos, now);
            session.phase = Phase.WALKING_TO_BOARD;
            session.boardPos = boardPos.immutable();
            session.stoolPos = freeStool;
            session.walkTicks = 320;
            if (freeStool != null) {
                RESERVED_STOOLS.put(freeStool, now + 360);
                villager.getNavigation().moveTo(freeStool.getX() + 0.5, freeStool.getY(), freeStool.getZ() + 0.5, 0.62);
            } else {
                villager.getNavigation().moveTo(boardPos.getX() + 0.5, boardPos.getY(), boardPos.getZ() + 0.5, 0.62);
            }
            return;
        }

        session.cooldownTicks = 60;
    }

    private static void tickWalking(Villager villager, ServerLevel level, ChessSession session) {
        session.walkTicks--;
        if (session.walkTicks <= 0
                || session.boardPos == null
                || !(level.getBlockEntity(session.boardPos) instanceof XiangqiBoardBlockEntity be)) {
            endSession(villager, level, session, 100);
            return;
        }

        be.cleanupDisconnectedPlayers(level);
        if (!be.hasOpenAiSlot()) {
            endSession(villager, level, session, 100);
            return;
        }

        BlockPos target = session.stoolPos != null ? session.stoolPos : session.boardPos;
        if (villager.blockPosition().distSqr(target) <= 3.2) {
            sitOrStandAtBoard(villager, level, session);
            if (!be.assignVillagerSlot(villager.getUUID())) {
                endSession(villager, level, session, 100);
                return;
            }

            session.phase = Phase.PLAYING;
            session.thinkTicks = 45 + villager.getRandom().nextInt(30); // Ngồi ổn định 2.2 - 3.7s rồi mới đi nước đầu
            session.idleOpponentTicks = 0;
            session.sessionPlayTicks = 0;
            faceBoard(villager, session.boardPos);
            return;
        }

        if (session.walkTicks % 20 == 0 || villager.getNavigation().isDone()) {
            villager.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 0.62);
        }
    }

    private static void tickPlaying(Villager villager, ServerLevel level, ChessSession session) {
        if (session.boardPos == null
                || !(level.getBlockEntity(session.boardPos) instanceof XiangqiBoardBlockEntity be)) {
            endSession(villager, level, session, 120);
            return;
        }

        villager.getNavigation().stop();
        if (session.stoolPos != null && !villager.isPassenger()) {
            sitOrStandAtBoard(villager, level, session);
        }

        if (villager.blockPosition().distSqr(session.boardPos) > 49.0) {
            endSession(villager, level, session, 120);
            return;
        }

        faceBoard(villager, session.boardPos);
        be.cleanupDisconnectedPlayers(level);

        UUID myId = villager.getUUID();
        boolean amRed = myId.equals(be.getRedPlayerId()) && !be.isRedHuman();
        boolean amBlack = myId.equals(be.getBlackPlayerId()) && !be.isBlackHuman();
        if (!amRed && !amBlack) {
            endSession(villager, level, session, 140);
            return;
        }

        session.sessionPlayTicks++;
        // Tính tiền thuê theo giờ ngồi đánh cờ (chỉ người cầm Đỏ đại diện trả định kỳ để tránh trả trùng 2 lần)
        if (amRed && session.sessionPlayTicks > 0 && session.sessionPlayTicks % RENTAL_INTERVAL_TICKS == 0) {
            dropRentalEmerald(level, villager, session.boardPos);
        }

        XiangqiBoardState game = be.getGameState();
        if (game.isGameOver()) {
            payInitialRentalIfNeeded(level, villager, be, session.boardPos);
            session.phase = Phase.POST_GAME;
            session.thinkTicks = 100; // Nghỉ 5 giây ngắm lại tàn cuộc sau khi hết ván
            return;
        }

        boolean isMyTurn = (game.isRedTurn() && amRed) || (!game.isRedTurn() && amBlack);
        if (!isMyTurn) {
            session.idleOpponentTicks++;
            if (session.idleOpponentTicks > 1200) {
                endSession(villager, level, session, 140);
                return;
            }
            // Nhịp suy nghĩ tự nhiên: 2-3.5s nếu đấu Player, 3-6s nếu 2 dân làng đấu nhau
            session.thinkTicks = be.hasHumanPlayer()
                    ? (40 + villager.getRandom().nextInt(30))
                    : (60 + villager.getRandom().nextInt(60));
            return;
        }

        session.idleOpponentTicks = 0;

        if (be.getRedPlayerId() == null || be.getBlackPlayerId() == null) {
            if (hasNearbyPlayer(level, session.boardPos, 5.0)) {
                session.idleOpponentTicks++;
                if (session.idleOpponentTicks < 600) {
                    return;
                }
            }
        }

        if (session.thinkTicks > 0) {
            // Thỉnh thoảng gật đầu suy nghĩ như đang tính nước cờ
            if (session.thinkTicks == 25 && villager.getRandom().nextFloat() < 0.35f) {
                level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_AMBIENT,
                        SoundSource.NEUTRAL, 0.35f, 0.95f + villager.getRandom().nextFloat() * 0.1f);
            }
            session.thinkTicks--;
            return;
        }

        XiangqiVillagerAI.Move move = XiangqiVillagerAI.chooseMove(game, villager.getRandom());
        if (move != null && game.makeMove(move.from(), move.to())) {
            be.setSelectedIndex(-1);
            be.incrementMoveCount();
            level.playSound(null, session.boardPos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.85f, 1.1f);

            payInitialRentalIfNeeded(level, villager, be, session.boardPos);

            if (game.isGameOver()) {
                level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.7f, 1.0f);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        villager.getX(), villager.getY() + 1.8, villager.getZ(), 6, 0.25, 0.2, 0.25, 0.02);
                session.phase = Phase.POST_GAME;
                session.thinkTicks = 100;
            } else {
                session.thinkTicks = be.hasHumanPlayer()
                        ? (40 + villager.getRandom().nextInt(30))
                        : (60 + villager.getRandom().nextInt(60));
            }
        } else {
            session.phase = Phase.POST_GAME;
            session.thinkTicks = 80;
        }
    }

    private static void tickPostGame(Villager villager, ServerLevel level, ChessSession session) {
        if (session.boardPos == null || !(level.getBlockEntity(session.boardPos) instanceof XiangqiBoardBlockEntity be)) {
            endSession(villager, level, session, 180);
            return;
        }
        faceBoard(villager, session.boardPos);
        session.thinkTicks--;
        if (session.thinkTicks <= 0) {
            if (be.hasHumanPlayer()) {
                be.resetGameKeepPlayers();
                level.playSound(null, session.boardPos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.75f, 1.0f);
                session.phase = Phase.PLAYING;
                session.thinkTicks = 45;
                session.idleOpponentTicks = 0;
                session.sessionPlayTicks = 0;
            } else if (villager.getRandom().nextFloat() < 0.60f) {
                be.resetGameKeepPlayers();
                level.playSound(null, session.boardPos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.75f, 1.0f);
                session.phase = Phase.PLAYING;
                session.thinkTicks = 65;
                session.idleOpponentTicks = 0;
                session.sessionPlayTicks = 0;
            } else {
                if (be.getGameState().isGameOver()) {
                    be.resetGame();
                }
                endSession(villager, level, session, 240 + villager.getRandom().nextInt(180));
            }
        }
    }

    private static void sitOrStandAtBoard(Villager villager, ServerLevel level, ChessSession session) {
        villager.getNavigation().stop();
        if (session.stoolPos != null
                && level.getBlockState(session.stoolPos).is(TeaSetFeature.PLASTIC_STOOL_RED)
                && isStoolUnoccupied(level, session.stoolPos)) {
            SeatEntity seat = ModRegistry.createEntity(TeaSetFeature.SEAT_ENTITY, level);
            if (seat != null) {
                seat.setPos(session.stoolPos.getX() + 0.5, session.stoolPos.getY() + 0.42, session.stoolPos.getZ() + 0.5);
                level.addFreshEntity(seat);
                ModRegistry.startRiding(villager, seat);
            }
            RESERVED_STOOLS.remove(session.stoolPos);
        }
    }

    private static void payInitialRentalIfNeeded(ServerLevel level, Villager villager, XiangqiBoardBlockEntity be, BlockPos boardPos) {
        if (be.isRentalPaid() || be.getMoveCount() < 4) return;
        be.setRentalPaid(true);
        dropRentalEmerald(level, villager, boardPos);
    }

    private static void dropRentalEmerald(ServerLevel level, Villager villager, BlockPos boardPos) {
        double dropX = boardPos.getX() + 0.5 + (villager.getRandom().nextDouble() - 0.5) * 0.25;
        double dropY = boardPos.getY() + 0.22;
        double dropZ = boardPos.getZ() + 0.5 + (villager.getRandom().nextDouble() - 0.5) * 0.25;

        ItemEntity emerald = new ItemEntity(level, dropX, dropY, dropZ, new ItemStack(Items.EMERALD, BOARD_RENTAL_EMERALDS));
        emerald.setDeltaMovement(0.0, 0.12, 0.0);
        emerald.setDefaultPickUpDelay();
        level.addFreshEntity(emerald);

        level.playSound(null, boardPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.55f, 1.25f);
        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 0.45f, 1.05f);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, dropX, dropY + 0.2, dropZ, 5, 0.2, 0.15, 0.2, 0.02);

        BlockPos cartPos = TeaStallRegistry.findNearestPlayerCart(level, boardPos, CART_SEARCH_RADIUS);
        if (cartPos != null && level.getBlockEntity(cartPos) instanceof TeaCartBlockEntity cart) {
            cart.recordSaleStats(BOARD_RENTAL_EMERALDS, 1);
        }
    }

    private static void endSession(Villager villager, ServerLevel level, ChessSession session, int nextCooldown) {
        if (session.stoolPos != null) {
            RESERVED_STOOLS.remove(session.stoolPos);
        }
        if (level != null && session.boardPos != null
                && level.getBlockEntity(session.boardPos) instanceof XiangqiBoardBlockEntity be) {
            be.releasePlayer(villager.getUUID());
        }
        if (villager.getVehicle() instanceof SeatEntity seat) {
            villager.stopRiding();
            seat.discard();
        }
        villager.getNavigation().stop();
        session.phase = Phase.IDLE;
        session.boardPos = null;
        session.stoolPos = null;
        session.thinkTicks = 0;
        session.idleOpponentTicks = 0;
        session.walkTicks = 0;
        session.sessionPlayTicks = 0;
        session.cooldownTicks = nextCooldown;
    }

    private static boolean hasNearbyPlayer(ServerLevel level, BlockPos boardPos, double radius) {
        AABB box = new AABB(boardPos).inflate(radius);
        return !level.getEntitiesOfClass(Player.class, box, p -> !p.isSpectator()).isEmpty();
    }

    private static BlockPos findFreeStoolNearBoard(ServerLevel level, BlockPos boardPos, long now) {
        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(boardPos.offset(-2, -1, -2), boardPos.offset(2, 1, 2))) {
            if (!level.getBlockState(p).is(TeaSetFeature.PLASTIC_STOOL_RED)) continue;
            BlockPos imm = p.immutable();
            Long reserved = RESERVED_STOOLS.get(imm);
            if (reserved != null && reserved >= now) continue;
            if (isStoolUnoccupied(level, imm)
                    && level.getBlockState(imm.above()).getCollisionShape(level, imm.above()).isEmpty()) {
                candidates.add(imm);
            }
        }
        if (candidates.isEmpty()) return null;
        return candidates.get(level.getRandom().nextInt(candidates.size()));
    }

    private static boolean isStoolUnoccupied(ServerLevel level, BlockPos stoolPos) {
        return level.getEntitiesOfClass(SeatEntity.class, new AABB(stoolPos)).isEmpty();
    }

    private static void faceBoard(Villager villager, BlockPos boardPos) {
        if (boardPos != null) {
            villager.getLookControl().setLookAt(boardPos.getX() + 0.5, boardPos.getY() + 0.25, boardPos.getZ() + 0.5);
        }
    }

    public static boolean isEntityValidParticipant(ServerLevel level, UUID uuid, BlockPos boardPos) {
        if (uuid == null) return false;
        Entity entity = level.getEntity(uuid);
        if (entity == null || !entity.isAlive()) return false;
        return entity.blockPosition().distSqr(boardPos) <= 49.0;
    }
}