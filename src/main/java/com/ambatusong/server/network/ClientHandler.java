
package com.ambatusong.server.network;

import com.ambatusong.server.database.AuthService;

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

                System.out.println("[TCP] Received command");

                String[] parts = message.split("\\|", 3);

                if (parts[0].equals("LOGIN")) {

                    if (parts.length != 3) {
                        output.println("LOGIN_FAILED|INVALID_FORMAT");
                        continue;
                    }

                    String username = parts[1];
                    String password = parts[2];

                    int playerId = AuthService.authenticate(
                        username, password
                    );

                    if (playerId != -1) {

                        output.println(
                            "LOGIN_SUCCESS|" + playerId + "|" + username
                        );

                        System.out.println(
                            "[AUTH] Login successful: " + username
                        );

                    } else {

                        output.println("LOGIN_FAILED|INVALID_CREDENTIALS");

                        System.out.println(
                            "[AUTH] Login failed: " + username
                        );
                    }

                } else {

                    output.println("UNKNOWN_COMMAND");
                }
            }

        } catch (IOException e) {

            System.out.println("[TCP] Client disconnected: " + clientAddress);

        } finally {

            try {
                client.close();
            } catch (IOException ignored) {
            }
        }
    }
}
