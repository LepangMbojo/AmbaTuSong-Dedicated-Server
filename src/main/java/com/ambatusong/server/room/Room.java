
package com.ambatusong.server.room;

import com.ambatusong.server.player.PlayerSession;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Room {

    private final int roomId;
    private final int maxPlayers;

    private int hostPlayerId;

    private final Map<Integer, PlayerSession> players =
            new LinkedHashMap<>();

    public Room(int roomId, PlayerSession host, int maxPlayers) {
        this.roomId = roomId;
        this.hostPlayerId = host.getPlayerId();
        this.maxPlayers = maxPlayers;

        players.put(host.getPlayerId(), host);
    }

    public int getRoomId() {
        return roomId;
    }

    public int getHostPlayerId() {
        return hostPlayerId;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public synchronized int getPlayerCount() {
        return players.size();
    }

    public synchronized boolean isFull() {
        return players.size() >= maxPlayers;
    }

    public synchronized boolean addPlayer(PlayerSession player) {
        if (isFull() || players.containsKey(player.getPlayerId())) {
            return false;
        }

        players.put(player.getPlayerId(), player);
        return true;
    }

    public synchronized boolean removePlayer(int playerId) {
        if (!players.containsKey(playerId)) {
            return false;
        }

        players.remove(playerId);

        if (hostPlayerId == playerId && !players.isEmpty()) {
            hostPlayerId = players.keySet().iterator().next();
        }

        return true;
    }

    public synchronized List<PlayerSession> getPlayers() {
        return new ArrayList<>(players.values());
    }

    public synchronized boolean isEmpty() {
        return players.isEmpty();
    }

    public synchronized boolean containsPlayer(int playerId) {
        return players.containsKey(playerId);
    }
}
