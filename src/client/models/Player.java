package client.models;

import java.io.Serial;
import java.io.Serializable;

public class Player implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String nickname;
    private int playerId;
    private int userId;
    private int score;
    private int isAI;
    private int totalGames;
    private int wins;

    public Player(String nickname, int playerId, int userId, int isAI, int score, int totalGames, int wins) {
        this.nickname = nickname;
        this.playerId = playerId;
        this.userId = userId;
        this.isAI = isAI;
        this.score = score;
        this.totalGames = totalGames;
        this.wins = wins;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getIsAI() {
        return isAI;
    }

    public void setIsAI(int isAI) {
        this.isAI = isAI;
    }

    public int getTotalGames() {
        return totalGames;
    }

    public void setTotalGames(int totalGames) {
        this.totalGames = totalGames;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public void updateTotalGames() {
        this.totalGames++;
    }

    public void incrementWins() {
        this.wins++;
    }
}