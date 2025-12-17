package com.boardgame.ai;

import com.boardgame.GameState;
import com.boardgame.GameStateGenerator;
import com.boardgame.Move;
import com.boardgame.MoveGenerator;
import com.boardgame.SortMoves;
import com.boardgame.TranspositionTable;

import java.util.List;


public class AlphaBetaAI {
    private int stateCount;
    private int reachedDepth;
    private final TranspositionTable transpositionTable;
    
    public AlphaBetaAI() {
        this.transpositionTable = new TranspositionTable();
    }

    public int getReachedDepth() {
        return reachedDepth;
    }

    public int getStateCount() {
        return stateCount;
    }
    /**
     * Findet den besten Zug bis zur angegebenen Tiefe.
     *
     * @param state Der aktuelle Spielzustand.
     * @param maxDepth Maximale Suchtiefe.
     * @return Der gefundene beste Zug.
     */
    
    public Move findBestMoveFixedDepth(GameState gamestate, int maxDepth) {
       stateCount = 0;
       return searchRoot(gamestate, maxDepth, Long.MAX_VALUE);
   }

    /**
     * Findet den besten Zug innerhalb des Zeitlimits (Millisekunden).
     * Nutzt Iterative Deepening: startet bei Tiefe 1 und erhöht bis Ablauf.
     *
     * @param state           Der aktuelle Spielzustand.
     * @param timeLimitMillis Zeitbudget in Millisekunden.
     * @return Der beste Zug, der vor Ablauf gefunden wurde.
     */
   
     public Move findBestMoveIterative(GameState gamestate, long timeLimitMillis) {
        stateCount = 0;
        long startTime = System.nanoTime();
        long endTime = startTime + timeLimitMillis * 1_000_000L;
        Move bestMove = null;
        int depth = 1;

        while (System.nanoTime() < endTime) {
            Move move = searchRoot(gamestate, depth, endTime);
            if (System.nanoTime() < endTime && move != null) {
                bestMove = move;
                this.reachedDepth = depth;
            }
            depth++;
        }
        return bestMove;
    }
    
    /**
     * Sucht den besten Zug führt erste Iteration durch.
     *
     * @param gamestate Der aktuelle Spielzustand.
     * @param key      Der Zobrist-Schlüssel des Spielzustands.
     * @param depth    Verbleibende Suchtiefe.
     * @param endTime  Zeitlimit in Nanosekunden.
     * @return Der beste Zug für den aktuellen Zustand.
     */
    private Move searchRoot(GameState gamestate, int depth, long endTime) {
        double bestVal = Double.NEGATIVE_INFINITY;
        Move bestMove = null;

        // Transposition Table Abfrage
        long key = gamestate.getZobristKey();
        TranspositionTable.TTEntry entry = transpositionTable.getTranspositionTEntry(key);

        // Move Sortierung
        List<Move> allMoves = MoveGenerator.getPossibleMoves(gamestate);
        Move ttBestMove = (entry != null) ? entry.bestMove : null;
        List<Move> moves = SortMoves.sortMoves(gamestate, allMoves, ttBestMove);

        for (Move move : moves) {
            GameState nextState = GameStateGenerator.cloneGameState(gamestate);
            nextState.applyMove(move);
            double value = - alphaBeta(nextState, depth - 1, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, endTime);
            if (value > bestVal) {
                bestVal = value;
                bestMove = move;
            }
        }
        return bestMove;
    }

        /**
         * Kernmethode: rekursive Alpha-Beta-Suche.
         *
         * @param gamestate Der aktuelle Spielzustand.
         * @param depth Verbleibende Suchtiefe.
         * @param alpha Alpha-Wert (Max-Spieler).
         * @param beta  Beta-Wert (Min-Spieler).
         * @param maxPlayer Gibt an, ob der aktuelle Spieler maximiert.
         * @return Bewertungswert der Position.
         */
    private double alphaBeta(GameState gamestate, int depth, double alpha, double beta, long endTime) {
        stateCount++;

        double eval;
        if (gamestate.isGameOver()) {
            eval = EvaluateGameState.evaluate(gamestate) - depth;
            transpositionTable.setTranspositionTTEntry(gamestate.getZobristKey(), depth, (int)eval, TranspositionTable.TTEntry.Bound.EXACT, null);
            return eval;
        }

        if (depth == 0 || System.nanoTime() >= endTime) {
            eval = EvaluateGameState.evaluate(gamestate);
            transpositionTable.setTranspositionTTEntry(gamestate.getZobristKey(), depth, (int)eval, TranspositionTable.TTEntry.Bound.EXACT, null);
            return eval;
        }

        // Transposition Table Abfrage
        long key = gamestate.getZobristKey();
        TranspositionTable.TTEntry entry = transpositionTable.getTranspositionTEntry(key);
        if (entry != null && entry.depth >= depth) {
            if (entry.bound == TranspositionTable.TTEntry.Bound.EXACT) return entry.evaluation;
            if (entry.bound == TranspositionTable.TTEntry.Bound.LOWER) alpha = Math.max(alpha, entry.evaluation);
            else if (entry.bound == TranspositionTable.TTEntry.Bound.UPPER) beta = Math.min(beta, entry.evaluation);
            if (alpha >= beta) return entry.evaluation;
        }
        
    
        double originalAlpha = alpha;
        Move bestMove = null;
        double value = Double.NEGATIVE_INFINITY;

        // Move Sortierung
        List<Move> allMoves = MoveGenerator.getPossibleMoves(gamestate);
        Move ttBestMove = (entry != null) ? entry.bestMove : null;
        List<Move> moves = SortMoves.sortMoves(gamestate, allMoves, ttBestMove);

        boolean firstMove = true;

        for (Move move : moves) {
            GameState nextState = GameStateGenerator.cloneGameState(gamestate);
            nextState.applyMove(move);

            // double childValue = -alphaBeta(nextState, depth - 1, -beta, -alpha, endTime);
            // (PVS) Bei erstem Zug normalen Alpha-Beta, danach Principal Variation Search
            // (PVS) mit Re-Search bei Alpha-Hit
            double childValue;
            if (firstMove) {
                // normaler AlphaBeta für den ersten Zug
                childValue = -alphaBeta(nextState, depth - 1, -beta, -alpha, endTime);
                firstMove = false;
            } else {
                // Principal Variation Search für alle weiteren
                childValue = -alphaBeta(nextState, depth - 1, -alpha - 1, -alpha, endTime);
                if (childValue > alpha && childValue < beta) {
                    // Re-search nötig
                    childValue = -alphaBeta(nextState, depth - 1, -beta, -alpha, endTime);
                }
            }

            if (childValue > value) {
                value = childValue;
                bestMove = move;
            }

            alpha = Math.max(alpha, value);

            if (alpha >= beta) break; // Beta-Cutoff
        }
        
         // Bound bestimmen für TT
        TranspositionTable.TTEntry.Bound bound;
        if (value <= originalAlpha) {
            bound = TranspositionTable.TTEntry.Bound.UPPER;
        } else if (value >= beta) {
            bound = TranspositionTable.TTEntry.Bound.LOWER;
        } else {
            bound = TranspositionTable.TTEntry.Bound.EXACT;
        }

        transpositionTable.setTranspositionTTEntry(gamestate.getZobristKey(), depth, value, bound, bestMove);
        return value;
    }

}
