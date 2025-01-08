package server;

import server.config.Config;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MainServer {

    static final Map<Integer, ServerConnection> playerConnections = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(Config.SERVER_PORT)) {
            System.out.println("Server is running...");

            while (true) {
                Socket clientSocket = serverSocket.accept();

                ServerConnection serverConnection = new ServerConnection(clientSocket);
                serverConnection.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addConnection(int userId, ServerConnection connection) {
        playerConnections.put(userId, connection);
        System.out.println("Connection added for userId: " + userId);
    }

    public static ServerConnection getConnection(int userId) {
        return playerConnections.get(userId);
    }

    public static void removeConnection(int userId) {
        if (playerConnections.containsKey(userId)) {
            playerConnections.remove(userId);
            System.out.println("Connection removed for userId: " + userId);
        } else {
            System.out.println("No connection found for userId: " + userId);
        }
    }
}