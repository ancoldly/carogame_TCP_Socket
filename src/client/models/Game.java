package client.models;

public class Game {

    private int gameId;
    private int player1Id;
    private int player2Id;
    private int winnerId;

    public Game() {

    }

    public Game(int gameId, int player1Id, int player2Id, Integer winnerId) {
        this.gameId = gameId;
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.winnerId = winnerId;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public int getPlayer1Id() {
        return player1Id;
    }

    public void setPlayer1Id(int player1Id) {
        this.player1Id = player1Id;
    }

    public int getPlayer2Id() {
        return player2Id;
    }

    public void setPlayer2Id(int player2Id) {
        this.player2Id = player2Id;
    }

    public Integer getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(int winnerId) {
        this.winnerId = winnerId;
    }

    @Override
    public String toString() {
        return "Game{" +
                "gameId=" + gameId +
                ", player1Id=" + player1Id +
                ", player2Id=" + player2Id +
                ", winnerId=" + winnerId +
                '}';
    }
}
