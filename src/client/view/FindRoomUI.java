package client.view;

import client.models.Room;
import client.models.User;
import server.service.RoomService;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class FindRoomUI extends JFrame {
    private RoomService roomService;
    private User user;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private JFrame homeFrame;

    public FindRoomUI(User user, Socket socket, PrintWriter out, BufferedReader in, HomeClient homeClient) {
        this.user = user;
        this.socket = socket;
        this.out = out;
        this.in = in;
        this.homeFrame = homeClient;
        this.roomService = new RoomService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Tìm phòng");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(230, 230, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("DANH SÁCH PHÒNG CHỜ", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(244, 4, 4));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columnNames = {"Tên phòng", "Trạng thái", "Mật khẩu"};
        List<Room> rooms = roomService.getAvailableRooms();
        String[][] data = rooms.stream()
                .map(room -> new String[]{
                        room.getRoomName(),
                        room.getStatus(),
                        (room.getPassword() == null || room.getPassword().isEmpty()) ? "Không" : "Có"
                })
                .toArray(String[][]::new);

        JTable roomTable = new JTable(data, columnNames);
        roomTable.setFillsViewportHeight(true);
        roomTable.setBorder(BorderFactory.createLineBorder(new Color(37, 246, 126), 2));
        roomTable.setBackground(new Color(240, 255, 240));

        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(37, 246, 126), 2));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton joinRoomButton = new JButton("Tham gia phòng");
        joinRoomButton.setFont(new Font("Arial", Font.BOLD, 14));
        joinRoomButton.setBackground(new Color(24, 117, 214));
        joinRoomButton.setForeground(Color.WHITE); // Màu chữ nút
        ImageIcon sendIconJoin = new ImageIcon(getClass().getResource("/client/image/join.png"));
        joinRoomButton.setIcon(sendIconJoin);
        joinRoomButton.setBorder(BorderFactory.createLineBorder(new Color(255, 150, 0), 2));
        joinRoomButton.addActionListener(e -> joinRoom(roomTable, rooms, socket, out, in));

        mainPanel.add(joinRoomButton, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void joinRoom(JTable roomTable, List<Room> rooms, Socket socket, PrintWriter out, BufferedReader in) {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phòng để tham gia.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Room selectedRoom = rooms.get(selectedRow);
        if (selectedRoom.getPassword() != null && !selectedRoom.getPassword().isEmpty()) {
            String password = JOptionPane.showInputDialog(this, "Nhập mật khẩu của phòng:");
            if (password == null || !password.equals(selectedRoom.getPassword())) {
                JOptionPane.showMessageDialog(this, "Mật khẩu không đúng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        out.println("JOIN_ROOM");
        out.println(selectedRoom.getRoomName());
        out.println(selectedRoom.getPassword() != null ? selectedRoom.getPassword() : "");
        out.println(user.getId());
        out.flush();

        dispose();
    }
}
