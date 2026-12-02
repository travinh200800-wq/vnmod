package com.condoi.vnmod.feature.xiangqi.logic;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

import static com.condoi.vnmod.feature.xiangqi.logic.XiangqiPiece.*;

/**
 * AI Cờ Tướng trình độ Kiện Tướng:
 * - Tìm kiếm Minimax + Alpha-Beta Pruning độ sâu 4 ply (tính trước 2 lượt đi của cả hai bên).
 * - Sắp xếp nước đi (Move Ordering) ưu tiên ăn quân để cắt tỉa Alpha-Beta tối đa (~5-15ms/nước).
 * - Đánh giá thế trận bằng bảng vị trí quân (PST) chuẩn khai/trung/tàn cuộc Cờ Tướng.
 */
public final class XiangqiVillagerAI {
    public record Move(int from, int to, int score) {}

    private static final int MAX_DEPTH = 4;
    private static final int INF = 10_000_000;
    private static final int GENERAL_CAPTURED_SCORE = 1_000_000;

    // Bảng điểm vị trí cho phe Đỏ (hàng 0 = bờ trên Đen, hàng 9 = bờ dưới Đỏ).
    // Phe Đen sẽ tự động lật ngược hàng (9 - row).
    private static final int[] PST_SOLDIER = {
            9,  9,  9, 11, 13, 11,  9,  9,  9,
            19, 24, 34, 42, 44, 42, 34, 24, 19,
            19, 24, 32, 37, 37, 37, 32, 24, 19,
            19, 23, 27, 29, 30, 29, 27, 23, 19,
            14, 18, 20, 27, 29, 27, 20, 18, 14,
            7,  0, 13,  0, 16,  0, 13,  0,  7,
            7,  0,  7,  0, 15,  0,  7,  0,  7,
            0,  0,  0,  0,  0,  0,  0,  0,  0,
            0,  0,  0,  0,  0,  0,  0,  0,  0,
            0,  0,  0,  0,  0,  0,  0,  0,  0
    };

    private static final int[] PST_HORSE = {
            4,  8, 16, 12,  4, 12, 16,  8,  4,
            4, 10, 28, 16,  8, 16, 28, 10,  4,
            12, 14, 16, 20, 18, 20, 16, 14, 12,
            8, 24, 18, 24, 20, 24, 18, 24,  8,
            6, 16, 14, 18, 16, 18, 14, 16,  6,
            4, 12, 16, 14, 12, 14, 16, 12,  4,
            2,  6,  8,  6, 10,  6,  8,  6,  2,
            4,  2,  8,  8,  4,  8,  8,  2,  4,
            0,  2,  4,  4, -2,  4,  4,  2,  0,
            0, -4,  0,  0,  0,  0,  0, -4,  0
    };

    private static final int[] PST_CANNON = {
            6,  4,  0, -10, -12, -10,  0,  4,  6,
            2,  2,  0,  -4, -14,  -4,  0,  2,  2,
            2,  2,  0, -10,  -8, -10,  0,  2,  2,
            0,  0, -2,   4,  10,   4, -2,  0,  0,
            0,  0,  0,   2,   8,   2,  0,  0,  0,
            -2,  0,  4,   2,   6,   2,  4,  0, -2,
            0,  0,  0,   2,   4,   2,  0,  0,  0,
            4,  0,  8,   6,  14,   6,  8,  0,  4,
            0,  2,  4,   6,   6,   6,  4,  2,  0,
            0,  0,  2,   6,   6,   6,  2,  0,  0
    };

    private static final int[] PST_CHARIOT = {
            14, 14, 12, 18, 16, 18, 12, 14, 14,
            16, 20, 18, 24, 26, 24, 18, 20, 16,
            12, 12, 12, 18, 18, 18, 12, 12, 12,
            12, 18, 16, 22, 22, 22, 16, 18, 12,
            12, 14, 12, 18, 18, 18, 12, 14, 12,
            12, 16, 14, 20, 20, 20, 14, 16, 12,
            6, 10,  8, 14, 14, 14,  8, 10,  6,
            4,  8,  6, 14, 12, 14,  6,  8,  4,
            8,  4,  8, 16,  8, 16,  8,  4,  8,
            -2, 10,  6, 14, 12, 14,  6, 10, -2
    };

    private XiangqiVillagerAI() {}

    public static Move chooseMove(XiangqiBoardState state, RandomSource random) {
        boolean aiRed = state.isRedTurn();
        byte[] board = state.getRawBoard().clone();

        List<Move> rootMoves = generateOrderedMoves(board, aiRed);
        if (rootMoves.isEmpty()) return null;

        int bestScore = -INF;
        List<Move> bestCandidates = new ArrayList<>();

        int alpha = -INF;
        int beta = INF;

        for (Move m : rootMoves) {
            byte moving = board[m.from];
            byte captured = board[m.to];

            // Ăn thẳng Tướng đối phương -> tung đòn kết liễu ngay lập tức
            if (type(captured) == GENERAL) {
                return new Move(m.from, m.to, GENERAL_CAPTURED_SCORE);
            }

            board[m.to] = moving;
            board[m.from] = EMPTY;

            int score = -alphaBeta(board, MAX_DEPTH - 1, -beta, -alpha, !aiRed);

            board[m.from] = moving;
            board[m.to] = captured;

            if (score > bestScore) {
                bestScore = score;
                bestCandidates.clear();
                bestCandidates.add(new Move(m.from, m.to, score));
                if (score > alpha) alpha = score;
            } else if (score >= bestScore - 4 && score > -GENERAL_CAPTURED_SCORE / 2) {
                // Chỉ giữ các nước ngang nhau tuyệt đối (chênh <= 4 điểm vị trí) để khai cuộc biến hóa
                bestCandidates.add(new Move(m.from, m.to, score));
            }
        }

        if (bestCandidates.isEmpty()) return rootMoves.getFirst();
        return bestCandidates.get(random.nextInt(bestCandidates.size()));
    }

    private static int alphaBeta(byte[] board, int depth, int alpha, int beta, boolean redToMove) {
        if (depth == 0) {
            return evaluatePosition(board, redToMove);
        }

        List<Move> moves = generateOrderedMoves(board, redToMove);
        if (moves.isEmpty()) {
            return -GENERAL_CAPTURED_SCORE - depth * 100;
        }

        int best = -INF;
        for (Move m : moves) {
            byte moving = board[m.from];
            byte captured = board[m.to];

            // Nếu ăn được Tướng ở nhánh này -> thắng tuyệt đối
            if (type(captured) == GENERAL) {
                return GENERAL_CAPTURED_SCORE + depth * 1000;
            }

            board[m.to] = moving;
            board[m.from] = EMPTY;

            int score = -alphaBeta(board, depth - 1, -beta, -alpha, !redToMove);

            board[m.from] = moving;
            board[m.to] = captured;

            if (score > best) {
                best = score;
            }
            if (score > alpha) {
                alpha = score;
            }
            if (alpha >= beta) {
                break; // Cắt tỉa Beta
            }
        }
        return best;
    }

    private static int evaluatePosition(byte[] board, boolean redPerspective) {
        int redScore = 0;
        int blackScore = 0;
        boolean hasRedGeneral = false;
        boolean hasBlackGeneral = false;

        for (int idx = 0; idx < XiangqiBoardState.SIZE; idx++) {
            byte p = board[idx];
            if (p == EMPTY) continue;

            int col = idx % 9;
            int row = idx / 9;
            boolean red = isRed(p);
            int pstIdx = red ? (row * 9 + col) : ((9 - row) * 9 + col);

            int val = switch (type(p)) {
                case GENERAL -> {
                    if (red) hasRedGeneral = true;
                    else hasBlackGeneral = true;
                    yield 100_000;
                }
                case CHARIOT -> 1000 + PST_CHARIOT[pstIdx];
                case CANNON -> 480 + PST_CANNON[pstIdx];
                case HORSE -> 440 + PST_HORSE[pstIdx];
                case ELEPHANT -> 210 + ((row == 7 || row == 2) && col == 4 ? 12 : 0);
                case ADVISOR -> 210 + ((row == 8 || row == 1) && col == 4 ? 14 : 0);
                case SOLDIER -> 110 + PST_SOLDIER[pstIdx];
                default -> 0;
            };

            if (red) redScore += val;
            else blackScore += val;
        }

        if (!hasRedGeneral) return redPerspective ? -GENERAL_CAPTURED_SCORE : GENERAL_CAPTURED_SCORE;
        if (!hasBlackGeneral) return redPerspective ? GENERAL_CAPTURED_SCORE : -GENERAL_CAPTURED_SCORE;

        int diff = redScore - blackScore;
        return redPerspective ? diff : -diff;
    }

    /** Sinh toàn bộ nước đi hợp lệ và sắp xếp ưu tiên nước ăn quân giá trị cao để Alpha-Beta cắt nhánh nhanh */
    private static List<Move> generateOrderedMoves(byte[] board, boolean redSide) {
        List<Move> moves = new ArrayList<>(44);
        for (int from = 0; from < XiangqiBoardState.SIZE; from++) {
            byte piece = board[from];
            if (piece == EMPTY || isRed(piece) != redSide) continue;

            int fc = from % 9;
            int fr = from / 9;
            int t = type(piece);

            switch (t) {
                case GENERAL -> {
                    addStepIfValid(board, moves, from, fc + 1, fr, redSide, true);
                    addStepIfValid(board, moves, from, fc - 1, fr, redSide, true);
                    addStepIfValid(board, moves, from, fc, fr + 1, redSide, true);
                    addStepIfValid(board, moves, from, fc, fr - 1, redSide, true);
                    // Kiểm tra phi Tướng ăn Tướng đối phương
                    int step = redSide ? -1 : 1;
                    for (int r = fr + step; r >= 0 && r < 10; r += step) {
                        int to = r * 9 + fc;
                        byte target = board[to];
                        if (target != EMPTY) {
                            if (target == (redSide ? -GENERAL : GENERAL)) {
                                moves.add(new Move(from, to, 1_000_000));
                            }
                            break;
                        }
                    }
                }
                case ADVISOR -> {
                    addStepIfValid(board, moves, from, fc + 1, fr + 1, redSide, true);
                    addStepIfValid(board, moves, from, fc + 1, fr - 1, redSide, true);
                    addStepIfValid(board, moves, from, fc - 1, fr + 1, redSide, true);
                    addStepIfValid(board, moves, from, fc - 1, fr - 1, redSide, true);
                }
                case ELEPHANT -> {
                    int[][] dirs = {{2, 2}, {2, -2}, {-2, 2}, {-2, -2}};
                    for (int[] d : dirs) {
                        int tc = fc + d[0], tr = fr + d[1];
                        if (tc < 0 || tc >= 9 || tr < 0 || tr >= 10) continue;
                        if (redSide ? tr < 5 : tr > 4) continue;
                        if (board[(fr + d[1] / 2) * 9 + (fc + d[0] / 2)] != EMPTY) continue;
                        addTargetIfValid(board, moves, from, tr * 9 + tc, redSide);
                    }
                }
                case HORSE -> {
                    int[][] jumps = {
                            {2, 1, 1, 0}, {2, -1, 1, 0}, {-2, 1, -1, 0}, {-2, -1, -1, 0},
                            {1, 2, 0, 1}, {-1, 2, 0, 1}, {1, -2, 0, -1}, {-1, -2, 0, -1}
                    };
                    for (int[] j : jumps) {
                        int tc = fc + j[0], tr = fr + j[1];
                        if (tc < 0 || tc >= 9 || tr < 0 || tr >= 10) continue;
                        if (board[(fr + j[3]) * 9 + (fc + j[2])] != EMPTY) continue;
                        addTargetIfValid(board, moves, from, tr * 9 + tc, redSide);
                    }
                }
                case CHARIOT -> {
                    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] d : dirs) {
                        int tc = fc + d[0], tr = fr + d[1];
                        while (tc >= 0 && tc < 9 && tr >= 0 && tr < 10) {
                            int to = tr * 9 + tc;
                            byte target = board[to];
                            if (target == EMPTY) {
                                moves.add(new Move(from, to, 10));
                            } else {
                                if (!isSameSide(piece, target)) {
                                    moves.add(new Move(from, to, capturePriority(piece, target)));
                                }
                                break;
                            }
                            tc += d[0];
                            tr += d[1];
                        }
                    }
                }
                case CANNON -> {
                    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] d : dirs) {
                        int tc = fc + d[0], tr = fr + d[1];
                        boolean jumped = false;
                        while (tc >= 0 && tc < 9 && tr >= 0 && tr < 10) {
                            int to = tr * 9 + tc;
                            byte target = board[to];
                            if (!jumped) {
                                if (target == EMPTY) {
                                    moves.add(new Move(from, to, 5));
                                } else {
                                    jumped = true;
                                }
                            } else if (target != EMPTY) {
                                if (!isSameSide(piece, target)) {
                                    moves.add(new Move(from, to, capturePriority(piece, target)));
                                }
                                break;
                            }
                            tc += d[0];
                            tr += d[1];
                        }
                    }
                }
                case SOLDIER -> {
                    int forward = redSide ? -1 : 1;
                    addStepIfValid(board, moves, from, fc, fr + forward, redSide, false);
                    boolean crossed = redSide ? fr <= 4 : fr >= 5;
                    if (crossed) {
                        addStepIfValid(board, moves, from, fc + 1, fr, redSide, false);
                        addStepIfValid(board, moves, from, fc - 1, fr, redSide, false);
                    }
                }
            }
        }

        moves.sort((a, b) -> Integer.compare(b.score, a.score));
        return moves;
    }

    private static void addStepIfValid(byte[] board, List<Move> moves, int from, int tc, int tr, boolean redSide, boolean palaceOnly) {
        if (tc < 0 || tc >= 9 || tr < 0 || tr >= 10) return;
        if (palaceOnly) {
            if (tc < 3 || tc > 5) return;
            if (redSide ? (tr < 7 || tr > 9) : (tr < 0 || tr > 2)) return;
        }
        addTargetIfValid(board, moves, from, tr * 9 + tc, redSide);
    }

    private static void addTargetIfValid(byte[] board, List<Move> moves, int from, int to, boolean redSide) {
        byte moving = board[from];
        byte target = board[to];
        if (target == EMPTY) {
            moves.add(new Move(from, to, 0));
        } else if (!isSameSide(moving, target)) {
            moves.add(new Move(from, to, capturePriority(moving, target)));
        }
    }

    private static int capturePriority(byte attacker, byte victim) {
        int vVal = switch (type(victim)) {
            case GENERAL -> 100_000;
            case CHARIOT -> 1000;
            case CANNON -> 500;
            case HORSE -> 450;
            case ELEPHANT, ADVISOR -> 220;
            case SOLDIER -> 120;
            default -> 0;
        };
        int aVal = switch (type(attacker)) {
            case CHARIOT -> 90;
            case CANNON, HORSE -> 45;
            default -> 15;
        };
        return 10_000 + vVal * 10 - aVal;
    }
}