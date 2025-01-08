    package client.models;

    public class Room {
        private int id;
        private String roomName;
        private String password;
        private String status;
        private User player1;
        private User player2;
        private String createdAt;
        private String updatedAt;

        public Room(int id, String roomName, String password, String status, User player1, User player2, String createdAt, String updatedAt) {
            this.id = id;
            this.roomName = roomName;
            this.password = password;
            this.status = status;
            this.player1 = player1;
            this.player2 = player2;
            this.createdAt = createdAt;
            this.updatedAt = createdAt;
        }

        public boolean hasPassword() {
            return password != null && !password.isEmpty();
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getRoomName() {
            return roomName;
        }

        public void setRoomName(String roomName) {
            this.roomName = roomName;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public User getPlayer1() {
            return player1;
        }

        public void setPlayer1(User player1) {
            this.player1 = player1;
        }

        public User getPlayer2() {
            return player2;
        }

        public void setPlayer2(User player2) {
            this.player2 = player2;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

