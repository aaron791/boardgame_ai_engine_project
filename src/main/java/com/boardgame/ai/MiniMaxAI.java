package com.boardgame.ai;

import java.util.List;

import com.boardgame.GameState;
import com.boardgame.GameStateGenerator;
import com.boardgame.Move;
import com.boardgame.MoveGenerator;

public class MiniMaxAI {

    private int stateCount;

    

    /**
     * Finds the best move by performing a fixed-depth minimax search.
     * This method evaluates all possible moves up to the specified depth.
     *
     * @param gameState The current state of the game.
     * @param depth The maximum depth to search.
     * @return The best move found within the given depth.
     */
    public Move findBestMoveFixedDepth(GameState gameState, int depth) {
        stateCount = 0; 

        Move bestMove = null;
        double bestValue = Double.NEGATIVE_INFINITY;
        

        List<Move> possibleMoves = MoveGenerator.getPossibleMoves(gameState);

        for (Move move : possibleMoves) {
            GameState clonedState = GameStateGenerator.cloneGameState(gameState);
            clonedState.applyMove(move);

            double moveValue = minimax(clonedState, depth - 1, false, Long.MAX_VALUE);

            if (moveValue > bestValue) {
                bestValue = moveValue;
                bestMove = move;
            }
        }
        return bestMove;
    }

    /**
     * Finds the best move using iterative deepening with a time limit.
     * This method starts with a shallow search and increases the depth
     * until the time limit is reached.
     *
     * @param gameState The current state of the game.
     * @param timeLimitMillis The maximum time allowed for the search, in milliseconds.
     * @return The best move found within the time limit.
     */
    public Move findBestMoveIterative(GameState gameState, long timeLimitMillis) {
        stateCount = 0; 
        long startTime = System.nanoTime(); 
        long timeLimitNanos = timeLimitMillis * 1_000_000L;
        long endTime = startTime + timeLimitNanos;

        Move bestMove = null;
        int depth = 1;


        // Iterative deepening search
        while (System.nanoTime() < endTime) {
            Move currentBestMove = null;
            double bestValue = Double.NEGATIVE_INFINITY;

            List<Move> possibleMoves = MoveGenerator.getPossibleMoves(gameState);

            for (Move move : possibleMoves) {
                GameState clonedState = GameStateGenerator.cloneGameState(gameState);
                clonedState.applyMove(move);

                double moveValue = minimax(clonedState, depth - 1, false, endTime);

                if (moveValue > bestValue) {
                    bestValue = moveValue;
                    currentBestMove = move;
                }
            }

            if (System.nanoTime() < endTime) {
                bestMove = currentBestMove;
            }

            depth++; 
        }
        return bestMove;
    }

    private double minimax(GameState gameState, int depth, boolean isMaximizingPlayer, long endTime) {
        stateCount++;


        if (gameState.isGameOver()) {
            // consider the depth to prioritize faster wins
            double score = EvaluateGameState.evaluate(gameState) - depth;
            double finalScore = isMaximizingPlayer ? score : -score;
            return finalScore;
        }

        if (depth == 0 || System.nanoTime() >= endTime) {
            double score = EvaluateGameState.evaluate(gameState);
            double finalScore = isMaximizingPlayer ? score : -score;
            return finalScore;
        }

        List<Move> possibleMoves = MoveGenerator.getPossibleMoves(gameState);

        if (isMaximizingPlayer) {
            double maxEval = Double.NEGATIVE_INFINITY;
            for (Move move : possibleMoves) {
                GameState clonedState = GameStateGenerator.cloneGameState(gameState);
                clonedState.applyMove(move);

                double eval = minimax(clonedState, depth - 1, false, endTime);
                maxEval = Math.max(maxEval, eval);
            }

            return maxEval;
        } else {
            double minEval = Double.POSITIVE_INFINITY;
            for (Move move : possibleMoves) {
                GameState clonedState = GameStateGenerator.cloneGameState(gameState);
                clonedState.applyMove(move);


                double eval = minimax(clonedState, depth - 1, true, endTime);
                minEval = Math.min(minEval, eval);
            }
            return minEval;
        }
    }

    public int getStateCount(){
        return this.stateCount;
    }
}
