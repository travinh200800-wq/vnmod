package com.condoi.vnmod.feature.xiangqi.logic;

/**
 * Định nghĩa 7 loại quân Cờ Tướng cho 2 phe Đỏ (> 0) và Đen (< 0).
 * Mã hóa dạng byte để lưu NBT cực nhẹ:
 *  Đỏ:  1=Tướng(帥), 2=Sĩ(仕), 3=Tượng(相), 4=Xe(俥), 5=Pháo(炮), 6=Mã(傌), 7=Tốt(兵)
 *  Đen: -1=Tướng(將), -2=Sĩ(士), -3=Tượng(象), -4=Xe(車), -5=Pháo(砲), -6=Mã(馬), -7=Tốt(卒)
 */
public final class XiangqiPiece {
    public static final byte EMPTY = 0;

    public static final byte GENERAL = 1;
    public static final byte ADVISOR = 2;
    public static final byte ELEPHANT = 3;
    public static final byte CHARIOT = 4;
    public static final byte CANNON = 5;
    public static final byte HORSE = 6;
    public static final byte SOLDIER = 7;

    private XiangqiPiece() {}

    public static boolean isRed(byte piece) {
        return piece > 0;
    }

    public static boolean isBlack(byte piece) {
        return piece < 0;
    }

    public static boolean isSameSide(byte a, byte b) {
        return (a > 0 && b > 0) || (a < 0 && b < 0);
    }

    public static int type(byte piece) {
        return Math.abs(piece);
    }

    /** Trả về chỉ số cột (0..6) trên texture atlas xiangqi_pieces.png */
    public static int atlasCol(byte piece) {
        return Math.max(0, Math.min(6, type(piece) - 1));
    }

    /** Trả về chỉ số hàng (0=Đỏ, 1=Đen) trên texture atlas xiangqi_pieces.png */
    public static int atlasRow(byte piece) {
        return isRed(piece) ? 0 : 1;
    }

    public static String vietnameseName(byte piece) {
        String name = switch (type(piece)) {
            case GENERAL -> "Tướng";
            case ADVISOR -> "Sĩ";
            case ELEPHANT -> "Tượng";
            case CHARIOT -> "Xe";
            case CANNON -> "Pháo";
            case HORSE -> "Mã";
            case SOLDIER -> "Tốt";
            default -> "";
        };
        if (name.isEmpty()) return "";
        return name + (isRed(piece) ? " Đỏ" : " Đen");
    }
}