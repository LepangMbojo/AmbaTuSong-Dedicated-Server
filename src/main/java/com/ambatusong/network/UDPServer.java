
package com.ambatusong.server.network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.io.IOException;

public class UDPServer implements Runnable {

    private final int port;

    public UDPServer(int port) {
        this.port = port;
    }

    @Override
    public void run() {

        try (DatagramSocket socket = new DatagramSocket(port)) {

            System.out.println("[UDP] Listening on port " + port);

            byte[] buffer = new byte[1024];

            while (true) {

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(packet);

                System.out.println(
                    "[UDP] Packet received from "
                    + packet.getAddress()
                    + ":" + packet.getPort()
                );
            }

        } catch (IOException e) {
            System.err.println("[UDP] Error: " + e.getMessage());
        }
    }
}
