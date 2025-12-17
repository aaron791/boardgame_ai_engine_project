package com.boardgame.client;

import com.boardgame.GameState;
import com.boardgame.GameStateGenerator;
import com.boardgame.ai.*;
import com.boardgame.Move;
import com.boardgame.TimeManagement;

import com.google.gson.Gson;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class GameClient {

    private static final Gson gson = new Gson();
    private static final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private static ServerGameState state = new ServerGameState();

    public static void main(String[] args) {
        // Überprüfen, ob genau zwei Argumente übergeben wurden
        if (args.length != 2) {
            System.out.println("Verwendung: java GameClient <host> <port>");
            System.out.println("Beispiel: java GameClient localhost 5555");
            return; // Beenden, wenn die Argumente nicht korrekt sind
        }

        // Host und Port aus den Argumenten lesen
        String host = args[0];
        int port;

        try {
            port = Integer.parseInt(args[1]); // Port in eine Zahl umwandeln
        } catch (NumberFormatException e) {
            System.err.println("Ungültiger Port: " + args[1]);
            return; // Beenden, wenn der Port kein gültiger Integer ist
        }

        try {
            playGame(host, port);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void playGame(String host, int port) throws Exception {
        try (
            Socket socket = new Socket(host, port);
            InputStream inRaw = socket.getInputStream();
            OutputStream outRaw = socket.getOutputStream()
        ) {
            int pid = inRaw.read();
            int player = pid - '0';

            char playerColor = (player == 0) ? 'r' : 'b';
            System.out.println("You are player " + playerColor);

            int roundCount = 0;

            boolean hasMoved = false;

            while (true) {
                // Thread.sleep(500);
                ServerGameState serverGameState = fetchGameState(inRaw, outRaw);

                if (serverGameState == null || serverGameState.isEnd()) {
                    System.out.println("Game over.");
                    break;
                }

                if (!serverGameState.isBothConnected() || serverGameState.getTurn() != playerColor) {
                    hasMoved = false;
                    continue;
                }

                if (hasMoved) {
                    continue;
                }

                long remainingTimeMs = serverGameState.getTime();
                long moveTimeMs = TimeManagement.calculateTimeForMove(remainingTimeMs, roundCount);

                // calculate move count
                int moveCount = 2 * roundCount;
                if (playerColor == 'b') {
                    moveCount++; 
                } else {
                    moveCount = 2 * roundCount + 1;
                }

                GameState currState = GameStateGenerator.fromFen(serverGameState.getBoard(), moveCount);

                AlphaBetaAI ai = new AlphaBetaAI();
                System.out.println("Calculating best move...");
                Move move = ai.findBestMoveIterative(currState, moveTimeMs);
                System.out.println("Best move: " + move);
                System.out.println(moveTimeMs + "ms remaining for this move.");
                System.out.println(remainingTimeMs + "ms remaining in total.");

                String moveString = gson.toJson(move.toString());
                outRaw.write(moveString.getBytes(StandardCharsets.UTF_8));
                outRaw.flush();

                hasMoved = true;
                roundCount++;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static ServerGameState fetchGameState(InputStream inRaw, OutputStream outRaw) throws IOException {
        String request = gson.toJson("get");
        outRaw.write(request.getBytes(StandardCharsets.UTF_8));
        outRaw.flush();

        byte[] chunk = new byte[1024];
        int bytesRead = inRaw.read(chunk);
        if (bytesRead == -1) return null;

        buffer.write(chunk, 0, bytesRead);
        String message = buffer.toString(StandardCharsets.UTF_8);
        buffer.reset();

        state.updateFromChunk(message);

        return state;
    }

}