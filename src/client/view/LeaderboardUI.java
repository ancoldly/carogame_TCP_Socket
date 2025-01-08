package client.view;

import client.models.Player;
import client.models.User;
import server.authentication.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Comparator;

public class LeaderboardUI extends JFrame {
    private UserService userService;
    private User user;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private JFrame homeFrame;

    public LeaderboardUI(User user, Socket socket, PrintWriter out, BufferedReader in, JFrame homeFrame) {
        this.user = user;
        this.socket = socket;
        this.out = out;
        this.in = in;
        this.homeFrame = homeFrame;
        this.userService = new UserService();

        setTitle("Bảng xếp hạng ELO");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(230, 230, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("BẢNG XẾP HẠNG ELO", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(244, 4, 4)); // Màu chữ đỏ
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        mainPanel.add(titleLabel, BorderLayout.NORTH);


        List<Player> players = userService.getAllPlayers();
        players.sort(Comparator.comparingInt(Player::getScore).reversed());

        String[] columnNames = {"Hạng", "Nickname", "ELO", "Tổng trận", "Thắng"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        int rank = 1;
        for (Player player : players) {
            tableModel.addRow(new Object[]{
                    rank++,
                    player.getNickname(),
                    player.getScore(),
                    player.getTotalGames(),
                    player.getWins()
            });
        }

        JTable table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setFillsViewportHeight(true);
        table.setBackground(new Color(240, 255, 240)); // Màu nền nhẹ cho bảng
        table.setBorder(BorderFactory.createLineBorder(new Color(37, 246, 126), 2));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(37, 246, 126), 2));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton backButton = new JButton("Quay lại");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setBackground(new Color(24, 117, 214));
        backButton.setForeground(Color.WHITE); // Màu chữ nút
        backButton.setBorder(BorderFactory.createLineBorder(new Color(255, 150, 0), 2));

        backButton.addActionListener(e -> {
            homeFrame.setVisible(true);
            this.dispose();
        });

        mainPanel.add(backButton, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
}
