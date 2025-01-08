package server.connectDB;

import java.sql.*;

public class ConnectMySQL {
    private static String DB_URL = "jdbc:mysql://172.20.10.2:3306/carogame";
    private static String USER_NAME = "root";
    private static String PASSWORD = "";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, USER_NAME, PASSWORD);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
        }
        return conn;
    }

    public static ResultSet executeSelect(String sqlQuery) {
        ResultSet rs = null;
        try {
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
            rs = pstmt.executeQuery();
            conn.close();
        } catch (SQLException ex) {
            System.out.println("Lỗi thực hiện lệnh truy vấn SQL");
            System.out.println("Câu lệnh của bạn: " + sqlQuery);
            System.out.println("Lỗi chi tiết: " + ex.getMessage());
        }
        return rs;
    }

    public static int executeUpdate(String sqlQuery) {
        int rowsAffected = 0;
        try {
            Connection conn = getConnection();
            Statement stm = conn.createStatement();
            rowsAffected = stm.executeUpdate(sqlQuery);
            conn.close();
        } catch (SQLException ex) {
            System.out.println("Lỗi thực hiện lệnh truy vấn SQL");
            System.out.println("Câu lệnh của bạn: " + sqlQuery);
            System.out.println("Lỗi chi tiết: " + ex.getMessage());
        }
        return rowsAffected;
    }

    public static void main(String[] args) {
        Connection conn = getConnection();
    }
}
