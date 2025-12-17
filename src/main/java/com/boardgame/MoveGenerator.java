package com.boardgame;

import java.util.ArrayList;
import java.util.List;

import com.boardgame.GameState.Player;

public class MoveGenerator {

    private static final long[] GUARD_MOVE_MASKS = new long[49];

    static {
        for (int i = 0; i < 49; i++) {
            long mask = 0L;

            int row = i / 7;
            int col = i % 7;

            if (row < 6) mask |= 1L << (i + 7); // Up
            if (row > 0) mask |= 1L << (i - 7); // Down
            if (col < 6) mask |= 1L << (i + 1); // Left
            if (col > 0) mask |= 1L << (i - 1); // Right

            GUARD_MOVE_MASKS[i] = mask;
        }
    }

    private static class BoardBitboardsContext {
        long[] ownTowers = new long[7];
        long ownGuard = 0L;

        long[] enemyTowers = new long[7];
        long enemyGuard = 0L;

        long ownPieces = 0L;              
        long ownPiecesWithoutGuard = 0L;  
        long enemyPieces = 0L;            
        long allPieces = 0L;              
    }

    public static List<Move> getPossibleMoves(GameState gameState) {
        List<Move> moves = new ArrayList<>();
        
        BoardBitboardsContext bitboards = new BoardBitboardsContext();
        if(gameState.getCurrentPlayer() == Player.RED) {
            bitboards.ownTowers = gameState.getRedTowers();
            bitboards.ownGuard = gameState.getRedGuard();
            bitboards.enemyTowers = gameState.getBlueTowers();
            bitboards.enemyGuard = gameState.getBlueGuard();
        } else {
            bitboards.ownTowers = gameState.getBlueTowers();
            bitboards.ownGuard = gameState.getBlueGuard();
            bitboards.enemyTowers = gameState.getRedTowers();
            bitboards.enemyGuard = gameState.getRedGuard();
        }

        bitboards.ownPieces = bitboards.ownGuard | bitboards.ownTowers[0] | bitboards.ownTowers[1] | bitboards.ownTowers[2] | bitboards.ownTowers[3] | bitboards.ownTowers[4] | bitboards.ownTowers[5] | bitboards.ownTowers[6];
        bitboards.ownPiecesWithoutGuard = bitboards.ownPieces & ~bitboards.ownGuard;
        bitboards.enemyPieces = bitboards.enemyGuard | bitboards.enemyTowers[0] | bitboards.enemyTowers[1] | bitboards.enemyTowers[2] | bitboards.enemyTowers[3] | bitboards.enemyTowers[4] | bitboards.enemyTowers[5] | bitboards.enemyTowers[6];
        bitboards.allPieces = bitboards.ownPieces | bitboards.enemyPieces;

        getPossibleTowerMoves(bitboards, moves);   
        getPossibleGuardMoves(bitboards, moves);
        return moves;
    }

    private static void getPossibleGuardMoves(BoardBitboardsContext bitboards, List<Move> moves) {
        int square = Long.numberOfTrailingZeros(bitboards.ownGuard);
        
        long enemy = GUARD_MOVE_MASKS[square] & bitboards.enemyPieces; 
        while (enemy != 0) {
            int targetSquare = Long.numberOfTrailingZeros(enemy);
            moves.add(new Move(square, targetSquare, 1, 0, MoveType.CAPTURE));
            enemy &= enemy - 1; // Entferne das niedrigstgesetzte Bit (LSB)
        }

        long empty = GUARD_MOVE_MASKS[square] & ~bitboards.allPieces;
        while (empty != 0) {
            int targetSquare = Long.numberOfTrailingZeros(empty);
            moves.add(new Move(square, targetSquare, 1, 0, MoveType.NORMAL));
            empty &= empty - 1; // Entferne das niedrigstgesetzte Bit (LSB)
        }
    }

    private static void getPossibleTowerMoves(BoardBitboardsContext bitboards, List<Move> moves) {

        // Generiere Züge für alle Türme
        for(int height = 1; height <= 7; height++) {
            long tower = bitboards.ownTowers[height - 1];
            while (tower != 0) {
                // Extrahiere das niedrigstgesetzte Bit (LSB)
                int square = Long.numberOfTrailingZeros(tower);        
                generateTowerUpMoves(square, height, bitboards, moves);
                generateTowerDownMoves(square, height, bitboards, moves);
                generateTowerRightMoves(square, height, bitboards, moves);
                generateTowerLeftMoves(square, height, bitboards, moves);

                tower &= tower - 1;
            }   
        }
    }

    public static void generateTowerUpMoves(int square, int height, BoardBitboardsContext bitboards, List<Move> moves) {
        int file = square % 7;
        int rank = square / 7;

        for (int step = 1; step <= height; step++) {
            int targetRank = rank + step;
            if (targetRank >= 7) break;

            int targetSquare = targetRank * 7 + file;
            if(checkTowerTargetSquare(square, targetSquare, step, height, bitboards, moves)) {
                break; // Stop if we hit a piece
            }
        }
    }

    private static void generateTowerDownMoves(int square, int height, BoardBitboardsContext bitboards, List<Move> moves) {
        int file = square % 7;
        int rank = square / 7;

        for (int step = 1; step <= height; step++) {
            int targetRank = rank - step;

            if (targetRank < 0) break;

            int targetSquare = targetRank * 7 + file;
            if(checkTowerTargetSquare(square, targetSquare, step, height, bitboards, moves)) {
                break; // Stop if we hit a piece
            }
        }
    }

    private static void generateTowerRightMoves(int square, int height, BoardBitboardsContext bitboards, List<Move> moves) {
        int file = square % 7;
        int rank = square / 7;
    
        for (int step = 1; step <= height; step++) {
            int targetFile = file - step;
            if (targetFile < 0) break;
    
            int targetSquare = rank * 7 + targetFile;
            if(checkTowerTargetSquare(square, targetSquare, step, height, bitboards, moves)){
                break; // Stop if we hit a piece
            };
        }
    }
    
    private static void generateTowerLeftMoves(int square, int height, BoardBitboardsContext bitboards, List<Move> moves) {
        int file = square % 7;
        int rank = square / 7;

        for (int step = 1; step <= height; step++) {
            int targetFile = file + step;
            if (targetFile >= 7) break;
    
            int targetSquare = rank * 7 + targetFile;
            if(checkTowerTargetSquare(square, targetSquare, step, height, bitboards, moves)) {
                break; // Stop if we hit a piece
            }
        }
    }

    private static boolean checkTowerTargetSquare(int square, int targetSquare, int step, int height, BoardBitboardsContext bitboards, List<Move> moves) {
        long targetMask = 1L << targetSquare;
        
        if ((bitboards.allPieces & targetMask) != 0) {
            for (int i = 0; i < step; i++) {
                if ((targetMask & bitboards.enemyTowers[i]) != 0) {
                    moves.add(new Move(square, targetSquare, step, height, MoveType.CAPTURE));
                    return true;
                }
            }
    
            if ((targetMask & bitboards.enemyGuard) != 0) {
                moves.add(new Move(square, targetSquare, step, height, MoveType.CAPTURE));
                return true;
            }
    
            if ((targetMask & bitboards.ownPiecesWithoutGuard) != 0) {
                moves.add(new Move(square, targetSquare, step, height, MoveType.STACK));
                return true;
            }
            return true;
        } else {
            moves.add(new Move(square, targetSquare, step, height, MoveType.NORMAL));
            return false;
        }
    }

}    
