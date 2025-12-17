package com.boardgame;

import java.util.Random;
import java.util.HashMap;

public class TranspositionTable {
    static long[] redGuardZ = new long[49];
    static long[] blueGuardZ = new long[49];
    static long[][] redTowerZ = new long[7][49];
    static long[][] blueTowerZ = new long[7][49];
    public HashMap<Long, TTEntry> transpositionTable = new HashMap<>();
    
    /**
     * Statische Initialisierung der Zobrist-Hash-Werte.
     * Diese Werte werden zufällig generiert und dienen der eindeutigen Identifikation
     * von Spielzuständen basierend auf den Positionen der Figuren.
     */
    static {
        Random rnd = new Random();
        for (int i = 0; i < 49; i++) {
            redGuardZ[i]   = rnd.nextLong();
            blueGuardZ[i]  = rnd.nextLong();
            for (int h = 0; h < 7; h++) {
            redTowerZ[h][i]  = rnd.nextLong();
            blueTowerZ[h][i] = rnd.nextLong();
            }
        }
    }
    public static class TTEntry {
        public int depth;
        public double evaluation;
        public Bound bound;
         public Move bestMove;
        public enum Bound { EXACT, LOWER, UPPER }

        public TTEntry(int depth, double evaluation, Bound bound, Move bestMove) {
            this.depth = depth;
            this.evaluation = evaluation;
            this.bound = bound;
            this.bestMove = bestMove;
        }
    }

    /**
     * Berechnet den Zobrist-Hash-Schlüssel für den gegebenen Spielzustand.
     * Der Schlüssel wird basierend auf den Positionen der Türme und Wächter
     * im Spielzustand generiert.
     *
     * @param s Der aktuelle Spielzustand.
     * @return Der berechnete Zobrist-Hash-Schlüssel.
     */
    public static long calculateKey(GameState gameState) {
        long key = 0L;
        for (int pos = 0; pos < 49; pos++) {
            if (BitboardUtils.isBitSet(gameState.getRedGuard(), pos)) key = xorGuard(key, true, pos);
            if (BitboardUtils.isBitSet(gameState.getBlueGuard(), pos)) key = xorGuard(key, false, pos);
            for (int h = 0; h < 7; h++) {
                if (BitboardUtils.isBitSet(gameState.getRedTowers()[h], pos)) key = xorTower(key, true, h, pos);
                if (BitboardUtils.isBitSet(gameState.getBlueTowers()[h], pos)) key = xorTower(key, false, h, pos);
            }
        }
        return key;
    }
    
    /**
     * Aktualisiert den Zobrist-Hash-Schlüssel basierend auf der durchgeführten
     * Bewegung. Diese Methode passt den Schlüssel an, indem sie die entsprechenden
     * Türme und Wächter entfernt und hinzufügt, abhängig von der Art der Bewegung.
     *
     * @param oldKey Der vorherige Zobrist-Hash-Schlüssel.
     * @param m Die durchgeführte Bewegung.
     * @param before Der Spielzustand vor der Bewegung.
     * @return Der aktualisierte Zobrist-Hash-Schlüssel.
     */
    public static long updateKey(long oldKey, Move move, GameState before) {
        long key = oldKey;
        int from = move.getFromSquare();
        int to = move.getToSquare(); 
        int height = move.getMovedHeight();
        boolean redTurn = (before.getCurrentPlayer() == GameState.Player.RED);


        switch (move.getMoveType()) {
            case NORMAL:
                key = handleNormalMove(key, move, redTurn, from, to, height);
                break;

            case STACK:
                key = handleStackMove(key, move, redTurn, from, to, height, before);
                break;

            case CAPTURE:
                key = handleCaptureMove(key, move, redTurn, from, to, height, before);
                break;

            default:
                throw new IllegalStateException("Unknown moveType: " + move.getMoveType());
        }
        return key;
    }

    //////////////////////////////////////////////////////////////////////////
    ///////////////////////// Hilfsmethoden //////////////////////////////////
    //////////////////////////////////////////////////////////////////////////
    

    private static long xorGuard(long key, boolean redTurn, int pos) {
        return key ^ (redTurn ? redGuardZ[pos] : blueGuardZ[pos]);
    }

    private static long xorOpponentGuard(long key, boolean redTurn, int pos) {
        return key ^ (redTurn ? blueGuardZ[pos] : redGuardZ[pos]);
    }

    private static long xorTower(long key, boolean redTurn, int height, int pos) {
        return key ^ (redTurn ? redTowerZ[height][pos] : blueTowerZ[height][pos]);
    }

    private static long handleNormalMove(long key, Move m, boolean redTurn, int from, int to, int height) {
        int pieceType = m.getPieceType();
        if (pieceType == 0) {
            // Guard: entferne und füge neu
            key = xorGuard(key, redTurn, from);
            key = xorGuard(key, redTurn, to);
        }   
        // Falls der Turm höher ist als die bewegte Höhe        
        else if( height != pieceType) {
            // entferne gesamten Teilstapel von "from"
            key = xorTower(key, redTurn, pieceType - 1, from);
            key = xorTower(key, redTurn, pieceType - height - 1, from);
            key = xorTower(key, redTurn, height -1 , to);
        }
        // Sonst ist der Turm gleich hoch wie die bewegte Höhe
        else {
            key = xorTower(key, redTurn, height - 1, from);
            key = xorTower(key, redTurn,height - 1, to);
        }
        return key;
    }

    private static long handleStackMove(long key, Move m, boolean redTurn, int from, int to, int height, GameState before) {
        // Wenn der Turm höher ist als die bewegte Höhe
        int pieceType = m.getPieceType();
        if(height != pieceType) {
            // entferne gesamten Teilstapel von "from"
            key = xorTower(key, redTurn, pieceType - 1, from);
            //Füge den nicht bewegten Teilstapel wieder zu from hinzu
            key = xorTower(key, redTurn, pieceType - height - 1, from);
        }

        // Sonst ist der Turm gleich hoch wie die bewegte Höhe
        else {
        // entferne gesamten Teilstapel von "from"
            key = xorTower(key, redTurn, height - 1, from);
        }

        int to_square_height = before.findBitboard(to);
        // entferne den Turm auf der Zielposition
        key = xorTower(key, redTurn, to_square_height - 1, to);
        // füge Turm mit neuer höhe auf der Zielposition hinzu
        key = xorTower(key, redTurn, height + to_square_height - 1, to);
        return key;
    }

    private static long handleCaptureMove(long key, Move m, boolean redTurn, int from, int to, int height, GameState before) {
        // Wenn Guard captured
        int to_square_figure = before.findBitboard(to);
        int pieceType = m.getPieceType();
        if (pieceType == 0) {
            // entferne Guard von "from" und füge neu zu "to" hin
            key = xorGuard(key, redTurn, from);
            key = xorGuard(key, redTurn, to);                    
            // Wenn gegnerischer Guard geschlagen wird
            
            if (to_square_figure == 0) {
                key = xorOpponentGuard(key, redTurn, to);
            }
            else{
                key = xorTower(key, redTurn, to_square_figure - 1, to);
            }
        }
                 
        else {
            // Falls der Turm höher ist als die bewegte Höhe
            if( height != pieceType) {
                // entferne gesamten Teilstapel von "from"
                key = xorTower(key, redTurn, pieceType - 1, from);
                key = xorTower(key, redTurn, pieceType - height - 1, from);
                
            }

            //Sonst ist der Turm gleich hoch wie die bewegte Höhe
            else {
                // entferne gesamten Teilstapel von "from"
                key = xorTower(key, redTurn, height - 1, from);
                
            }

            //entferne gegnerischen Guard auf der Zielposition
            if (to_square_figure == 0) {
                key = xorGuard(key, redTurn, to);
            } 

            //entferne gegnerischen Turm auf der Zielposition
            else {
                key = xorTower(key, redTurn, to_square_figure - 1, to);
            }

            // füge Turm auf der Zielposition hinzu
            key = xorTower(key, redTurn, height - 1, to);
        }
        return key;
    }


    //////////////////////////////////////////////////////////////////////////
    //////////////////////// Getter und Setter ///////////////////////////////
    //////////////////////////////////////////////////////////////////////////
    
    public TTEntry getTranspositionTEntry(long key) {
        return transpositionTable.get(key);
    }

    public void setTranspositionTTEntry(long key, int depth, double evaluation, TTEntry.Bound bound, Move bestMove) {
        TTEntry existing = transpositionTable.get(key);
        if (existing == null || depth >= existing.depth) {
            transpositionTable.put(key, new TTEntry(depth, evaluation, bound, bestMove));
        }
    }

}
