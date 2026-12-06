
package com.ambatusong.server.network;

import com.ambatusong.server.database.AuthService;
import com.ambatusong.server.player.PlayerManager;
import com.ambatusong.server.player.PlayerSession;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket client;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    @Override
    public void run() {

        String clientAddress = client.getRemoteSocketAddress().toString();
        Integer authenticatedPlayerId = null;

        System.out.println("[TCP] Player connected: " + clientAddress);

        try (
            BufferedReader input = new BufferedReader(
                new InputStreamReader(client.getInputStream())
            );
            PrintWriter output = new PrintWriter(
                client.getOutputStream(), true
            )
        ) {

            output.println("WELCOME TO AMBATUSONG SERVER");

            String message;

            while ((message = input.readLine()) != null) {

                String[] parts = message.split("\\|", 3);

                switch (parts[0]) {

                    case "LOGIN":

                        if (authenticatedPlayerId != null) {
                            output.println("ALREADY_AUTHENTICATED");
                            break;
                        }

                        if (parts.length != 3) {
                            output.println("LOGIN_FAILED|INVALID_FORMAT");
                            break;
                        }

                        String username = parts[1];
                        String password = parts[2];

                        int playerId = AuthService.authenticate(
                                username, password
                        );

                        if (playerId == -1) {
                            output.println(
                                    "LOGIN_FAILED|INVALID_CREDENTIALS"
                            );
                            break;
                        }

                        PlayerSession session = new PlayerSession(
                                playerId, username, client
                        );

                        if (!PlayerManager.addPlayer(session)) {
                            output.println("ALREADY_LOGGED_IN");
                            break;
                        }

                        authenticatedPlayerId = playerId;

                        output.println(
                                "LOGIN_SUCCESS|" + playerId + "|" + username
                        );

                        System.out.println(
                                "[AUTH] Login successful: " + username
                        );

                        break;

                    case "LOGOUT":

                        if (authenticatedPlayerId == null) {
                            output.println("LOGIN_REQUIRED");
                            break;
                        }

                        PlayerManager.removePlayer(
                                authenticatedPlayerId, client
                        );

                        authenticatedPlayerId = null;

                        output.println("LOGOUT_SUCCESS");
                        break;

                    case "PING":

                        output.println("PONG");
                        break;

                    default:

                        output.println("UNKNOWN_COMMAND");
                        break;
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "[TCP] Client disconnected: " + clientAddress
            );

        } finally {

            if (authenticatedPlayerId != null) {
                PlayerManager.removePlayer(
                        authenticatedPlayerId, client
                );
            }

            try {
                client.close();
            } catch (IOException ignored) {
            }
        }
    }
}
