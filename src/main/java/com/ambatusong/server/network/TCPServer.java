
package com.ambatusong.server.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer implements Runnable {

    private final int port;

    public TCPServer(int port) {
        this.port = port;
    }

    @Override
    public void run() {

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("[TCP] Listening on port " + port);

            while (true) {

                Socket client = serverSocket.accept();

                ClientHandler handler = new ClientHandler(client);

                Thread clientThread = new Thread(handler);
                clientThread.start();
            }

        } catch (IOException e) {
            System.err.println("[TCP] Error: " + e.getMessage());
        }
    }
}
