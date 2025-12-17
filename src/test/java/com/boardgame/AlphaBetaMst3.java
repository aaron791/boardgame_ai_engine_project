package com.boardgame;

import org.junit.jupiter.api.Test;
import com.boardgame.GameState;
import com.boardgame.GameStateGenerator;
import com.boardgame.Move;
import com.boardgame.ai.AlphaBetaAI;
import com.boardgame.ai.EvaluateGameState;

import java.util.HashMap;
import java.util.Map;


public class AlphaBetaMst3 {

    @Test
    public void testIterativeDeepeningAndEvaluation() {
        String[] fens = {
            "r1r11RG1r1r1/2r11r12/3r13/7/3b13/2b11b12/b1b11BG1b1b1 r", // early game
            "3RG3/7/2b24/7/3r23/5b11/1r3b1b1BG2 r",            // mid game
            "3RG3/7/4b22/7/3r21r21/5BGb1/7 b"                  // end game
        };
        String[] names = {"Early Game", "Mid Game", "End Game"};

        long timeLimitMs = 2000; // 2 Sekunden pro Stellung

        for (int i = 0; i < fens.length; i++) {
            GameState state = GameStateGenerator.fromFen(fens[i], 0);
            AlphaBetaAI ai = new AlphaBetaAI();

            // Iterative Deepening
            long start = System.nanoTime();
            Move bestMove = ai.findBestMoveIterative(state, timeLimitMs);
            long end = System.nanoTime();

            double durationMs = (end - start) / 1_000_000.0;
            int visited = ai.getStateCount();
            int reachedDepth = ai.getReachedDepth();

            // Bewertungsfunktion 10.000x ausführen
            long evalStart = System.nanoTime();
            for (int j = 0; j < 10_000; j++) {
                EvaluateGameState.evaluate(state);
            }
            long evalEnd = System.nanoTime();
            double evalDurationMs = (evalEnd - evalStart) / 1_000_000.0;
            double avgEvalTime = evalDurationMs / 10000.0;

            System.out.println("==== " + names[i] + " ====");
            System.out.println("Best Move: " + bestMove);
            System.out.println("Visited States: " + visited);
            System.out.println("Reached Depth: " + reachedDepth);
            System.out.printf("Time: %.2f ms\n", durationMs);
            System.out.printf("Eval Time: %.2f ms\n", evalDurationMs);
            System.out.printf("Eval Time per call: %.5f ms\n", avgEvalTime);
            System.out.println();
        }
    }
}