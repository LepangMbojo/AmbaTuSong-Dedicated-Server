
package com.ambatusong.server.player;

public class Player {

    private final int playerId;
    private final String username;

    public Player(int playerId, String username) {
        this.playerId = playerId;
        this.username = username;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getUsername() {
        return username;
    }
}
