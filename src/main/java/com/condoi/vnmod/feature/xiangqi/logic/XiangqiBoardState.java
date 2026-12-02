package com.condoi.vnmod.feature.xiangqi.logic;

import java.util.Arrays;

import static com.condoi.vnmod.feature.xiangqi.logic.XiangqiPiece.*;

/**
 * Trạng thái bàn cờ 9 cột x 10 hàng (index = row * 9 + col).
 * Chế độ chơi thực tế: không khóa nước khi bị chiếu, không gợi ý — ăn được Tướng là thắng.
 */
public class XiangqiBoardState {
    public static final int COLS = 9;
    public static final int ROWS = 10;
    public static final int SIZE = COLS * ROWS;

    private final byte[] board = new byte[SIZE];
    private boolean redTurn = true;
    private int lastFrom = -1;
    private int lastTo = -1;

    public XiangqiBoardState() {
        reset();
    }

    public void reset() {
        Arrays.fill(board, EMPTY);
        redTurn = true;
        lastFrom = -1;
        lastTo = -1;

        byte[] backRank = {CHARIOT, HORSE, ELEPHANT, ADVISOR, GENERAL, ADVISOR, ELEPHANT, HORSE, CHARIOT};
        for (int c = 0; c < COLS; c++) {
            board[index(c, 0)] = (byte) -backRank[c];
            board[index(c, 9)] = backRank[c];
        }
        board[index(1, 2)] = -CANNON;
        board[index(7, 2)] = -CANNON;
        board[index(1, 7)] = CANNON;
        board[index(7, 7)] = CANNON;
        for (int c = 0; c < COLS; c += 2) {
            board[index(c, 3)] = -SOLDIER;
            board[index(c, 6)] = SOLDIER;
        }
    }

    public static int index(int col, int row) {
        return row * COLS + col;
    }

    public static int col(int idx) {
        return idx % COLS;
    }

    public static int row(int idx) {
        return idx / COLS;
    }

    public byte get(int idx) {
        return (idx >= 0 && idx < SIZE) ? board[idx] : EMPTY;
    }

    public byte[] getRawBoard() {
        return board;
    }

    public void loadRawBoard(byte[] data) {
        if (data != null && data.length == SIZE) {
            System.arraycopy(data, 0, board, 0, SIZE);
        }
    }

    public boolean isRedTurn() {
        return redTurn;
    }

    public void setRedTurn(boolean redTurn) {
        this.redTurn = redTurn;
    }

    public int getLastFrom() {
        return lastFrom;
    }

    public int getLastTo() {
        return lastTo;
    }

    public void setLastMove(int from, int to) {
        this.lastFrom = from;
        this.lastTo = to;
    }

    public boolean hasGeneral(boolean redSide) {
        byte g = redSide ? GENERAL : (byte) -GENERAL;
        for (int i = 0; i < SIZE; i++) {
            if (board[i] == g) return true;
        }
        return false;
    }

    public boolean isGameOver() {
        return !hasGeneral(true) || !hasGeneral(false);
    }

    /** Chỉ kiểm tra đúng cách đi của từng quân, không ép đỡ chiếu hay chặn nước tự chiếu */
    public boolean isValidMove(int from, int to) {
        if (isGameOver()) return false;
        if (from < 0 || from >= SIZE || to < 0 || to >= SIZE || from == to) return false;
        byte piece = board[from];
        if (piece == EMPTY) return false;
        if (isRed(piece) != redTurn) return false;
        byte target = board[to];
        if (target != EMPTY && isSameSide(piece, target)) return false;

        return canPseudoMove(from, to);
    }

    public boolean makeMove(int from, int to) {
        if (!isValidMove(from, to)) return false;
        board[to] = board[from];
        board[from] = EMPTY;
        lastFrom = from;
        lastTo = to;
        redTurn = !redTurn;
        return true;
    }

    private boolean canPseudoMove(int from, int to) {
        byte piece = board[from];
        byte target = board[to];
        int fc = col(from), fr = row(from);
        int tc = col(to), tr = row(to);
        int dc = tc - fc, dr = tr - fr;
        int adc = Math.abs(dc), adr = Math.abs(dr);
        boolean red = isRed(piece);

        return switch (type(piece)) {
            case GENERAL -> {
                // Ăn thẳng Tướng đối phương nếu lộ mặt (phi tướng)
                if (target == (red ? -GENERAL : GENERAL) && fc == tc && countBetween(from, to) == 0) {
                    yield true;
                }
                yield (adc + adr == 1) && inPalace(tc, tr, red);
            }
            case ADVISOR -> (adc == 1 && adr == 1) && inPalace(tc, tr, red);
            case ELEPHANT -> {
                if (adc != 2 || adr != 2) yield false;
                if (red ? tr < 5 : tr > 4) yield false;
                yield board[index(fc + dc / 2, fr + dr / 2)] == EMPTY;
            }
            case HORSE -> {
                if (!((adc == 2 && adr == 1) || (adc == 1 && adr == 2))) yield false;
                int legC = fc + (adc == 2 ? dc / 2 : 0);
                int legR = fr + (adr == 2 ? dr / 2 : 0);
                yield board[index(legC, legR)] == EMPTY;
            }
            case CHARIOT -> (fc == tc || fr == tr) && countBetween(from, to) == 0;
            case CANNON -> {
                if (fc != tc && fr != tr) yield false;
                int between = countBetween(from, to);
                yield target == EMPTY ? between == 0 : between == 1;
            }
            case SOLDIER -> {
                int forward = red ? -1 : 1;
                if (dr == forward && dc == 0) yield true;
                boolean crossedRiver = red ? fr <= 4 : fr >= 5;
                yield crossedRiver && dr == 0 && adc == 1;
            }
            default -> false;
        };
    }

    private boolean inPalace(int c, int r, boolean red) {
        if (c < 3 || c > 5) return false;
        return red ? (r >= 7 && r <= 9) : (r >= 0 && r <= 2);
    }

    private int countBetween(int from, int to) {
        int fc = col(from), fr = row(from);
        int tc = col(to), tr = row(to);
        int stepC = Integer.compare(tc, fc);
        int stepR = Integer.compare(tr, fr);
        int c = fc + stepC, r = fr + stepR;
        int count = 0;
        while (c != tc || r != tr) {
            if (board[index(c, r)] != EMPTY) count++;
            c += stepC;
            r += stepR;
        }
        return count;
    }
}