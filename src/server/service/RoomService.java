package server.service;

import client.models.Room;
import client.models.User;
import server.connectDB.ConnectMySQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomService {

    public Room findRoomByName(String roomName) {
        String sql = "SELECT * FROM rooms WHERE room_name = ?";
        try (Connection conn = ConnectMySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, roomName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractRoomFromResultSet(rs);
            } else {
                System.out.println("Room not found with name: " + roomName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String createRoom(User player1, String password) {
        String sqlInsert = "";
        if (password != null && !password.isEmpty()) {
            sqlInsert = "INSERT INTO rooms (status, player1_id, password, created_at, updated_at) VALUES ('waiting', ?, ?, NOW(), NOW())";
        } else {
            sqlInsert = "INSERT INTO rooms (status, player1_id, created_at, updated_at) VALUES ('waiting', ?, NOW(), NOW())";
        }

        try (Connection conn = ConnectMySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, player1.getId());
            if (password != null && !password.isEmpty()) {
                stmt.setString(2, password);
            }

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int roomId = rs.getInt(1);

                    String roomName = "Room_" + roomId;

                    String sqlUpdate = "UPDATE rooms SET room_name = ? WHERE id = ?";
                    try (PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {
                        stmtUpdate.setString(1, roomName);
                        stmtUpdate.setInt(2, roomId);
                        stmtUpdate.executeUpdate();
                    }

                    return roomName;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "Tạo phòng thất bại.";
    }

    public List<Room> getAvailableRooms() {
        String sql = "SELECT * FROM rooms WHERE status = 'waiting'";
        List<Room> rooms = new ArrayList<>();
        try (Connection conn = ConnectMySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }

    public List<Room> findAvailableRoomsWithoutPassword() {
        String sql = "SELECT * FROM rooms WHERE status = 'waiting' AND password IS NULL";
        List<Room> rooms = new ArrayList<>();
        try (Connection conn = ConnectMySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }

    public String addPlayerToRoom(String roomName, User player) {
        String sql = "UPDATE rooms SET player2_id = ?, status = 'playing', updated_at = CURRENT_TIMESTAMP WHERE room_name = ? AND player2_id IS NULL";

        try (Connection conn = ConnectMySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, player.getId());
            stmt.setString(2, roomName);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                checkAndStartGame(roomName);
                return "Player added successfully";
            } else {
                return "Room not available or already has two players.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Failed to add Player.";
    }

    public String removePlayerFromRoom(String roomName, int playerId) {
        String sqlRemovePlayer2 = "UPDATE rooms SET player2_id = NULL, status = 'waiting', updated_at = CURRENT_TIMESTAMP WHERE room_name = ? AND player2_id = ?";
        String sqlDeleteRoom = "DELETE FROM rooms WHERE room_name = ? AND player1_id = ?";

        try (Connection conn = ConnectMySQL.getConnection()) {
            try (PreparedStatement stmtDeleteRoom = conn.prepareStatement(sqlDeleteRoom)) {
                stmtDeleteRoom.setString(1, roomName);
                stmtDeleteRoom.setInt(2, playerId);

                int rowsDeleted = stmtDeleteRoom.executeUpdate();
                if (rowsDeleted > 0) {
                    return "Room deleted successfully (Player 1 left).";
                }
            }

            try (PreparedStatement stmtRemovePlayer2 = conn.prepareStatement(sqlRemovePlayer2)) {
                stmtRemovePlayer2.setString(1, roomName);
                stmtRemovePlayer2.setInt(2, playerId);

                int rowsUpdated = stmtRemovePlayer2.executeUpdate();
                if (rowsUpdated > 0) {
                    return "Player 2 removed successfully.";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "Failed to remove player from room.";
    }

    public boolean updateRoomStatus(int roomId, String status) {
        String sql = "UPDATE rooms SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = ConnectMySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, roomId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteRoomIfEmpty(String roomName, int playerId) {
        String sql = "DELETE FROM rooms WHERE room_name = ? AND player1_id = ?";

        try (Connection conn = ConnectMySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, roomName);
            stmt.setInt(2, playerId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Room extractRoomFromResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String roomName = rs.getString("room_name");
        String status = rs.getString("status");
        String password = rs.getString("password");
        int player1Id = rs.getInt("player1_id");
        int player2Id = rs.getInt("player2_id");
        String createdAt = rs.getString("created_at");
        String updatedAt = rs.getString("updated_at");

        User player1 = new User(player1Id);
        User player2 = (player2Id != 0) ? new User(player2Id) : null;

        return new Room(id, roomName, password, status, player1, player2, createdAt, updatedAt);
    }

    public String checkAndStartGame(String roomName) {
        Room room = findRoomByName(roomName);

        if (room.getPlayer1() != null && room.getPlayer2() != null) {
            updateRoomStatus(room.getId(), "playing");

            System.out.println("Trò chơi đã bắt đầu trong phòng: " + roomName);
            return "GAME_START";
        }

        return "GAME_WAITING";
    }

    public String checkRoomStatus(String roomName) {
        Room room = findRoomByName(roomName);
        if (room == null) {
            return "room_closed";
        }  else if (room.getPlayer2() == null) {
            return "player2_left";
        }
        return "room_active";
    }
}
