
package com.ambatusong.server.network;

import java.net.Socket;

public class PlayerSession {

    private final int playerId;
    private final String username;
    private final Socket socket;

    private final long loginTime;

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
}
