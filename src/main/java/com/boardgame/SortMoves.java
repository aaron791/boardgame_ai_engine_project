package com.boardgame;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SortMoves {

    public static List<Move> sortMoves(GameState gameState, List<Move> moves, Move ttBestMove) {
        Map<Move, Integer> moveScoreCache = new HashMap<>();

        for (Move move : moves) {
            int score = evaluateMove(gameState, move);

            // Bonus für Transposition-Table-BestMove
            if (ttBestMove != null && move.equals(ttBestMove)) {
                score += 100000; // extrem hoher Bonus, damit ganz oben
            }

            moveScoreCache.put(move, score);
        }

        // Absteigend sortieren
        moves.sort(Comparator.comparingInt(m -> -moveScoreCache.get(m)));
        return moves;
    }

    private static int evaluateMove(GameState gameState, Move move) {
        int score = 0;

         // 1. Siegzug (Guard erreicht gegnerisches Feld)
        if ((gameState.getCurrentPlayer() == GameState.Player.RED && move.getPieceType() == 0 && move.getToSquare() == 3) || 
            (gameState.getCurrentPlayer() == GameState.Player.BLUE && move.getPieceType() == 0 && move.getToSquare() == 45)) {
            score += 10000;
        }
        
        // Schlagen eines gegnerischen Turms
        if (move.getMoveType() == MoveType.CAPTURE) {
            int capturedType = gameState.findBitboard(move.getToSquare());    
            if (capturedType == 0) {
                score += 10000; // Schlagen des gegnerischen Guards
                } 
            else {
                score += 100 + 10 * capturedType; // Turm schlagen, je höher desto besser
            }
        }
        // Stapelzug
        if (move.getMoveType() == MoveType.STACK) {
            int towerheight = gameState.findBitboard(move.getToSquare());
            score += 50 + (towerheight + move.getMovedHeight()) * 5; // Stacken ist immer gut
            if ((towerheight + move.getMovedHeight()) == 7) score += 20; // maximal gut gestapelt
        }
        
        // Guard in der Nähe des Ziels
        if (move.getPieceType() == 0) { 
            int toRank = move.getToSquare() / 7;
            int goalRank = (gameState.getCurrentPlayer() == GameState.Player.RED) ? 0 : 6;

            int dist = Math.abs(goalRank - toRank);
            int maxDist = 6;
            score += (maxDist - dist) * 10;
        }
    
        // Normaler Zug
        if (move.getMoveType() == MoveType.NORMAL) {
            // Grundwert
            score += 10;

            // Vorwärtsbonus
           if (move.getPieceType() != 0) {
                int fromRank = move.getFromSquare() / 7;
                int toRank = move.getToSquare() / 7;
                int forwardSteps = 0;

                if (gameState.getCurrentPlayer() == GameState.Player.RED && toRank < fromRank) {
                    forwardSteps = fromRank - toRank;
                }
                if (gameState.getCurrentPlayer() == GameState.Player.BLUE && toRank > fromRank) {
                    forwardSteps = toRank - fromRank;
                }

                score += forwardSteps * 5;
}
            // Zentrumskontrolle
            int to = move.getToSquare();
            int col = to % 7;
            int row = to / 7;
            if (col >= 2 && col <= 4 && row >= 2 && row <= 4) score += 5;
        }
        // Stapelposition: Mitte oder Rand

        // System.out.println("Evaluating move: " + move + " with score: " + score);
        return score;
    }
}
