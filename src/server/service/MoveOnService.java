package server.service;

import server.connectDB.ConnectMySQL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MoveOnService {

    public boolean checkMoveExists(String roomName, int playerId, int x, int y) {
        String checkSql = "SELECT COUNT(*) FROM MoveOn WHERE room_name = ? AND player_id = ? AND x = ? AND y = ?";

        try (Connection connection = ConnectMySQL.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {

            checkStatement.setString(1, roomName);
            checkStatement.setInt(2, playerId);
            checkStatement.setInt(3, x);
            checkStatement.setInt(4, y);

            ResultSet rs = checkStatement.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public String saveMove(String roomName, int playerId, int x, int y) {

        String insertSql = "INSERT INTO MoveOn (room_name, player_id, x, y, timestamp) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = ConnectMySQL.getConnection();
             PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {

            insertStatement.setString(1, roomName);
            insertStatement.setInt(2, playerId);
            insertStatement.setInt(3, x);
            insertStatement.setInt(4, y);
            insertStatement.setLong(5, System.currentTimeMillis());

            insertStatement.executeUpdate();
            return x + "." + y;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "Tạo nước cờ thất bại.";
    }

    public String getLastMove(String roomName) {
        String sql = "SELECT player_id, x, y FROM MoveOn WHERE room_name = ? ORDER BY timestamp DESC LIMIT 1";

        try (Connection connection = ConnectMySQL.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, roomName);

            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                int playerId = rs.getInt("player_id");
                int x = rs.getInt("x");
                int y = rs.getInt("y");

                if (checkWinner(playerId, x, y)) {
                    return "Player " + playerId + " wins " + x + "," + y;
                } else {
                    return playerId + "," + x + "," + y;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private boolean checkWinner(int playerId, int x, int y) {
        return checkDirection(playerId, x, y, 1, 0) ||
                checkDirection(playerId, x, y, 0, 1) ||
                checkDirection(playerId, x, y, 1, 1) ||
                checkDirection(playerId, x, y, 1, -1);
    }

    private boolean checkDirection(int playerId, int x, int y, int dx, int dy) {
        int count = 1;  // Khởi tạo với 1 vì ta đang tính nước cờ hiện tại

        // Kiểm tra theo hướng (+dx, +dy) (tức là về phía "trước" của mạch cờ)
        for (int i = 1; i < 5; i++) {
            int newX = x + i * dx;
            int newY = y + i * dy;
            if (isValidMove(newX, newY) && isMoveByPlayer(playerId, newX, newY)) {
                count++;
            } else {
                break;  // Dừng lại nếu không còn nước cờ của cùng người chơi
            }
        }

        // Kiểm tra theo hướng (-dx, -dy) (tức là về phía "sau" của mạch cờ)
        for (int i = 1; i < 5; i++) {
            int newX = x - i * dx;
            int newY = y - i * dy;
            if (isValidMove(newX, newY) && isMoveByPlayer(playerId, newX, newY)) {
                count++;
            } else {
                break;  // Dừng lại nếu không còn nước cờ của cùng người chơi
            }
        }

        return count >= 5;
    }

    private boolean isValidMove(int x, int y) {
        return x >= 0 && x < 18 && y >= 0 && y < 18;
    }

    private boolean isMoveByPlayer(int playerId, int x, int y) {
        String sql = "SELECT player_id FROM MoveOn WHERE x = ? AND y = ? ORDER BY timestamp DESC LIMIT 1";
        try (Connection connection = ConnectMySQL.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, x);
            statement.setInt(2, y);

            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                int movePlayerId = rs.getInt("player_id");
                return movePlayerId == playerId;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteMovesByRoomName(String roomName) {
        String deleteSql = "DELETE FROM MoveOn WHERE room_name = ?";

        try (Connection connection = ConnectMySQL.getConnection();
             PreparedStatement deleteStatement = connection.prepareStatement(deleteSql)) {

            deleteStatement.setString(1, roomName);

            int rowsAffected = deleteStatement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public String saveGame(int player1Id, int player2Id, int winnerId) {
        String insertGameSql = "INSERT INTO games (player1_id, player2_id, winner_id) VALUES (?, ?, ?)";
        String updatePlayerSql = "UPDATE player SET total_games = total_games + 1 WHERE player_id = ?";
        String updateWinsSql = "UPDATE player SET wins = wins + 1 WHERE player_id = ?";
        String updateScoreSql = "UPDATE player SET score = score + 10 WHERE player_id = ?";

        try (Connection connection = ConnectMySQL.getConnection()) {
            try (PreparedStatement insertGameStatement = connection.prepareStatement(insertGameSql)) {
                insertGameStatement.setInt(1, player1Id);
                insertGameStatement.setInt(2, player2Id);
                insertGameStatement.setObject(3, winnerId);
                insertGameStatement.executeUpdate();
            }

            try (PreparedStatement updatePlayerStatement = connection.prepareStatement(updatePlayerSql)) {
                updatePlayerStatement.setInt(1, player1Id);
                updatePlayerStatement.executeUpdate();

                updatePlayerStatement.setInt(1, player2Id);
                updatePlayerStatement.executeUpdate();
            }

            try (PreparedStatement updateWinsStatement = connection.prepareStatement(updateWinsSql)) {
                updateWinsStatement.setInt(1, winnerId);
                updateWinsStatement.executeUpdate();
            }

            try (PreparedStatement updateScoreStatement = connection.prepareStatement(updateScoreSql)) {
                updateScoreStatement.setInt(1, winnerId);
                updateScoreStatement.executeUpdate();
            }

            return "Game and player stats updated successfully.";

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "Failed to save the game and update player stats.";
    }
}
