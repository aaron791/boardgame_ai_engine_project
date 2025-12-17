package com.boardgame.benchmark;

import org.junit.jupiter.api.Test;
import com.boardgame.GameState;
import com.boardgame.GameStateGenerator;
import com.boardgame.Move;
import com.boardgame.ai.AlphaBetaAI;

import java.util.HashMap;
import java.util.Map;

public class AlphaBetaBenchmarkTest {

    private static final int maxDepth = 6;

    @Test
    public void benchmarkAlphaBetaAllTests() {
        // Gruppen und zugehörige Stellungen
        Map<String, GameState[]> groups = new HashMap<>();
        groups.put("Gruppe U", new GameState[]{
            GameStateGenerator.fromFen("b36/3b12r3/7/7/1r2RG4/2BG4/6r1 b", 0),
            GameStateGenerator.fromFen("7/6r3/1RG5/3b43/1r25/7/2BG3r1 r", 0)
        });
        groups.put("Gruppe N", new GameState[]{
            GameStateGenerator.fromFen("3RG1r11/3r33/r36/7/b32b33/7/3BG2b1 b", 0),
            GameStateGenerator.fromFen("6r1/3BG3/1r15/5RG1/1b25/7/7 b", 0)
        });
        groups.put("Gruppe C", new GameState[]{
            GameStateGenerator.fromFen("3RG1r11/3r33/r23r12/7/b32b33/7/3BG2b1 b", 0),
            GameStateGenerator.fromFen("7/3RG3/7/3r23/3b13/3BG3/7 r", 0)
        });
        groups.put("Gruppe J", new GameState[]{
            GameStateGenerator.fromFen("r14r21/1r1r1RG3/4r12/7/2b1r1b12/1b22b22/3BG3 r", 0),
            GameStateGenerator.fromFen("7/7/7/2r34/1RG5/2b24/1b1BG4 b", 0)
        });
        groups.put("Gruppe AI", new GameState[]{
            GameStateGenerator.fromFen("RG6/3b3r32/3r21b21/7/4r22/7/6BG r", 0),
            GameStateGenerator.fromFen("2RG2b41/7/7/3r41r3b3/7/7/3BG3 b", 0)
        });
        groups.put("Gruppe AM", new GameState[]{
            GameStateGenerator.fromFen("RGBG5/7/7/7/7/7/7 r", 0),
            GameStateGenerator.fromFen("RGr2b24/r2b35/b21BG4/7/7/7/7 r", 0)
        });
        groups.put("Gruppe L", new GameState[]{
            GameStateGenerator.fromFen("r1r11RG1r1r1/2r14/4r22/7/3b23/2b14/b1b11BG1b1b1 b", 0),
            GameStateGenerator.fromFen("7/r1r15/2BG4/7/6RG/7/7 b", 0)
        });
        groups.put("Gruppe V", new GameState[]{
            GameStateGenerator.fromFen("3RG3/2r14/b2r11b22r2/1r15/7/2b14/3BG2b2 b", 0),
            GameStateGenerator.fromFen("7/3RG3/7/3r23/7/3BG3/7 r", 0)
        });
        groups.put("Gruppe M", new GameState[]{
            GameStateGenerator.fromFen("3RG3/7/3r53/7/3b43/7/3BG3 b", 0),
            GameStateGenerator.fromFen("7/7/7/7/3b13/2b6RG3/3BGr72 r", 0)
        });
        groups.put("Gruppe K", new GameState[]{
            GameStateGenerator.fromFen("b3r25/r26/RG6/7/7/7/BG6 b", 0),
            GameStateGenerator.fromFen("RG6/7/3r13/2r1b2r12/3r13/7/6BG b", 0)
        });
        groups.put("Gruppe H", new GameState[]{
            GameStateGenerator.fromFen("7/1b21BG1r11/1b15/1r15/7/3RG3/7 r", 0),
            GameStateGenerator.fromFen("r1r11RG3/2r11r12/3r13/7/3r23/2b11b21b1/b1b11BG3 b", 0)
        });
        groups.put("Gruppe P", new GameState[]{
            GameStateGenerator.fromFen("3RG3/7/7/7/4b11b1/4r4r11/3BG1b11 b", 0),
            GameStateGenerator.fromFen("3RG3/1b32r22/7/1r24r1/7/2b14/4b2BG1 b", 0)
        });
        groups.put("Gruppe Q", new GameState[]{
            GameStateGenerator.fromFen("3RG3/2r11r12/1r21r11r21/7/3b33/2b11b12/1b21BG3 b", 0),
            GameStateGenerator.fromFen("3RG3/4r12/3r43/7/3b33/3b23/3BG3 r", 0)
        });
        groups.put("Gruppe B1", new GameState[]{
            GameStateGenerator.fromFen("3RG1r1r1/2r11r12/7/7/3r23/2b21b12/b11BG2b1b1 b", 0),
            GameStateGenerator.fromFen("3RG1r21/2b21r12/3r13/7/7/4b12/b12BG1b1b1 r", 0)
        });
        groups.put("Gruppe B2", new GameState[]{
            GameStateGenerator.fromFen("3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r", 0),
            GameStateGenerator.fromFen("3RG3/7/3r73/7/3b73/7/3BG3 r", 0)
        });
        groups.put("Gruppe AF", new GameState[]{
            GameStateGenerator.fromFen("7/7/BG6/RG6/6r1/7/7 r", 0),
            GameStateGenerator.fromFen("3RG3/7/7/r16/r16/7/b42BG3 b", 0)
        });
        groups.put("Gruppe R", new GameState[]{
            GameStateGenerator.fromFen("3RG3/3r33/3b33/7/7/7/3BG3 r", 0),
            GameStateGenerator.fromFen("1RG1r23/7/7/7/4b42/7/5BG1 b", 0)
        });
        groups.put("Gruppe AL", new GameState[]{
            GameStateGenerator.fromFen("7/4RG2/3r23/1r35/3b53/3BG3/7 b", 0),
            GameStateGenerator.fromFen("3RG3/3r23/7/7/7/3b13/3BG3 r", 0)
        });
        groups.put("Gruppe AC", new GameState[]{
            GameStateGenerator.fromFen("r1r11RG1r1r1/3r33/3b23/7/7/4b12/b1b11BG1b1b1 r", 0),
            GameStateGenerator.fromFen("7/BG6/7/RG6/6r1/7/7 r", 0)
        });
        groups.put("Gruppe Z", new GameState[]{
            GameStateGenerator.fromFen("3RG3/7/7/7/7/3b53/3BG3 b", 0),
            GameStateGenerator.fromFen("3RG3/7/7/1b11b21r11/7/3BG3/7 b", 0)
        });
        groups.put("Gruppe O", new GameState[]{
            GameStateGenerator.fromFen("r1r11RG3/6r1/3r11r21/7/3b23/1b15/b12BG1b1b1 b", 0),
            GameStateGenerator.fromFen("3RG3/2b11b12/7/7/7/5b11/4BG2 r", 0)
        });
        groups.put("Gruppe AD", new GameState[]{
            GameStateGenerator.fromFen("3RG3/1r25/7/3r3b42/1b1BG4/4b12/7 r", 0),
            GameStateGenerator.fromFen("7/1b44b3/7/2BG4/3r13/2r1RG3/7 r", 0)
        });
        groups.put("Gruppe A", new GameState[]{
            GameStateGenerator.fromFen("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b", 0),
            GameStateGenerator.fromFen("1r1b3RGr12/3r13/3r13/7/3r21b21/3b13/3BG3 b", 0)
        });
        groups.put("Gruppe F", new GameState[]{
            GameStateGenerator.fromFen("2RG4/5b21/4r22/3r23/2BG2b21/1r25/r16 b", 0),
            GameStateGenerator.fromFen("7/7/7/1r21RG3/2r1r13/2BGb43/7 b", 0)
        });
        groups.put("Gruppe T", new GameState[]{
            GameStateGenerator.fromFen("7/5r11/2BGRG1b11/5r11/1b1b2r33/7/7 b", 0),
            GameStateGenerator.fromFen("BGRG5/1b3r34/2b1r1r12/7/7/7/7 r", 0)
        });
        groups.put("Gruppe E", new GameState[]{
            GameStateGenerator.fromFen("RG6/1b11BG3/b21r14/5r11/7/7/7 r", 0),
            GameStateGenerator.fromFen("1RG5/7/r22r22r2/7/b12b32b1/1b11BG3/7 b", 0)
        });
        groups.put("Gruppe S", new GameState[]{
            GameStateGenerator.fromFen("7/1BG5/7/3r73/7/5RG1/7 r", 0),
            GameStateGenerator.fromFen("7/1BG5/3b13/2b1r7b12/3b13/5RG1/7 r", 0)
        });
        groups.put("Gruppe X", new GameState[]{
            GameStateGenerator.fromFen("3RG3/2r1BG3/b2r11b22r2/1r15/7/2b14/6b2 b", 0),
            GameStateGenerator.fromFen("7/7/4b22/3b1RGb11/4BG2/7/r26 r", 0)
        });
        groups.put("Gruppe W", new GameState[]{
            GameStateGenerator.fromFen("3RG1r21/7/3r53/7/3b53/7/1b21BG3 r", 0),
            GameStateGenerator.fromFen("3RG1r21/7/3r22r3/7/3b53/7/1b21BG3 b", 0)
        });
        groups.put("Gruppe AB", new GameState[]{
            GameStateGenerator.fromFen("3RG3/r11r11r11r1/1r11r11r11/7/1b11b11b11/b11b11b11b1/3BG3 r", 0),
        });
        groups.put("Gruppe AJ", new GameState[]{
            GameStateGenerator.fromFen("7/r12RG2r1/7/3b33/7/2b24/3BG3 b", 0),
            GameStateGenerator.fromFen("3RG3/r14r11/2r34/7/7/2b12b11/1b11BG3 r", 0)
        });
        groups.put("Gruppe AA", new GameState[]{
            GameStateGenerator.fromFen("7/2r14/3b11RG1/3r13/7/2b11b12/3BG3 b", 0),
            GameStateGenerator.fromFen("7/7/3r1BG2/4r1RG1/7/7/7 r", 0)
        });
        groups.put("Gruppe B6", new GameState[]{
            GameStateGenerator.fromFen("3RG1r1r1/7/7/7/7/7/3BG1b1b1 r", 0),
            GameStateGenerator.fromFen("3RG3/3r13/7/7/7/3b13/3BG3 b", 0)
        });

        long totalBenchmarkTime = 0;
        int totalStates = 0;
        
        System.err.println();
        System.err.println("Benchmarking AlphaBetaAI:");

        for (Map.Entry<String, GameState[]> entry : groups.entrySet()) {
            String groupName = entry.getKey();
            GameState[] states = entry.getValue();

            for (int i = 0; i < states.length; i++) {
                totalBenchmarkTime += runAlphaBetaBenchmark(groupName + " - " + (i + 1), states[i]);
                totalStates++;
            }
        }

        double totalMs = totalBenchmarkTime / 1_000_000.0;
        double avgMsPerState = totalMs / totalStates;

        System.err.printf("Gesamtzeit für alle Benchmarks: %.2f ms%n", totalMs);
        System.err.printf("Durchschnittliche Zeit pro Stellung: %.2f ms%n\n", avgMsPerState);

    }

    private long runAlphaBetaBenchmark(String name, GameState state) {
        System.err.println("╔══════════════════════════════════════════════════════════════╗");
        System.err.printf("║ Gruppe: %-52s ║%n", name);
        System.err.println("╠═══════╦════════════╦══════════════════╦══════════════════════╣");
        System.err.println("║ Tiefe ║ Zeit (ms)  ║ Zustände besucht ║ Bester Zug           ║");
        System.err.println("╠═══════╬════════════╬══════════════════╬══════════════════════╣");

        long totalTime = 0;

        for (int depth = 1; depth <= maxDepth; depth++) {
            long startTime = System.nanoTime();
            AlphaBetaAI ai = new AlphaBetaAI();
            Move bestMove = ai.findBestMoveFixedDepth(state, depth);
            long endTime = System.nanoTime();

            double time = (endTime - startTime) / 1_000_000.0;
            int states = ai.getStateCount();

            String moveStr = bestMove != null ? bestMove.toString() : "kein Zug";

            System.err.printf("║ %-5d ║ %10.5f ║ %16d ║ %-20s ║%n", depth, time, states, moveStr);

            totalTime += (endTime - startTime);
        }

        System.err.println("╚═══════╩════════════╩══════════════════╩══════════════════════╝");
        System.err.println();

        return totalTime;
    }
}