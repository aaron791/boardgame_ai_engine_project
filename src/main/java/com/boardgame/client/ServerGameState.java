package com.boardgame.client;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;


/**
 * Hält den letzten Spielzustand, wie ihn der Server sendet:
 * {
 *   "board": "...",
 *   "turn": "r",
 *   "bothConnected": false,
 *   "time": 120000,
 *   "end": false
 * }
 */
public class ServerGameState {
    private static final Gson GSON = new Gson();

    /** 7x7-FEN-String mit Position aller Figuren */
    private String board;
    /** 'r' oder 'b' */
    private char turn;
    /** beide Spieler verbunden? */
    private boolean bothConnected;
    /** verbleibende Zeit in ms */
    private long time;
    /** Spiel beendet? */
    private boolean end;

    /** Interner Puffer für rohe JSON-Daten */
    private final StringBuilder buffer = new StringBuilder();

    public String getBoard() { return board; }
    public char   getTurn()  { return turn; }
    public boolean isBothConnected() { return bothConnected; }
    public long   getTime()  { return time; }
    public boolean isEnd()   { return end; }


    /**
     * Fügt neue Bytes (als String) in den Puffer ein und
     * verarbeitet das erste vollständige JSON-Objekt daraus.
     * Unvollständige Reste bleiben im Puffer.
     *
     * @param chunk neu empfangene UTF-8-Zeichenfolge
     */
    public void updateFromChunk(String chunk) {
        buffer.append(chunk);

        int depth = 0;
        boolean inString = false;
        int objStart = -1;

        for (int i = 0; i < buffer.length(); i++) {
            char c = buffer.charAt(i);

            // String-Escape-Logik
            if (c == '"' && (i == 0 || buffer.charAt(i - 1) != '\\')) {
                inString = !inString;
            }
            if (inString) continue;

            // Depth-Zählung
            if (c == '{') {
                if (depth == 0) objStart = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && objStart >= 0) {
                    // komplettes JSON-Objekt von objStart..i
                    String jsonObj = buffer.substring(objStart, i + 1);
                    // Parse und state übernehmen
                    ServerGameState state = GSON.fromJson(jsonObj, ServerGameState.class);
                    this.copyFrom(state);
                    // Buffer zurücksetzen: den Teil bis i+1 entfernen
                    buffer.delete(0, i + 1);
                    // Fertig, nur ein Objekt pro Aufruf
                    break;
                }
            }
        }
}

    /** Für Gson: exakte Feldnamen mappen */
    private static class JsonFields {
        @SerializedName("board")         String board;
        @SerializedName("turn")          char   turn;
        @SerializedName("bothConnected") boolean bothConnected;
        @SerializedName("time")          long   time;
        @SerializedName("end")           boolean end;
    }

    /** Kopiert Felder von einem frisch geparsten Objekt in dieses */
    private void copyFrom(ServerGameState other) {
        this.board = other.board;
        this.turn  = other.turn;
        this.bothConnected = other.bothConnected;
        this.time  = other.time;
        this.end   = other.end;
    }

    @Override
    public String toString() {
        return "ServerGameState{" +
                "board='" + board + '\'' +
                ", turn=" + turn +
                ", bothConnected=" + bothConnected +
                ", time=" + time +
                ", end=" + end +
                '}';
    }
    
}
