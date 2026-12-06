
package com.ambatusong.server.network;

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

                System.out.println("[TCP] Received: " + message);

                output.println("SERVER RECEIVED: " + message);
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
