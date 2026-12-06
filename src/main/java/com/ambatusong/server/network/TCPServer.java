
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

                System.out.println(
                    "[TCP] Client connected: "
                    + client.getRemoteSocketAddress()
                );

                // Tahap berikutnya: ClientHandler
                client.close();
            }

        } catch (IOException e) {
            System.err.println("[TCP] Error: " + e.getMessage());
        }
    }
}
