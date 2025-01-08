package client.models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class User {
    private int id;
    private String email;
    private String username;
    private String password;
    private String avatar;
    private String createdAt;

    public User() {
    }

    public User(int id, String email, String username, String password, String avatar) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.password = password;
        this.avatar = avatar;
        this.createdAt = getCurrentDate();
    }

    public User(int id) {
        this.id = id;
    }

    private String getCurrentDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return LocalDate.now().format(formatter);
    }

    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
