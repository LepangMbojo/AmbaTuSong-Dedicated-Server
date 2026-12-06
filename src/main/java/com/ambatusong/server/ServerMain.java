
package com.ambatusong.server;

import com.ambatusong.server.network.TCPServer;
import com.ambatusong.server.network.UDPServer;

public class ServerMain {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("   AMBATUSONG DEDICATED SERVER");
        System.out.println("================================");

        TCPServer tcpServer = new TCPServer(5000);
        UDPServer udpServer = new UDPServer(5001);

        Thread tcpThread = new Thread(tcpServer);
        Thread udpThread = new Thread(udpServer);

        tcpThread.start();
        udpThread.start();

        System.out.println("[SERVER] All services started.");
    }
}
