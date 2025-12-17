package com.boardgame;

public class GameStateGenerator {

    public static GameState cloneGameState(GameState original) {
        GameState cloned = new GameState();

        // Kopiere die Guards
        cloned.setRedGuard(original.getRedGuard());
        cloned.setBlueGuard(original.getBlueGuard());

        // Kopiere die Türme (Deep Copy der Arrays)
        cloned.setRedTowers(original.getRedTowers().clone());
        cloned.setBlueTowers(original.getBlueTowers().clone());

        // Kopiere den aktuellen Spieler
        cloned.setCurrentPlayer(original.getCurrentPlayer());

        // Kopiere die Zuganzahl
        cloned.setMoveCount(original.getMoveCount());

        // Kopiere ZobristKey
        cloned.setZobristKey(original.getZobristKey());

        return cloned;  
    }

    /**
     * Erstellt einen Standard GameState mit den Anfangspositionen der Türme und Guards.
     *
     * @return Ein GameState-Objekt mit den Standardpositionen.
     */
    public static GameState standard() {
        GameState gameState = new GameState();

        // Setze die Standardposition der Guards
        gameState.setRedGuard(0b0000000000000000001000000000000000000000000000000000000000000000L);
        gameState.setBlueGuard(0b0000000000000000000000000000000000000000000000000000000000001000L);

        // Setze die Standardposition der Türme
        long[] redTowers = new long[7];
        long[] blueTowers = new long[7];
        redTowers[0] = 0b0000000000000001100011001010000010000000000000000000000000000000L;
        blueTowers[0] = 0b0000000000000000000000000000000000000000000000100000101001100011L;

        gameState.setRedTowers(redTowers);
        gameState.setBlueTowers(blueTowers);

        gameState.setCurrentPlayer(GameState.Player.BLUE);
        
        gameState.setMoveCount(0);

        // ZobristKey setzen
        long key = TranspositionTable.calculateKey(gameState);
        gameState.setZobristKey(key);

        return gameState;
    }

    /**
     * Erstellt einen GameState aus einem FEN-String.
     *
     * @param fen Der FEN-String, der das Spielfeld und das Zugrecht beschreibt.
     * @return Ein GameState-Objekt mit den Positionen der Türme und Guards.
     * @throws IllegalArgumentException Wenn der FEN-String ungültig ist.
     */
    public static GameState fromFen(String fen, int moveCount) {
        GameState gameState = new GameState();
        String[] parts = fen.split(" ");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Ungültiger FEN-String: Es müssen genau das Spielfeld und das Zugrecht angegeben werden.");
        }

        String boardFen = parts[0];
        String turnFen = parts[1];

        parseBoard(boardFen, gameState);
        parseTurn(turnFen, gameState);
        gameState.setMoveCount(moveCount);

        // ZobristKey setzen
        long key = TranspositionTable.calculateKey(gameState);
        gameState.setZobristKey(key);

        return gameState;
    }

    private static void parseTurn(String turnFen, GameState gameState) {
        if (!turnFen.equals("b") && !turnFen.equals("r")) {
            throw new IllegalArgumentException("Ungültiger FEN-String: Das Zugrecht muss entweder 'b' (blau) oder 'r' (rot) sein.");
        }
        gameState.setCurrentPlayer(turnFen.equals("b") ? GameState.Player.BLUE : GameState.Player.RED);
    }

    private static void parseBoard(String boardFen, GameState gameState) {
        BoardParsingContext context = new BoardParsingContext();

        int currentCell = 48;  // Cells (48 bis 0)
        int currentRow = 0;    // Zeilen (0 bis 6)
        int currentColumn = 0; // Spalten (0 bis 6)

        for (int i = 0; i < boardFen.length(); i++) {
            // Überprüfe, ob die Position gültig ist
            if (currentCell < 0) {
                throw new IllegalArgumentException("Ungültige FEN-String: Mehr als 7x7 Zellen.");
            }
            
            char c = boardFen.charAt(i);
            switch (c) {
                case '/': // Neue Zeile
                    if (currentColumn != 7) {
                        throw new IllegalArgumentException("Ungültiger FEN-String: Eine Zeile hat nicht genau 7 Positionen.");
                    }
                    currentColumn = 0; // Zurücksetzen für die nächste Zeile
                    currentRow++;
                    break;

                case 'r': // Roter Turm
                case 'b': // Blauer Turm
                    i = processTower(c, boardFen, i, currentCell, context);
                    currentCell--;
                    currentColumn++;
                    break;

                case 'R': // Roter Guard
                case 'B': // Blauer Guard
                    i = processGuard(c, boardFen, i, currentCell, context);
                    currentCell--;
                    currentColumn++;
                    break;

                default: // Leere Felder (Zahlen)
                    if (!Character.isDigit(c)) {
                        throw new IllegalArgumentException("Ungültiges Zeichen im FEN-String: " + c);
                    }
                    // Überprüfen, ob nach der Zahl eine weitere Zahl kommt
                    if (i + 1 < boardFen.length() && Character.isDigit(boardFen.charAt(i + 1))) {
                        throw new IllegalArgumentException("Ungültiger FEN-String: Zwei aufeinanderfolgende Zahlen sind nicht erlaubt.");
                    }

                    int emptyCells = processEmptyCell(c);
                    currentCell -= emptyCells;
                    currentColumn += emptyCells;
                    break;
            }
        }

        // Überprüfe die letzte Zeile
        if (currentColumn != 7) {
            throw new IllegalArgumentException("Ungültiger FEN-String: Die letzte Zeile hat nicht genau 7 Positionen.");
        }
        currentRow++; // Zähle die letzte Zeile

        // Überprüfe die Anzahl der Zeilen
        if (currentRow != 7) {
            throw new IllegalArgumentException("Ungültiger FEN-String: Es gibt nicht genau 7 Zeilen.");
        }

        validateCounts(context);
        gameState.setRedGuard(context.redGuardBitboard);
        gameState.setBlueGuard(context.blueGuardBitboard);
        gameState.setRedTowers(context.redTowerBitboards);
        gameState.setBlueTowers(context.blueTowerBitboards);
    }

    private static int processTower(char player, String boardFen, int i, int currentCell, BoardParsingContext context) {
        if (i + 1 < boardFen.length() && Character.isDigit(boardFen.charAt(i + 1))) {
            int height = Character.getNumericValue(boardFen.charAt(++i));
            
            if (height < 1 || height > 7) {
                throw new IllegalArgumentException("Ungültiger FEN-String: Die Höhe eines Turms muss zwischen 1 und 7 liegen. Gefunden: " + height);
            }

            if (player == 'r') {
                context.redTowerBitboards[height - 1] = BitboardUtils.setBit(context.redTowerBitboards[height - 1], currentCell);
                context.totalRedTowers += height;
            } else if (player == 'b') {
                context.blueTowerBitboards[height - 1] = BitboardUtils.setBit(context.blueTowerBitboards[height - 1], currentCell);
                context.totalBlueTowers += height;
            }
        } else {
            throw new IllegalArgumentException("Ungültiger FEN-String: Nach '" + player + "' muss eine Zahl stehen.");
        }
        return i;
    }

    private static int processGuard(char player, String boardFen, int i, int currentCell, BoardParsingContext context) {
        if (i + 1 < boardFen.length() && boardFen.charAt(i + 1) == 'G') {
            if (player == 'R') {
                context.redGuardBitboard = BitboardUtils.setBit(context.redGuardBitboard, currentCell);
                context.totalRedGuards++;
            } else if (player == 'B') {
                context.blueGuardBitboard = BitboardUtils.setBit(context.blueGuardBitboard, currentCell);
                context.totalBlueGuards++;
            }
            i++; // Überspringe das 'G'
        } else {
            throw new IllegalArgumentException("Ungültiger FEN-String: Nach '" + player + "' muss ein 'G' stehen.");
        }
        return i;
    }

    private static int processEmptyCell(char c) {
        int emptyCells = Character.getNumericValue(c);
        return emptyCells;
    }

    private static void validateCounts(BoardParsingContext context) {
        if (context.totalRedTowers > 7) {
            throw new IllegalArgumentException("Ungültiger FEN-String: Zu viele rote Türme. Maximal 7 erlaubt.");
        }
        if (context.totalBlueTowers > 7) {
            throw new IllegalArgumentException("Ungültiger FEN-String: Zu viele blaue Türme. Maximal 7 erlaubt.");
        }
        if (context.totalRedGuards != 1) {
            throw new IllegalArgumentException("Ungültiger FEN-String: Es muss genau 1 roter Guard vorhanden sein.");
        }
        if (context.totalBlueGuards != 1) {
            throw new IllegalArgumentException("Ungültiger FEN-String: Es muss genau 1 blauer Guard vorhanden sein.");
        }
    }

    private static class BoardParsingContext {
        long redGuardBitboard = 0L;
        long blueGuardBitboard = 0L;
        long[] redTowerBitboards = new long[7];
        long[] blueTowerBitboards = new long[7];
        int totalRedTowers = 0;
        int totalBlueTowers = 0;
        int totalRedGuards = 0;
        int totalBlueGuards = 0;
    }
}