
package com.ambatusong.server.room;

import com.ambatusong.server.player.PlayerSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RoomManager {

    private static final int MAX_PLAYERS = 4;

    private static final AtomicInteger roomIdCounter =
            new AtomicInteger(1000);

    private static final Map<Integer, Room> rooms =
            new ConcurrentHashMap<>();

    private static final Map<Integer, Integer> playerRooms =
            new ConcurrentHashMap<>();

    private RoomManager() {
    }

    public static synchronized Room createRoom(PlayerSession host) {

        if (playerRooms.containsKey(host.getPlayerId())) {
            return null;
        }

        int roomId = roomIdCounter.getAndIncrement();

        Room room = new Room(roomId, host, MAX_PLAYERS);

        rooms.put(roomId, room);
        playerRooms.put(host.getPlayerId(), roomId);

        System.out.println("[ROOM] Created: " + roomId);
        System.out.println("[ROOM] Host: " + host.getUsername());

        return room;
    }

    public static synchronized String joinRoom(
            int roomId,
            PlayerSession player
    ) {

        if (playerRooms.containsKey(player.getPlayerId())) {
            return "ALREADY_IN_ROOM";
        }

        Room room = rooms.get(roomId);

        if (room == null) {
            return "ROOM_NOT_FOUND";
        }

        if (room.isFull()) {
            return "ROOM_FULL";
        }

        if (!room.addPlayer(player)) {
            return "JOIN_FAILED";
        }

        playerRooms.put(player.getPlayerId(), roomId);

        System.out.println(
                "[ROOM] " + player.getUsername()
                + " joined room " + roomId
        );

        return "SUCCESS";
    }

    public static synchronized Room leaveRoom(int playerId) {

        Integer roomId = playerRooms.remove(playerId);

        if (roomId == null) {
            return null;
        }

        Room room = rooms.get(roomId);

        if (room == null) {
            return null;
        }

        room.removePlayer(playerId);

        System.out.println(
                "[ROOM] Player " + playerId
                + " left room " + roomId
        );

        if (room.isEmpty()) {
            rooms.remove(roomId);
            System.out.println("[ROOM] Deleted: " + roomId);
            return null;
        }

        return room;
    }

    public static Room getRoom(int roomId) {
        return rooms.get(roomId);
    }

    public static Integer getPlayerRoom(int playerId) {
        return playerRooms.get(playerId);
    }

    public static Map<Integer, Room> getRooms() {
        return Map.copyOf(rooms);
    }
}
