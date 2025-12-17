package com.boardgame;

import org.junit.jupiter.api.Test;

public class TimeManagementTest {

    private static final long LATENCY_PER_MOVE = 300;
    private static final long GAME_TIME_MS = 2 * 60 * 1000; // 2 Minuten = 120_000 ms
    private static final int MAX_ROUNDS = 100; 

    @Test
    public void test50Rounds() {
        int totalRounds = 50;
        System.out.println("=== Simulation: 50 Runden ===");
        simulateRounds(MAX_ROUNDS, totalRounds, GAME_TIME_MS);
        System.out.println();
    }

    @Test
    public void test100Rounds() {
        int totalRounds = 100;
        System.out.println("=== Simulation: 100 Runden ===");
        simulateRounds(MAX_ROUNDS, totalRounds, GAME_TIME_MS);
        System.out.println();   
    }

    @Test
    public void test150Rounds() {
        int totalRounds = 150;
        System.out.println("=== Simulation: 150 Runden ===");
        simulateRounds(MAX_ROUNDS, totalRounds, GAME_TIME_MS);
        System.out.println();
    }

    private void simulateRounds(int maxRounds, int totalRounds, long gameTime) {
        long remainingTimeMs = gameTime;
        long totalUsed = 0;

        for (int move = 0; move < totalRounds; move++) {
            long moveTime = TimeManagement.calculateTimeForMove(GAME_TIME_MS, move, maxRounds);
            System.out.printf("Zug %3d: %5d ms (verbleibend vor Zug: %6d ms)\n", move + 1, moveTime, remainingTimeMs);

            // Zeit abziehen: Zugzeit + Latenz
            totalUsed += moveTime;
            remainingTimeMs -= moveTime;
            remainingTimeMs -= LATENCY_PER_MOVE;
        }

        long totalLatency = totalRounds * LATENCY_PER_MOVE;
        long totalWithLatency = totalUsed + totalLatency;
        long diff = totalWithLatency - GAME_TIME_MS;

        System.out.println();
        System.out.println("Gesamt berechnete Zugzeit:           " + totalUsed + " ms");
        System.out.println("Gesamte Latenz:                      " + totalLatency + " ms");
        System.out.println("Gesamte Zeit inkl. Latenz:           " + totalWithLatency + " ms");
        System.out.println("Erwartete Gesamtspielzeit:           " + GAME_TIME_MS + " ms");
        System.out.println("Differenz zur geplanten Zeit:        " + diff + " ms");
        System.out.println("---------------------------------------------------------");
    }
}