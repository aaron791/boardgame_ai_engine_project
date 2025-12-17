package com.boardgame;

public class TimeManagement {

    private static final long LATENCY_PER_MOVE = 300; // Latenz pro Zug in Millisekunden
    private static final long MIN_PER_MOVE = 100;     // Minimale Zugzeit in Millisekunden
    private static final long MAX_PER_MOVE = 10_000;  // Maximale Zugzeit in Millisekunden

    private static final double BONUS_START = 1.4; // 40% mehr Zeit am ersten Zug
    private static final double BONUS_END = 0.4;   // 40% weniger Zeit am letzten Zug

    private static final int DEFAULT_TOTAL_ROUNDS = 100; // Standardanzahl der Runden

    /**
     * Berechnet die empfohlene Zeit für den nächsten Zug, inklusive Latenz und absteigender Gewichtung.
     *
     * @param remainingTimeMs Verbleibende Zeit in Millisekunden
     * @param totalRounds     Gesamtzahl der Runden (z. B. 100)
     * @param movesPlayed     Bereits gespielte Züge (z. B. 0 bei Spielbeginn)
     * @return Zugzeit inkl. Latenz
     */
    public static long calculateTimeForMove(long totalTimeMs, int roundCount) {
        return calculateTimeForMove(totalTimeMs, roundCount, DEFAULT_TOTAL_ROUNDS);
    }

    public static long calculateTimeForMove(long totalTimeMs, int roundCount, int totalRounds) {
        int remainingMoves = totalRounds - roundCount;
        if (remainingMoves <= 0) remainingMoves = 1;

        // Gesamtzeit minus gesamte Latenz
        long usableTimeMs = totalTimeMs - (totalRounds * LATENCY_PER_MOVE);
        if (usableTimeMs < 0) usableTimeMs = 0;

        double progress = roundCount / (double)(totalRounds - 1); // 0 bis 1 über die Züge

        // Linear von BONUS_START zu BONUS_END über den Fortschritt
        double factor = BONUS_START + (BONUS_END - BONUS_START) * progress;

        // Verteile usableTimeMs gleichmäßig auf alle Züge * Durchschnittszeit
        double avgMoveTime = usableTimeMs / (double) totalRounds;

        // Zugzeit ist Durchschnitt * Faktor, begrenzt auf min/max
        long moveTime = (long)(avgMoveTime * factor);
        moveTime = Math.max(MIN_PER_MOVE, Math.min(MAX_PER_MOVE, moveTime));

        return moveTime;
    }
}
