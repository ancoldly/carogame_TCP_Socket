package server.authentication;

import server.connectDB.ConnectMySQL;
import server.utils.PasswordEncryption;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import client.models.Player;

public class UserService {

    private Connection connection;

    public UserService() {
        this.connection = ConnectMySQL.getConnection();
    }

    public String getUsernameByUserId(int userId) {
        String query = "SELECT username FROM users WHERE id = ?";
        String username = null;

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                username = rs.getString("username");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return username;
    }

    public boolean isEmailExists(String email) throws SQLException {
        String query = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public boolean isUsernameExists(String username) throws SQLException {
        String query = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public String registerUser(String email, String username, String password) {
        try {
            if (isEmailExists(email)) {
                return "Email already exists";
            }

            if (isUsernameExists(username)) {
                return "Username already exists";
            }

            String hashedPassword = PasswordEncryption.hashPassword(password);

            String insertUserQuery = "INSERT INTO users (email, username, password, avatar) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(insertUserQuery, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, email);
                stmt.setString(2, username);
                stmt.setString(3, hashedPassword);
                stmt.setString(4, "/client/image/gamer.png");

                int rowsInserted = stmt.executeUpdate();
                if (rowsInserted > 0) {
                    ResultSet generatedKeys = stmt.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        int userId = generatedKeys.getInt(1);

                        String insertPlayerQuery = "INSERT INTO player (user_id, nickname, score, total_games, wins, is_ai) VALUES (?, ?, ?, ?, ?, ?)";
                        try (PreparedStatement playerStmt = connection.prepareStatement(insertPlayerQuery)) {
                            playerStmt.setInt(1, userId);
                            playerStmt.setString(2, username);
                            playerStmt.setInt(3, 0);
                            playerStmt.setInt(4, 0);
                            playerStmt.setInt(5, 0);
                            playerStmt.setBoolean(6, false);

                            int playerInserted = playerStmt.executeUpdate();
                            if (playerInserted > 0) {
                                return "SUCCESS";
                            } else {
                                return "Failed to create player";
                            }
                        }
                    }
                }
                return "Registration failed";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

    public String loginUser(String email, String password) {
        String userQuery = "SELECT id, username, avatar, password FROM users WHERE email = ?";
        String playerQuery = "SELECT player_id, nickname, score, is_ai, total_games, wins FROM player WHERE user_id = ?";

        int userId = -1;
        String storedPassword = null;
        String username = null;
        String avatar = null;

        int playerId = -1;
        String nickname = null;
        int score = 0;
        int isAI = 0;
        int totalGames = 0;
        int wins = 0;

        try (PreparedStatement userStmt = connection.prepareStatement(userQuery)) {
            userStmt.setString(1, email);
            ResultSet userRs = userStmt.executeQuery();

            if (userRs.next()) {
                userId = userRs.getInt("id");
                storedPassword = userRs.getString("password");
                username = userRs.getString("username");
                avatar = userRs.getString("avatar");
            } else {
                return "Invalid email or password"; // Email không tồn tại
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR: Database error in user query";
        }

        if (storedPassword == null || !PasswordEncryption.checkPassword(password, storedPassword)) {
            return "Invalid email or password";
        }

        try (PreparedStatement playerStmt = connection.prepareStatement(playerQuery)) {
            playerStmt.setInt(1, userId);
            ResultSet playerRs = playerStmt.executeQuery();

            if (playerRs.next()) {
                playerId = playerRs.getInt("player_id");
                nickname = playerRs.getString("nickname");
                score = playerRs.getInt("score");
                isAI = playerRs.getInt("is_ai");
                totalGames = playerRs.getInt("total_games");
                wins = playerRs.getInt("wins");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR: Database error in player query";
        }

        if (storedPassword != null && PasswordEncryption.checkPassword(password, storedPassword)) {
            return "SUCCESS:" + userId + ":" + username + ":" + avatar + ":" + playerId + ":" + nickname + ":" + score + ":" + totalGames + ":" + wins + ":" + isAI;
        } else {
            return "Invalid email or password";
        }
    }

    public Player getPlayerByUserId(int userId) {
        String query = "SELECT player_id, nickname, score, is_ai, total_games, wins FROM player WHERE user_id = ?";
        Player player = null;

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int playerId = rs.getInt("player_id");
                String nickname = rs.getString("nickname");
                int score = rs.getInt("score");
                int isAI = rs.getInt("is_ai");
                int totalGames = rs.getInt("total_games");
                int wins = rs.getInt("wins");

                player = new Player(nickname, playerId, userId, isAI, score, totalGames, wins);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return player;
    }

    public Player getPlayerByIsAI() {
        String query = "SELECT player_id, user_id, nickname, score, is_ai, total_games, wins FROM player WHERE is_ai = 1";
        Player player = null;

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int playerId = rs.getInt("player_id");
                int userId = rs.getInt("user_id");
                String nickname = rs.getString("nickname");
                int score = rs.getInt("score");
                int isAI = rs.getInt("is_ai");
                int totalGames = rs.getInt("total_games");
                int wins = rs.getInt("wins");

                player = new Player(nickname, playerId, userId, isAI, score, totalGames, wins);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return player;
    }

    public Player getPlayerByPlayerId(int userId) {
        String query = "SELECT player_id, nickname, score, is_ai, total_games, wins FROM player WHERE player_id = ?";
        Player player = null;

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int playerId = rs.getInt("player_id");
                String nickname = rs.getString("nickname");
                int score = rs.getInt("score");
                int isAI = rs.getInt("is_ai");
                int totalGames = rs.getInt("total_games");
                int wins = rs.getInt("wins");

                player = new Player(nickname, playerId, userId, isAI, score, totalGames, wins);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return player;
    }

    public List<Player> getAllPlayers() {
        String query = "SELECT player_id, user_id, nickname, score, is_ai, total_games, wins FROM player";
        List<Player> players = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int playerId = rs.getInt("player_id");
                int userId = rs.getInt("user_id");
                String nickname = rs.getString("nickname");
                int score = rs.getInt("score");
                int isAI = rs.getInt("is_ai");
                int totalGames = rs.getInt("total_games");
                int wins = rs.getInt("wins");

                players.add(new Player(nickname, userId, playerId, isAI, score, totalGames, wins));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return players;
    }
}