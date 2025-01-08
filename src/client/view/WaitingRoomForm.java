package client.view;

import client.models.User;
import client.models.Player;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class WaitingRoomForm extends JFrame {
    private JButton exitButton;
    private User user;
    private Player player;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private volatile boolean isRunning = true;
    private String roomName;
    private HomeClient homeFrame;

    public WaitingRoomForm(User user, Player player, Socket socket, PrintWriter out, BufferedReader in, String roomName, HomeClient homeClient) {
        this.user = user;
        this.player = player;
        this.socket = socket;
        this.out = out;
        this.in = in;
        this.roomName = roomName;
        this.homeFrame = homeClient;

        if (homeFrame != null) {
            homeFrame.setVisible(false);
        }

        setTitle("Phòng Chờ " + roomName);
        setSize(500, 450);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ImageIcon sendIconWaiting = new ImageIcon(getClass().getResource("/client/image/waiting-room.png"));
        JLabel labelwaiting =  new JLabel(sendIconWaiting);

        JLabel labelRoomName = new JLabel("Bạn đang ở trong phòng chờ đối thủ: " + roomName);
        labelRoomName.setFont(new Font("Monospaced", Font.ITALIC, 16));

        ImageIcon IconOut = new ImageIcon(getClass().getResource("/client/image/logout.png"));
        exitButton = new JButton("THOÁT PHÒNG CHỜ");
        exitButton.setBackground(Color.RED);
        exitButton.setIcon(IconOut);
        exitButton.setForeground(Color.WHITE);

        exitButton.addActionListener(e -> {
            try {
                if (roomName == null || roomName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tên phòng không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                out.println("EXIT_ROOM");
                out.println(roomName);
                out.println(user.getId());

                stopWaitingRoom();

                if (homeFrame != null) {
                    homeFrame.setVisible(true);
                    homeFrame.isRunning = true;
                    homeFrame.startCheckInfoPlayer(user, player);
                }

                dispose();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Đã có lỗi xảy ra khi thoát phòng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(labelwaiting, BorderLayout.CENTER);
        panel.add(labelRoomName, BorderLayout.NORTH);
        panel.add(exitButton, BorderLayout.SOUTH);

        add(panel);

        startWaitingForOpponent();
    }

    public void startWaitingForOpponent() {
        Thread waitingThread = new Thread(() -> {
            try {
                while (isRunning) {
                    String response = in.readLine();
                    System.out.println(response);

                    if (response.startsWith("START_GAME:")) {
                        String roomNameCheck = response.substring("START_GAME:".length()).trim();

                        stopWaitingRoom();
                        homeFrame.isRunning = false;
                        dispose();
                        SwingUtilities.invokeLater(() -> {
                            new CaroGameUI(user, socket, out, in, roomNameCheck, homeFrame);
                            JOptionPane.showMessageDialog(this, "Đã tìm thấy đối thủ của bạn, bạn là người đi trước!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                        });
                        break;
                    }

                    Thread.sleep(300);
                }
            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            }
        });

        waitingThread.start();
    }

    public void stopWaitingRoom() {
        isRunning = false;
    }
}