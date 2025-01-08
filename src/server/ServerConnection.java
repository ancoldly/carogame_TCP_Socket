package server;

import client.models.Player;
import client.models.Room;
import client.models.User;
import server.authentication.UserService;
import server.service.MoveOnService;
import server.service.RoomService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Random;

import static server.MainServer.playerConnections;

public class ServerConnection extends Thread {
    private Socket clientSocket;
    private UserService userService;
    private static final String REGISTER_COMMAND = "REGISTER";
    private static final String LOGIN_COMMAND = "LOGIN";
    private static final String LOGOUT_COMMAND = "LOGOUT";
    private static String userEmail = "";
    private static final String CREATE_ROOM_COMMAND = "CREATE_ROOM";
    private static final String EXIT_ROOM = "EXIT_ROOM";
    private static final String JOIN_ROOM = "JOIN_ROOM";
    private static final String OUT_ROOM = "OUT_ROOM";
    private static final String MOVE_ON = "MOVE_ON";
    private static final String RESET_BOARD = "RESET_BOARD";
    private static final String CHECK_PLAYER = "CHECK_PLAYER";
    private static final String FIND_ROOM = "FIND_ROOM";
    private static final String CHAT_MESSAGE = "CHAT_MESSAGE";
    private static final String MESSAGE_ROOM = "MESSAGE_ROOM";
    private static final String QUICK_PLAY = "QUICK_PLAY";
    private static final String TIME_OUT = "TIME_OUT";

    public ServerConnection(Socket socket) {
        this.clientSocket = socket;
        this.userService = new UserService();

        System.out.println("Client connected from IP: " + clientSocket.getInetAddress().getHostAddress() +
                ", Port: " + clientSocket.getPort());
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            String command;
            while (true) {
                try {
                    command = in.readLine();

                    if (command == null) {
                        System.out.println("Client disconnected.");
                        break;
                    }

                    switch (command) {
                        case REGISTER_COMMAND -> handleRegister(in, out);
                        case LOGIN_COMMAND -> handleLogin(in, out);
                        case LOGOUT_COMMAND -> handleLogout(in, out);
                        case CREATE_ROOM_COMMAND -> handleCreateRoom(in, out);
                        case EXIT_ROOM -> handleExitRoom(in, out);
                        case JOIN_ROOM -> handleJoinRoom(in, out);
                        case OUT_ROOM -> handleCheckOutRoom(in, out);
                        case MOVE_ON -> handleMoveOn(in, out);
                        case RESET_BOARD -> handleResetBoard(in, out);
                        case CHECK_PLAYER -> handleCheckPlayer(in, out);
                        case FIND_ROOM -> handFindRoom(in, out);
                        case CHAT_MESSAGE -> handleChatMessage(in, out);
                        case MESSAGE_ROOM -> handleChatMessageRoom(in, out);
                        case QUICK_PLAY -> handleQuickPlayGame(in, out);
                        case TIME_OUT -> handleTimeOut(in,out);
                        default -> out.println("INVALID_COMMAND");
                    }

                } catch (IOException e) {
                    System.out.println("Client disconnected from IP: " + clientSocket.getInetAddress().getHostAddress() +
                            ", Port: " + clientSocket.getPort());
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
    }

    private void handleRegister(BufferedReader in, PrintWriter out) throws IOException {
        String email = in.readLine();
        String username = in.readLine();
        String password = in.readLine();

        String registrationResponse = userService.registerUser(email, username, password);
        out.println(registrationResponse);

        if (registrationResponse.startsWith("SUCCESS")) {
            System.out.println("User registered successfully: " + username + " (" + email + ")");
        } else {
            System.out.println("Registration failed for user: " + username + " (" + email + "). Reason: " + registrationResponse);
        }
    }

    private void handleLogin(BufferedReader in, PrintWriter out) throws IOException {
        String email = in.readLine();
        String password = in.readLine();

        String loginResponse = userService.loginUser(email, password);
        out.println(loginResponse);

        if (loginResponse.startsWith("SUCCESS")) {
            String[] responseParts = loginResponse.split(":");
            int userId = Integer.parseInt(responseParts[1]);
            String username = responseParts[2];

            MainServer.addConnection(userId, this);

            userEmail = email;

            synchronized (playerConnections) {
                for (ServerConnection connection : playerConnections.values()) {
                    connection.sendMessageString("USER_LOGIN");
                    connection.sendMessageInt(userId);
                    connection.sendMessageString(username);
                }
            }
            System.out.println("User logged in successfully: " + email + " (userId: " + userId + ")");
        } else {
            System.out.println("Login failed for user: " + email + ". Reason: " + loginResponse);
        }
    }

    private void handleLogout(BufferedReader in, PrintWriter out) throws IOException {
        int userId = Integer.parseInt(in.readLine());

        UserService userService = new UserService();

        out.println("SUCCESS_LOGOUT");
        System.out.println("User logged out: userId: " + userId);

        MainServer.removeConnection(userId);

        userEmail = null;
    }

    private void closeConnection() {
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
                System.out.println("Connection closed: IP " + clientSocket.getInetAddress().getHostAddress());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handleCreateRoom(BufferedReader in, PrintWriter out) {
        try {
            int player1Id = Integer.parseInt(in.readLine());
            String password = in.readLine();

            if (password == null || password.isEmpty()) {
                password = null;
            }

            User player1 = new User(player1Id);
            RoomService roomService = new RoomService();

            String roomName = roomService.createRoom(player1, password);

            if (!roomName.equals("Tạo phòng thất bại.")) {
                out.println(roomName);

                System.out.println(roomName + " đã được tạo.");
            } else {
                out.println("Failed to create room.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("Failed to create room.");
        }
    }

    private void handleQuickPlayGame(BufferedReader in, PrintWriter out) throws IOException {
        int userId = Integer.parseInt(in.readLine());

        RoomService roomService = new RoomService();

        List<Room> availableRooms = roomService.findAvailableRoomsWithoutPassword();

        if (!availableRooms.isEmpty()) {
            Random random = new Random();
            Room availableRoom = availableRooms.get(random.nextInt(availableRooms.size()));

            String response = roomService.addPlayerToRoom(availableRoom.getRoomName(), new User(userId));

            if (response.equals("Player added successfully")) {
                roomService.checkAndStartGame(availableRoom.getRoomName());

                Room room = roomService.findRoomByName(availableRoom.getRoomName());

                User user1 = room.getPlayer1();
                User user2 = room.getPlayer2();

                synchronized (MainServer.playerConnections) {
                    ServerConnection connection1 = MainServer.getConnection(user1.getId());
                    if (connection1 != null) {
                        connection1.sendMessageString("START_GAME: " + availableRoom.getRoomName());
                    }

                    ServerConnection connection2 = MainServer.getConnection(user2.getId());
                    if (connection2 != null) {
                        connection2.sendMessageString("START_GAME: " + availableRoom.getRoomName());
                    }
                }
            }
        } else {
            User player1 = new User(userId);
            String roomName = roomService.createRoom(player1, "");

            if (!roomName.equals("Tạo phòng thất bại.")) {
                out.println("NO_ROOM_WAITING");
                out.println(roomName);

                System.out.println(roomName + " đã được tạo.");
            } else {
                out.println("Failed to create room.");
            }
        }
    }

    public void handleExitRoom(BufferedReader in, PrintWriter out) {
        try {
            String roomName = in.readLine();
            int playerId = Integer.parseInt(in.readLine());

            RoomService roomService = new RoomService();

            boolean roomDeleted = roomService.deleteRoomIfEmpty(roomName, playerId);
            if (roomDeleted) {
                out.println("Room has been deleted from the system: " + roomName);
                System.out.println(roomName + " đã bị xóa.");
            } else {
                out.println("Failed to delete room or player not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("Error while exiting room: " + e.getMessage());
        }
    }

    private void handleJoinRoom(BufferedReader in, PrintWriter out) throws IOException {
        String roomName = in.readLine();
        String password = in.readLine();
        int playerId = Integer.parseInt(in.readLine());

        RoomService roomService = new RoomService();
        Room room = roomService.findRoomByName(roomName);

        if (room != null) {
            if (room.getPassword() == null || room.getPassword().equals(password)) {
                String response = roomService.addPlayerToRoom(roomName, new User(playerId));

                if (response.equals("Player added successfully")) {
                    roomService.checkAndStartGame(roomName);

                    Room roomAdd = roomService.findRoomByName(room.getRoomName());

                    User user1 = roomAdd.getPlayer1();
                    User user2 = roomAdd.getPlayer2();

                    synchronized (MainServer.playerConnections) {
                        ServerConnection connection1 = MainServer.getConnection(user1.getId());
                        if (connection1 != null) {
                            connection1.sendMessageString("START_GAME: " + roomName);
                        }

                        ServerConnection connection2 = MainServer.getConnection(user2.getId());
                        if (connection2 != null) {
                            connection2.sendMessageString("START_GAME: " + roomName);
                        }
                    }
                } else {
                    out.println(response);
                }
            } else {
                out.println("Mật khẩu không đúng");
            }
        } else {
            out.println("Phòng không tồn tại");
        }
    }


    private void handFindRoom(BufferedReader in, PrintWriter out) throws IOException {
        String roomName = in.readLine();
        String password = in.readLine();
        int playerId = Integer.parseInt(in.readLine());

        RoomService roomService = new RoomService();
        Room room = roomService.findRoomByName(roomName);

        if (room != null) {
            if (room.getPassword() == null || room.getPassword().isEmpty()) {
                if (password != null && !password.isEmpty()) {
                    out.println("Phòng này không có mật khẩu. Không cần nhập mật khẩu.");
                    return;
                }

                String response = roomService.addPlayerToRoom(roomName, new User(playerId));

                if (response.equals("Player added successfully")) {
                    roomService.checkAndStartGame(roomName);

                    Room roomAdd = roomService.findRoomByName(room.getRoomName());

                    User user1 = roomAdd.getPlayer1();
                    User user2 = roomAdd.getPlayer2();

                    synchronized (MainServer.playerConnections) {
                        ServerConnection connection1 = MainServer.getConnection(user1.getId());
                        if (connection1 != null) {
                            connection1.sendMessageString("START_GAME: " + roomName);
                        }

                        ServerConnection connection2 = MainServer.getConnection(user2.getId());
                        if (connection2 != null) {
                            connection2.sendMessageString("START_GAME: " + roomName);
                        }
                    }
                }
            } else {
                if (room.getPassword().equals(password)) {
                    String response = roomService.addPlayerToRoom(roomName, new User(playerId));

                    Room roomAdd = roomService.findRoomByName(room.getRoomName());

                    User user1 = roomAdd.getPlayer1();
                    User user2 = roomAdd.getPlayer2();

                    synchronized (MainServer.playerConnections) {
                        ServerConnection connection1 = MainServer.getConnection(user1.getId());
                        if (connection1 != null) {
                            connection1.sendMessageString("START_GAME: " + roomName);
                        }

                        ServerConnection connection2 = MainServer.getConnection(user2.getId());
                        if (connection2 != null) {
                            connection2.sendMessageString("START_GAME: " + roomName);
                        }
                    }
                } else {
                    out.println("Mật khẩu không đúng");
                }
            }
        } else {
            out.println("Phòng không tồn tại");
        }
    }

    private void handleCheckOutRoom(BufferedReader in, PrintWriter out) throws IOException {
        String roomName = in.readLine();
        int playerId = Integer.parseInt(in.readLine());

        RoomService roomService = new RoomService();
        Room room = roomService.findRoomByName(roomName);
        MoveOnService moveOnService = new MoveOnService();

        if (room != null) {
            String result = roomService.removePlayerFromRoom(roomName, playerId);

            String response = roomService.checkRoomStatus(roomName);

            if ("room_closed".equals(response)) {
                moveOnService.deleteMovesByRoomName(roomName);

                synchronized (playerConnections) {
                    for (ServerConnection connection : playerConnections.values()) {
                        connection.sendMessageString("room_closed");
                        connection.sendMessageString(roomName);
                    }
                }
            } else if("player2_left".equals(response)) {
                moveOnService.deleteMovesByRoomName(roomName);
                synchronized (playerConnections) {
                    for (ServerConnection connection : playerConnections.values()) {
                        connection.sendMessageString("player2_left");
                        connection.sendMessageString(roomName);
                    }
                }
            }

            System.out.println(result);
        } else {
            System.out.println("Room không tồn tại.");
        }
    }

    private void handleMoveOn(BufferedReader in, PrintWriter out) throws IOException {
        String roomName = in.readLine();
        int playerId = Integer.parseInt(in.readLine());

        String moveCoordinates = in.readLine();
        String[] coordinates = moveCoordinates.split(",");
        int x = Integer.parseInt(coordinates[0]);
        int y = Integer.parseInt(coordinates[1]);

        MoveOnService moveOnService = new MoveOnService();

        boolean isExists = moveOnService.checkMoveExists(roomName, playerId, x, y);
        if (isExists) {
            System.out.println("Nước cờ không hợp lệ.");
        } else {
            moveOnService.saveMove(roomName, playerId, x, y);

            String lastMove = moveOnService.getLastMove(roomName);

            if (lastMove != null) {
                if (lastMove.startsWith("Player")) {
                    synchronized (playerConnections) {
                        for (ServerConnection connection : playerConnections.values()) {
                            connection.sendMessageString(lastMove);
                            connection.sendMessageString(roomName);
                        }
                    }
                } else {
                    synchronized (playerConnections) {
                        for (ServerConnection connection : playerConnections.values()) {
                            connection.sendMessageString("LAST_MOVE: " + lastMove);
                            connection.sendMessageString(roomName);
                        }
                    }
                }
            } else {
                synchronized (playerConnections) {
                    for (ServerConnection connection : playerConnections.values()) {
                        connection.sendMessageString("NO_MOVES_FOUND");
                        connection.sendMessageString(roomName);
                    }
                }
            }
        }
    }

    private void handleTimeOut(BufferedReader in, PrintWriter out) throws IOException {
        String roomName = in.readLine();
        int playerId_TimeOut = Integer.parseInt(in.readLine());
        int playerId_Win = Integer.parseInt(in.readLine());

        MoveOnService moveOnService = new MoveOnService();
        String lastMove = moveOnService.getLastMove(roomName);

        synchronized (playerConnections) {
            for (ServerConnection connection : playerConnections.values()) {
                connection.sendMessageString("TIME_OUT: " + lastMove + "," + playerId_TimeOut + "," + playerId_Win);
                connection.sendMessageString(roomName);
            }
        }
    }

    private void handleResetBoard(BufferedReader in, PrintWriter out) throws IOException {
        String roomName = in.readLine();
        int playerId = Integer.parseInt(in.readLine());
        int player1Id = Integer.parseInt(in.readLine());
        int player2Id = Integer.parseInt(in.readLine());

        MoveOnService moveOnService = new MoveOnService();
        boolean checkSaveGame = moveOnService.deleteMovesByRoomName(roomName);

        if(!checkSaveGame) {
            moveOnService.saveGame(player1Id, player2Id, playerId);
        }
    }

    private void handleCheckPlayer(BufferedReader in, PrintWriter out) throws IOException {
        int playerId = Integer.parseInt(in.readLine());

        UserService userService = new UserService();

        Player player = userService.getPlayerByPlayerId(playerId);

        if (player != null) {
            String playerInfo = "SUCCESS_INFO:" + player.getPlayerId() + ":" + player.getNickname() + ":"
                    + player.getScore() + ":" + player.getTotalGames() + ":" + player.getWins() + ":" + player.getIsAI();

            out.println(playerInfo);
        }
    }

    public void sendMessageString (String message) {
        try {
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            out.println(message);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessageInt (int message) {
        try {
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            out.println(message);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleChatMessage(BufferedReader in, PrintWriter out) throws IOException {
        int userId = Integer.parseInt(in.readLine());
        String message = in.readLine();

        UserService userService =  new UserService();
        String username = userService.getUsernameByUserId(userId);

        synchronized (playerConnections) {
            for (ServerConnection connection : playerConnections.values()) {
                connection.sendMessageString("CHAT_MESSAGE");
                connection.sendMessageInt(userId);
                connection.sendMessageString(username);
                connection.sendMessageString(message);
            }
        }
    }

    private void handleChatMessageRoom(BufferedReader in, PrintWriter out) throws IOException {
        String roomName = in.readLine();
        int userId = Integer.parseInt(in.readLine());
        String message = in.readLine();

        UserService userService =  new UserService();
        String username = userService.getUsernameByUserId(userId);

        synchronized (playerConnections) {
            for (ServerConnection connection : playerConnections.values()) {
                connection.sendMessageString("MESSAGE_ROOM");
                connection.sendMessageString(roomName);
                connection.sendMessageInt(userId);
                connection.sendMessageString(username);
                connection.sendMessageString(message);
            }
        }
    }
}
