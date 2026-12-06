
package com.ambatusong.server.network;

import com.ambatusong.server.player.PlayerManager;
import com.ambatusong.server.player.PlayerSession;
import com.ambatusong.server.room.Room;
import com.ambatusong.server.room.RoomManager;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UDPServer implements Runnable {

    private final int port;

    private final Map<Integer, ClientEndpoint> endpoints =
            new ConcurrentHashMap<>();

    private static final int BUFFER_SIZE = 1200;

    public UDPServer(int port) {
        this.port = port;
    }

    @Override
    public void run() {

        try (DatagramSocket socket = new DatagramSocket(port)) {

            System.out.println("[UDP] Listening on port " + port);

            byte[] buffer = new byte[BUFFER_SIZE];

            while (!socket.isClosed()) {

                DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                socket.receive(packet);

                String message = new String(
                        packet.getData(),
                        packet.getOffset(),
                        packet.getLength(),
                        StandardCharsets.UTF_8
                );

                handlePacket(socket, packet, message);
            }

        } catch (IOException e) {
            System.err.println("[UDP] Error: " + e.getMessage());
        }
    }

    private void handlePacket(
            DatagramSocket socket,
            DatagramPacket packet,
            String message
    ) throws IOException {

        String[] parts = message.split("\\|", 3);

        if (parts.length < 2) {
            return;
        }

        String command = parts[0];
        String token = parts[1];

        PlayerSession player = findPlayerByToken(token);

        if (player == null) {
            System.out.println("[UDP] Invalid token");
            return;
        }

        int playerId = player.getPlayerId();

        Integer roomId = RoomManager.getPlayerRoom(playerId);

        if (roomId == null) {
            endpoints.remove(playerId);
            return;
        }

        switch (command) {

            case "REGISTER":

                endpoints.put(
                        playerId,
                        new ClientEndpoint(
                                packet.getAddress(),
                                packet.getPort(),
                                roomId
                        )
                );

                System.out.println(
                        "[UDP] Registered: " + player.getUsername()
                        + " | Room: " + roomId
                        + " | " + packet.getAddress()
                        + ":" + packet.getPort()
                );

                sendPacket(
                        socket,
                        "REGISTER_SUCCESS|" + playerId,
                        packet.getAddress(),
                        packet.getPort()
                );

                break;

            case "HEARTBEAT":

                ClientEndpoint endpoint = endpoints.get(playerId);

                if (endpoint != null) {
                    endpoints.put(
                            playerId,
                            new ClientEndpoint(
                                    packet.getAddress(),
                                    packet.getPort(),
                                    roomId
                            )
                    );
                }

                break;

            case "GAME":

                if (parts.length < 3) {
                    return;
                }

                ClientEndpoint senderEndpoint = endpoints.get(playerId);

                if (senderEndpoint == null) {
                    return;
                }

                if (!senderEndpoint.matches(
                        packet.getAddress(),
                        packet.getPort(),
                        roomId
                )) {
                    return;
                }

                relayToRoom(
                        socket,
                        player,
                        roomId,
                        parts[2]
                );

                break;

            default:

                System.out.println(
                        "[UDP] Unknown command: " + command
                );

                break;
        }
    }

    private PlayerSession findPlayerByToken(String token) {

        for (PlayerSession player :
                PlayerManager.getOnlinePlayers().values()) {

            if (player.getUdpToken().equals(token)) {
                return player;
            }
        }

        return null;
    }

    private void relayToRoom(
            DatagramSocket socket,
            PlayerSession sender,
            int roomId,
            String payload
    ) throws IOException {

        Room room = RoomManager.getRoom(roomId);

        if (room == null) {
            return;
        }

        String outgoingMessage =
                "EVENT|"
                + sender.getPlayerId() + "|"
                + sender.getUsername() + "|"
                + payload;

        byte[] data = outgoingMessage.getBytes(
                StandardCharsets.UTF_8
        );

        for (PlayerSession recipient : room.getPlayers()) {

            if (recipient.getPlayerId() == sender.getPlayerId()) {
                continue;
            }

            ClientEndpoint endpoint =
                    endpoints.get(recipient.getPlayerId());

            if (endpoint == null || endpoint.roomId != roomId) {
                continue;
            }

            DatagramPacket outgoing = new DatagramPacket(
                    data,
                    data.length,
                    endpoint.address,
                    endpoint.port
            );

            socket.send(outgoing);
        }
    }

    private void sendPacket(
            DatagramSocket socket,
            String message,
            InetAddress address,
            int port
    ) throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data,
                data.length,
                address,
                port
        );

        socket.send(packet);
    }

    private static class ClientEndpoint {

        private final InetAddress address;
        private final int port;
        private final int roomId;

        private ClientEndpoint(
                InetAddress address,
                int port,
                int roomId
        ) {
            this.address = address;
            this.port = port;
            this.roomId = roomId;
        }

        private boolean matches(
                InetAddress address,
                int port,
                int roomId
        ) {
            return this.address.equals(address)
                    && this.port == port
                    && this.roomId == roomId;
        }
    }
}
