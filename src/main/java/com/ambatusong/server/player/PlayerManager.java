
package com.ambatusong.server.network;

import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager {

    private static final Map<Integer, PlayerSession> onlinePlayers =
            new ConcurrentHashMap<>();

    public static boolean addPlayer(PlayerSession session) {

        int playerId = session.getPlayerId();

        PlayerSession existing = onlinePlayers.putIfAbsent(
                playerId, session
        );

        if (existing != null) {
            return false;
        }

        System.out.println("[PLAYER] Online: " + session.getUsername());
        System.out.println("[PLAYER] Total online: " + onlinePlayers.size());

        return true;
    }

    public static void removePlayer(int playerId, Socket socket) {

        PlayerSession session = onlinePlayers.get(playerId);

        if (session != null && session.getSocket() == socket) {

            if (onlinePlayers.remove(playerId, session)) {
                System.out.println(
                        "[PLAYER] Offline: " + session.getUsername()
                );

                System.out.println(
                        "[PLAYER] Total online: " + onlinePlayers.size()
                );
            }
        }
    }

    public static PlayerSession getPlayer(int playerId) {
        return onlinePlayers.get(playerId);
    }

    public static boolean isOnline(int playerId) {
        return onlinePlayers.containsKey(playerId);
    }

    public static int getOnlineCount() {
        return onlinePlayers.size();
    }

    public static Map<Integer, PlayerSession> getOnlinePlayers() {
        return Map.copyOf(onlinePlayers);
    }
}
