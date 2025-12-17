package com.boardgame;


public class Move {
    private final int fromSquare;      // Startfeld (0–48 für 7x7)
    private final int toSquare;        // Zielfeld
    private final int movedHeight;     // Anzahl der bewegten Steine
    private final int pieceType;       // 0 = Guard, 1–7 = Tower der Höhe n
    private final MoveType moveType;   // NORMAL, STACK, CAPTURE

    private static final String[] SQUARE_NOTATION = new String[49];

    static {
        for (int i = 0; i < 49; i++) {
            int file = 6 - (i % 7);
            int rank = 1 + (i / 7);
            char fileChar = (char) ('A' + file);
            SQUARE_NOTATION[i] = "" + fileChar + rank;
        }
    }

    // Konstruktor
    public Move(int fromSquare, int toSquare, int movedHeight, int pieceType, MoveType moveType) {
        this.fromSquare = fromSquare;
        this.toSquare = toSquare;
        this.movedHeight = movedHeight;
        this.pieceType = pieceType;
        this.moveType = moveType;
    }

    // Getter-Methoden
    public int getFromSquare() {
        return fromSquare;
    }

    public int getToSquare() {
        return toSquare;
    }

    public int getMovedHeight() {
        return movedHeight;
    }

    public int getPieceType() {
        return pieceType;
    }

    public MoveType getMoveType() {
        return moveType;
    }

    // Optionale Hilfsmethode für lesbaren Figurentyp
    public static String getPieceName(int pieceType) {
        if (pieceType == 0) return "GUARD";
        if (pieceType >= 1 && pieceType <= 7) return "TOWER_" + pieceType;
        return "UNKNOWN";
    }

    // @Override
    // public String toString() {
    //     return "Move Type: " + moveType.toString().toLowerCase() +
    //            ", Piece: " + getPieceName(pieceType).toLowerCase() +
    //            ", From: " + fromSquare +
    //            ", To: " + toSquare +
    //            ", Pieces Moved: " + movedHeight;
    // }

    @Override
    public String toString() {
        return SQUARE_NOTATION[fromSquare] + "-" + SQUARE_NOTATION[toSquare] + "-" + movedHeight;
    }

}
