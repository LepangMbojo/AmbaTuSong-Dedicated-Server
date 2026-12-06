
package com.ambatusong.server.player;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.UUID;

public class PlayerSession {

    private final int playerId;
    private final String username;
    private final Socket socket;
    private final long loginTime;
    private final String udpToken = UUID.randomUUID()
        .toString()
        .replace("-", "");

    private PrintWriter output;

    public PlayerSession(int playerId, String username, Socket socket) {
        this.playerId = playerId;
        this.username = username;
        this.socket = socket;
        this.loginTime = System.currentTimeMillis();
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getUsername() {
        return username;
    }

    public Socket getSocket() {
        return socket;
    }

    public long getLoginTime() {
        return loginTime;
    }

    public String getUdpToken() {
    return udpToken;
}

    public synchronized void setOutput(PrintWriter output) {
        this.output = output;
    }

    public synchronized void sendMessage(String message) {
        if (output != null) {
            output.println(message);
        }
    }
}
