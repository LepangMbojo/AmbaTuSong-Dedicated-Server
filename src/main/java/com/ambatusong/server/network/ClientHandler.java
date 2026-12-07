
package com.ambatusong.server.network;

import com.ambatusong.server.database.AuthService;
import com.ambatusong.server.player.PlayerManager;
import com.ambatusong.server.player.PlayerSession;
import com.ambatusong.server.room.Room;
import com.ambatusong.server.room.RoomManager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;
import java.util.List;
import java.util.stream.Collectors;
import java.io.File;

public class ClientHandler implements Runnable {

    private final Socket client;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    @Override
    public void run() {

        String clientAddress = client.getRemoteSocketAddress().toString();

        Integer authenticatedPlayerId = null;
        PlayerSession currentSession = null;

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

                String[] parts = message.split("\\|", 3);

                switch (parts[0]) {

                    case "LOGIN":

                        if (authenticatedPlayerId != null) {
                            output.println("ALREADY_AUTHENTICATED");
                            break;
                        }

                        if (parts.length != 3) {
                            output.println("LOGIN_FAILED|INVALID_FORMAT");
                            break;
                        }

                        String username = parts[1];
                        String password = parts[2];

                        int playerId = AuthService.authenticate(
                            username, password
                        );

                        if (playerId == -1) {
                            output.println(
                                "LOGIN_FAILED|INVALID_CREDENTIALS"
                            );
                            break;
                        }

                        PlayerSession session = new PlayerSession(
                            playerId, username, client
                        );

                        session.setOutput(output);

                        if (!PlayerManager.addPlayer(session)) {
                            output.println("ALREADY_LOGGED_IN");
                            break;
                        }

                        authenticatedPlayerId = playerId;
                        currentSession = session;

                        output.println(
                            "LOGIN_SUCCESS|" + playerId + "|" + username
                        );

                        System.out.println(
                            "[AUTH] Login successful: " + username
                        );

                        break;
                    
                    case "GET_UDP_TOKEN":

                        if (currentSession == null) {
                            output.println("LOGIN_REQUIRED");
                            break;
                        }

                        Integer currentRoomId = RoomManager.getPlayerRoom(
                            currentSession.getPlayerId()
                        );

                        if (currentRoomId == null) {
                            output.println("ROOM_REQUIRED");
                            break;
                        }

                        output.println(
                            "UDP_TOKEN|" + currentSession.getUdpToken()
                        );

                        break;

                    case "CREATE_ROOM":

                        if (currentSession == null) {
                            output.println("LOGIN_REQUIRED");
                            break;
                        }

                        Room createdRoom = RoomManager.createRoom(
                            currentSession
                        );

                        if (createdRoom == null) {
                            output.println("ALREADY_IN_ROOM");
                            break;
                        }

                        output.println(
                            "ROOM_CREATED|" + createdRoom.getRoomId()
                        );

                        broadcastRoomUpdate(createdRoom);

                        break;

                        case "START_GAME":

    if (currentSession == null) {
        output.println("LOGIN_REQUIRED");
        break;
    }

    if (parts.length < 2 || parts[1].isBlank()) {
        output.println("START_GAME_FAILED|INVALID_FORMAT");
        break;
    }

    Integer gameRoomId = RoomManager.getPlayerRoom(
        currentSession.getPlayerId()
    );

    if (gameRoomId == null) {
        output.println("START_GAME_FAILED|ROOM_REQUIRED");
        break;
    }

    Room gameRoom = RoomManager.getRoom(gameRoomId);

    if (gameRoom == null) {
        output.println("START_GAME_FAILED|ROOM_NOT_FOUND");
        break;
    }

    if (gameRoom.getHostPlayerId()
            != currentSession.getPlayerId()) {
        output.println("START_GAME_FAILED|NOT_HOST");
        break;
    }

    String beatmapName = parts[1];

    if (!beatmapName.toLowerCase().endsWith(".json")
            || beatmapName.contains("|")) {

            output.println("START_GAME_FAILED|INVALID_BEATMAP_NAME");
            break;
        }

    for (PlayerSession player : gameRoom.getPlayers()) {
        player.sendMessage("START_GAME|" + beatmapName);
    }

    System.out.println(
        "[GAME] Host " + currentSession.getUsername()
        + " started beatmap: " + beatmapName
        + " in room " + gameRoomId
    );

    break;

                    case "JOIN_ROOM":

                        if (currentSession == null) {
                            output.println("LOGIN_REQUIRED");
                            break;
                        }

                        if (parts.length < 2) {
                            output.println("JOIN_FAILED|INVALID_FORMAT");
                            break;
                        }

                        try {

                            int roomId = Integer.parseInt(parts[1]);

                            String result = RoomManager.joinRoom(
                                roomId, currentSession
                            );

                            if (!result.equals("SUCCESS")) {
                                output.println("JOIN_FAILED|" + result);
                                break;
                            }

                            Room joinedRoom = RoomManager.getRoom(roomId);

                            output.println("ROOM_JOINED|" + roomId);

                            broadcastRoomUpdate(joinedRoom);

                        } catch (NumberFormatException e) {
                            output.println("JOIN_FAILED|INVALID_ROOM_ID");
                        }

                        break;

                    case "LEAVE_ROOM":

                        if (currentSession == null) {
                            output.println("LOGIN_REQUIRED");
                            break;
                        }

                        Room leftRoom = RoomManager.leaveRoom(
                            currentSession.getPlayerId()
                        );

                        output.println("LEFT_ROOM");

                        if (leftRoom != null) {
                            broadcastRoomUpdate(leftRoom);
                        }

                        break;

                    case "LOGOUT":

                        if (currentSession == null) {
                            output.println("LOGIN_REQUIRED");
                            break;
                        }

                        Room logoutRoom = RoomManager.leaveRoom(
                            currentSession.getPlayerId()
                        );

                        if (logoutRoom != null) {
                            broadcastRoomUpdate(logoutRoom);
                        }

                        PlayerManager.removePlayer(
                            authenticatedPlayerId, client
                        );

                        authenticatedPlayerId = null;
                        currentSession = null;

                        output.println("LOGOUT_SUCCESS");

                        break;

                    case "PING":

                        output.println("PONG");
                        break;

                    default:

                        output.println("UNKNOWN_COMMAND");
                        break;
                }
            }

        } catch (IOException e) {

            System.out.println(
                "[TCP] Client disconnected: " + clientAddress
            );

        } finally {

            if (authenticatedPlayerId != null) {

                Room disconnectedRoom = RoomManager.leaveRoom(
                    authenticatedPlayerId
                );

                if (disconnectedRoom != null) {
                    broadcastRoomUpdate(disconnectedRoom);
                }

                PlayerManager.removePlayer(
                    authenticatedPlayerId, client
                );
            }

            try {
                client.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void broadcastRoomUpdate(Room room) {

        if (room == null) {
            return;
        }

        List<PlayerSession> players = room.getPlayers();

        String playerList = players.stream()
            .map(player ->
                player.getPlayerId() + ":" + player.getUsername()
            )
            .collect(Collectors.joining(","));

        String message =
            "ROOM_UPDATE|" +
            room.getRoomId() + "|" +
            room.getPlayerCount() + "|" +
            room.getMaxPlayers() + "|" +
            room.getHostPlayerId() + "|" +
            playerList;

        for (PlayerSession player : players) {
            player.sendMessage(message);
        }

        System.out.println(
            "[ROOM] Updated room " + room.getRoomId()
            + " (" + room.getPlayerCount() + " players)"
        );
    }
}
