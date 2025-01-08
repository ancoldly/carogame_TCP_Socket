package client.models;

public class MoveOn {
    private int id;
    private int x;
    private int y;
    private int playerId;
    private String roomName;
    private long timestamp;

    public MoveOn(int x, int y, int playerId, String roomName) {
        this.x = x;
        this.y = y;
        this.playerId = playerId;
        this.roomName = roomName;
        this.timestamp = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getRoomName() {
        return roomName;
    }

    public long getTimestamp() {
        return timestamp;
    }
}



