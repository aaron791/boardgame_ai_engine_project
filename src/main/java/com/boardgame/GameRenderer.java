package com.boardgame;

public class GameRenderer {

    public static void renderBoard(GameState gameState) {
        System.out.println("");
        
        // Anzeigen des aktuellen Spielers
        String currentPlayer = (gameState.getCurrentPlayer() == GameState.Player.RED) ? "RED" : "BLUE";
        System.out.println("******* " + currentPlayer + " IS UP NEXT! ********\n");
        // Initialisiere das Spielfeld mit leerem Platz
        String[][] board = new String[7][7];
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 7; j++) {
                board[i][j] = "  "; // Leere Felder
            }
        }

        // Red Guard
        long redGuard = gameState.getRedGuard();
        if (redGuard != 0) {
            int square = Long.numberOfTrailingZeros(redGuard);
            int rank = square / 7;
            int file = 6 - (square % 7); // Spiegelung, File A ist ganz rechts
            board[rank][file] = "RG";
        }

        // Blue Guard
        long blueGuard = gameState.getBlueGuard();
        if (blueGuard != 0) {
            int square = Long.numberOfTrailingZeros(blueGuard);
            int rank = square / 7;
            int file = 6 - (square % 7); // Spiegelung, File A ist ganz rechts
            board[rank][file] = "BG";
        }

        // Red Towers
        long[] redTowers = gameState.getRedTowers();
        for (int h = 0; h < 7; h++) {
            long bitboard = redTowers[h];
            while (bitboard != 0) {
                int square = Long.numberOfTrailingZeros(bitboard);
                int rank = square / 7;
                int file = 6 - (square % 7); // Spiegelung, File A ist ganz rechts
                board[rank][file] = "R" + (h + 1);
                bitboard &= bitboard - 1;
            }
        }

        // Blue Towers
        long[] blueTowers = gameState.getBlueTowers();
        for (int h = 0; h < 7; h++) {
            long bitboard = blueTowers[h];
            while (bitboard != 0) {
                int square = Long.numberOfTrailingZeros(bitboard);
                int rank = square / 7;
                int file = 6 - (square % 7); // Spiegelung, File A ist ganz rechts
                board[rank][file] = "B" + (h + 1);
                bitboard &= bitboard - 1;
            }
        }

        // Ausgabe des Boards von unten nach oben (Rank 1 unten, Rank 7 oben)
        for (int rank = 6; rank >= 0; rank--) {
            System.out.print("(" + (rank + 1) + ") ");
            for (int file = 0; file < 7; file++) {
                System.out.print("[" + board[rank][file] + "]");
            }
            System.out.println();
        }

        // Spaltenbeschriftung
        System.out.println("     (A) (B) (C) (D) (E) (F) (G)");
        System.out.println("");
        System.out.println("");
    }

    public static void renderBitboards(GameState gameState) {
        System.out.println("Rendering game state...");
        
        // Red Guard
        System.out.println("Red Guard:");
        printBitboard(gameState.getRedGuard());
        
        // Blue Guard
        System.out.println("Blue Guard:");
        printBitboard(gameState.getBlueGuard());
        
        // Red Towers
        long[] redTowers = gameState.getRedTowers();
        for (int i = 0; i < redTowers.length; i++) {
            System.out.println("Red Tower " + (i + 1) + ":");
            printBitboard(redTowers[i]);
        }
        
        // Blue Towers
        long[] blueTowers = gameState.getBlueTowers();
        for (int i = 0; i < blueTowers.length; i++) {
            System.out.println("Blue Tower " + (i + 1) + ":");
            printBitboard(blueTowers[i]);
        }
    }
    
    public static void printBitboard(long bitboard) {
        System.out.println("");
        // Konvertiere den Wert in eine Binärdarstellung
        String binaryString = Long.toBinaryString(bitboard);
    
        // Fülle mit führenden Nullen auf, falls die Länge kleiner als 49 ist
        binaryString = String.format("%49s", binaryString).replace(' ', '0');
    
        // Schneide die Darstellung auf die ersten 49 Bits ab
        binaryString = binaryString.substring(binaryString.length() - 49);
    
        // Gib die Binärdarstellung in 7er-Gruppen aus
        for (int i = 0; i < 49; i += 7) {
            System.out.println(binaryString.substring(i, i + 7));
        }
        System.out.println("");
    }

}
