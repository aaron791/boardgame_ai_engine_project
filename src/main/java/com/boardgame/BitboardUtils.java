package com.boardgame;

public class BitboardUtils {

    /**
     * Setzt ein Bit an der angegebenen Position im Bitboard.
     *
     * @param bitboard Das ursprüngliche Bitboard.
     * @param position Die Position (0-48), an der das Bit gesetzt werden soll.
     * @return Das aktualisierte Bitboard.
     */
    public static long setBit(long bitboard, int position) {
        return bitboard | (1L << position);
    }

    /**
     * Löscht ein Bit an der angegebenen Position im Bitboard.
     *
     * @param bitboard Das ursprüngliche Bitboard.
     * @param position Die Position (0-48), an der das Bit gelöscht werden soll.
     * @return Das aktualisierte Bitboard.
     */
    public static long clearBit(long bitboard, int position) {
        return bitboard & ~(1L << position);
    }

    /**
     * Überprüft, ob ein Bit an der angegebenen Position im Bitboard gesetzt ist.
     *
     * @param bitboard Das Bitboard.
     * @param position Die Position (0-48), die überprüft werden soll.
     * @return `true`, wenn das Bit gesetzt ist, andernfalls `false`.
     */
    public static boolean isBitSet(long bitboard, int position) {
        return (bitboard & (1L << position)) != 0;
    }
}