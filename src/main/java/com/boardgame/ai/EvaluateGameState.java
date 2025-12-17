package com.boardgame.ai;

import com.boardgame.GameState;
import com.boardgame.GameState.Player;

public class EvaluateGameState {

    private static final double OFFENSE_BONUS        = 10.0;
    private static final double DEFENSE_BONUS        = 7.0;
    private static final double KILLER_BONUS         = 3.0; 
    private static final double LONG_EDGE_BONUS       = 5.0;
    private static final double SHORT_MIDDLE_BONUS    = 8.0;
    private static final int    FORWARD_TURNING_POINT = 5;
    private static final double FORWARD_DECREASE       = 0.2;

    private static final int    TOWERS_TO_MYGUARD      = 3;
    private static final int    TOWERS_TO_HISGUARD     = 2;
    private static final int    DEATH_AURA           = 5;


    private static final double[] HEIGHT_WEIGHTS = {
        100.0,   // Höhe 1 
        220.0,   // Höhe 2  
        320.0,   // Höhe 3  
        420.0,   // Höhe 4 
        500.0,   // Höhe 5 
        600.0,   // Höhe 6 
        700.0    // Höhe 7 
    };
    
    private static final double[] FORWARD_BONUS_RED = {
        4,5,6,7,6,5,4,
        5,6,7,7,7,7,5,
        4,5,5,5,5,5,4,
        3,4,4,4,4,4,3,
        2,3,3,3,3,3,2,
        1,2,2,2,2,2,1,
        0,1,1,1,1,1,0
    };

    private static final double[] FORWARD_BONUS_BLUE = {
        0,1,1,1,1,1,0,
        1,2,2,2,2,2,1,
        2,3,3,3,3,3,2,
        3,4,4,4,4,4,3,
        4,5,5,5,5,5,4,
        5,6,7,7,7,7,5,
        4,5,6,7,6,5,4
    };

    private static final double[] GUARD_SPOT_BONUS_RED = {
        2,6,7,10000,7,6,2,
        2,4,5,7,5,4,2,
        2,4,4,6,4,4,2,
        2,3,3,3,3,3,2,
        2,4,2,2,2,4,2,
        2,1,1,1,1,1,2,
        0,0,0,0,0,0,0
    };

    private static final double[] GUARD_SPOT_BONUS_BLUE = {
        0,0,0,0,0,0,0,
        2,1,1,1,1,1,2,
        2,4,2,2,2,4,2,
        2,3,3,3,3,3,2,
        2,4,4,6,4,4,2,
        2,4,5,7,5,4,2,
        2,6,7,10000,7,6,2
    };

    public static double evaluate(GameState state) {

        GameState.Player me = state.getCurrentPlayer();
        GameState.Player opp = (me == GameState.Player.RED)
                            ? GameState.Player.BLUE
                            : GameState.Player.RED;

        if (state.isGameOver()) {
            GameState.Player winner = state.getWinner();  
            if (winner == null)      return 0.0;           // unentschieden
            return (winner == me) ?  10000.0                 // ich habe gewonnen
                                : -10000.0;                // ich habe verloren
        }

        double myScore  = evaluateScore(state, me);
        double oppScore = evaluateScore(state, opp);

        return myScore - oppScore;
    }

    // Den Wert eines Spielstands für einen Bestimmten Spieler --------------
    private static double evaluateScore(GameState state, GameState.Player player) {
        double score = 0; 
        score += materialScore(state,player);
        score += getTowerForwardBonus(state, player);
        score += getGuardSpotBonus(state, player);
        score += getOffenseBonus(state, player);
        score += getDefenseBonus(state, player);
        score += getLongEdgeBonus(state, player);
        score += getShortMiddleBonus(state, player);   
        score += getKillerBonus(state, player); 
        return score;
    }

    
    private static double materialScore(GameState state, GameState.Player player) {    
        long[] towers = (player == GameState.Player.RED)
                      ? state.getRedTowers()
                      : state.getBlueTowers();
    
        double bonus = 0;                      
    
        for (int h = 0; h < towers.length; h++) {
            int count = Long.bitCount(towers[h]);
            bonus += count * HEIGHT_WEIGHTS[h];
        }
        return bonus;
    }

    private static double getTowerForwardBonus(GameState state, GameState.Player player) {
        int totalPlies = state.getMoveCount();  
        Player current = state.getCurrentPlayer();          // Startend
        Player startingPlayer = (totalPlies % 2 == 0)
                             ? current
                             : (current == Player.RED ? Player.BLUE : Player.RED);

        // Bestimme den Spielzug aus den Movecount
        int turns = (player == startingPlayer)
                ? ((state.getMoveCount() + 1) / 2)
                : (state.getMoveCount() / 2);

        long[] towers = (player == GameState.Player.RED)
                    ? state.getRedTowers()
                    : state.getBlueTowers();
                    
        double[] mask = (player == GameState.Player.RED)
                    ? FORWARD_BONUS_RED
                    : FORWARD_BONUS_BLUE;

        double bonus = 0.0;
        if (turns <= FORWARD_TURNING_POINT) {
            // Der TurningPoint ist noch nicht ereicht
            for (int i = 0; i < towers.length; i++) {
                long bits = towers[i];
                while (bits != 0) {
                    int sq = Long.numberOfTrailingZeros(bits);
                    bonus += mask[sq];
                    bits &= bits - 1;
                }
            }
        } else {
            // Ab TurningPoint Mask Boni mit Abzug
            for (int i = 0; i < towers.length; i++) {
                long bits = towers[i];
                while (bits != 0) {
                    int sq = Long.numberOfTrailingZeros(bits);
                    bonus += mask[sq] - turns * FORWARD_DECREASE;
                    bits &= bits - 1;
                }
            }
        }
        return bonus;
    }

    private static double getGuardSpotBonus(GameState state, GameState.Player player) {
        long guardBb = (player == GameState.Player.RED)
                     ? state.getRedGuard()
                     : state.getBlueGuard();
        
        int square = Long.numberOfTrailingZeros(guardBb);
        return (player == GameState.Player.RED)
             ? GUARD_SPOT_BONUS_RED[square]
             : GUARD_SPOT_BONUS_BLUE[square];
    }

    // Bonus für Türme die in der gleichen Reihe oder Spalte wie der gegnerische Guard 
    private static double getOffenseBonus(GameState state, Player player) {
        long[] towers = (player == Player.RED) ? state.getRedTowers() : state.getBlueTowers();
        long oppGuard   = (player == Player.RED) ? state.getBlueGuard() : state.getRedGuard();
        int  guardSq    = Long.numberOfTrailingZeros(oppGuard);
        int  guardRow   = guardSq / 7;
        int  guardCol   = guardSq % 7;
        int  radius     = DEATH_AURA / 2; 
        double bonus    = 0;
        int    count    = 0;
        for (int h = 0; h < towers.length && count < TOWERS_TO_HISGUARD; h++) {
            long bits = towers[h];
            while (bits != 0 && count < TOWERS_TO_HISGUARD) {
                int sq  = Long.numberOfTrailingZeros(bits);
                int row = sq / 7;
                int col = sq % 7;
                // Nur im 5×5-Bereich um den Guard (±2 Zeilen/Spalten) und in gleicher Reihe/Spalte
                if ((row == guardRow || col == guardCol)
                    && Math.abs(row - guardRow) <= radius
                    && Math.abs(col - guardCol) <= radius) {
                    bonus += OFFENSE_BONUS;
                    count++;
                }
                bits &= bits - 1;
            }
        }
        return bonus;
    }



    //Bonus für Türme in der Nähe des eigenen guards
    private static double getDefenseBonus(GameState state, Player player) {
        // Bonus für eigene Türme im 3x3 um eigenen Guard, maximal TOWERS_TO_MYGUARD
        long[] towers = (player == Player.RED) ? state.getRedTowers() : state.getBlueTowers();
        long myGuard = (player == Player.RED) ? state.getRedGuard() : state.getBlueGuard();
        int guardSq = Long.numberOfTrailingZeros(myGuard);
        int guardRow = guardSq / 7;
        int guardCol = guardSq % 7;
        int count = 0;
        double bonus = 0;
        for (int h = 0; h < towers.length && count < TOWERS_TO_MYGUARD; h++) {
            long bits = towers[h];
            while (bits != 0 && count < TOWERS_TO_MYGUARD) {
                int sq = Long.numberOfTrailingZeros(bits);
                int row = sq / 7;
                int col = sq % 7;
                if (Math.abs(row - guardRow) <= 1 && Math.abs(col - guardCol) <= 1) {
                    bonus += DEFENSE_BONUS; 
                    count++;
                }
                bits &= bits - 1;
            }
        }
        return bonus;
    }

    // Bonus für lange türme  an den Rändern
    private static double getLongEdgeBonus(GameState state, Player player) {
        long[] towers = (player == Player.RED) ? state.getRedTowers() : state.getBlueTowers();
        double bonus = 0.0;
        for (int h = 5; h < towers.length; h++) {
            long bits = towers[h];
            while (bits != 0) {
                int sq = Long.numberOfTrailingZeros(bits);
                int col = sq % 7;
                if (col == 0 || col == 6) {
                    bonus += LONG_EDGE_BONUS;
                }
                bits &= bits - 1;
            }
        }
        return bonus;
    }

    //Bonus für kurze Türme (2er, 3er) in der Mitte    
    private static double getShortMiddleBonus(GameState state, Player player) {
        long[] towers = (player == Player.RED) ? state.getRedTowers() : state.getBlueTowers();
        double bonus = 0.0;
        for (int h = 1; h <= 2; h++) {
            long bits = towers[h];
            while (bits != 0) {
                int sq = Long.numberOfTrailingZeros(bits);
                int row = sq / 7;
                int col = sq % 7;
                if (row >= 2 && row <= 4 && col >= 2 && col <= 4) {
                    bonus += SHORT_MIDDLE_BONUS;
                }
                bits &= bits - 1;
            }
        }
        return bonus;
    }

    private static double getKillerBonus(GameState state, Player player) {
        long[] towers = (player == Player.RED) ? state.getRedTowers() : state.getBlueTowers();
        long  oppGuard = (player == Player.RED) ? state.getBlueGuard() : state.getRedGuard();
        int   guardSq  = Long.numberOfTrailingZeros(oppGuard);
        int   gRow     = guardSq / 7;
        int   gCol     = guardSq % 7;
        double bonus   = 0.0;
        for (int h = 0; h < towers.length; h++) {
            long bits = towers[h];
            while (bits != 0) {
                int sq  = Long.numberOfTrailingZeros(bits);
                int row = sq / 7;
                int col = sq % 7;
                int dRow = Math.abs(row - gRow);
                int dCol = Math.abs(col - gCol);
                // 3×3-Feld für 1er-Türme
                if (h == 0 && dRow <= 1 && dCol <= 1) {
                    bonus += KILLER_BONUS;
                }
                // 5×5-Ring für 2er-Türme
                else if (h == 1 && dRow <= 2 && dCol <= 2 && (dRow > 1 || dCol > 1)) {
                    bonus += KILLER_BONUS;
                }
                // 7×7-Ring für 3er-Türme
                else if (h == 2 && dRow <= 3 && dCol <= 3 && (dRow > 2 || dCol > 2)) {
                    bonus += KILLER_BONUS;
                }
                bits &= bits - 1;
            }
        }
        return bonus;
    }
}