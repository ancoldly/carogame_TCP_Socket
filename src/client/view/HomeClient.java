package client.view;

import client.authentication.Login;
import client.models.Player;
import client.models.User;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;


public class HomeClient extends JFrame {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    public volatile boolean isRunning = true;
    private JLabel nickname;
    private JLabel totalgame;
    private JLabel totalwins;
    private JLabel ratewins;
    private JLabel coregames;
    private JTextArea chatArea;
    private JTextField chatInputField;
    private JButton sendButton;

    public HomeClient(User user, Player player, Socket socket, PrintWriter out, BufferedReader in) {
        this.socket = socket;
        this.out = out;
        this.in = in;

        setTitle("Home Client Caro Game");
        setIconImage(Toolkit.getDefaultToolkit().getImage(HomeClient.class.getResource("/client/image/tic-tac-toe.png")));
        setSize(1000, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Container container = getContentPane();
        container.setLayout(new BorderLayout());

        JPanel userPanel = new JPanel();
        userPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        userPanel.setBackground(new Color(198, 226, 255));

        JLabel avatarLabel = new JLabel();
        ImageIcon avatarIcon = new ImageIcon(Toolkit.getDefaultToolkit().createImage(HomeClient.class.getResource(user.getAvatar())));
        avatarLabel.setIcon(createCircularImage(avatarIcon.getImage(), 70));

        JLabel nameLabel = new JLabel(user.getUsername().toUpperCase());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(Color.BLACK);

        JButton logout = new JButton();
        logout.setBorderPainted(false);
        logout.setContentAreaFilled(false);
        logout.setFocusPainted(false);
        logout.setOpaque(false);
        logout.setIcon(new ImageIcon(Toolkit.getDefaultToolkit().createImage(HomeClient.class.getResource("/client/image/logout.png"))));

        logout.addActionListener(e -> {
            handleLogout(user);
        });

        JButton resetplayer = new JButton();
        resetplayer.setBorderPainted(false);
        resetplayer.setContentAreaFilled(false);
        resetplayer.setFocusPainted(false);
        resetplayer.setOpaque(false);
        resetplayer.setIcon(new ImageIcon(Toolkit.getDefaultToolkit().createImage(HomeClient.class.getResource("/client/image/reset.png"))));

        resetplayer.addActionListener(e -> {
            out.println("CHECK_PLAYER");
            out.println(player.getPlayerId());
        });

        userPanel.add(avatarLabel);
        userPanel.add(Box.createHorizontalStrut(10));
        userPanel.add(nameLabel);
        userPanel.add(logout);
        userPanel.add(resetplayer);

        JLabel titleLabel = new JLabel("WELCOME TO THE CARO GAME XO", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 18));

        JPanel infouser = new JPanel();
        infouser.setLayout(new GridLayout(2, 3, 30, 30));
        infouser.setBackground(new Color(245, 217, 255));
        infouser.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(37, 246, 126), 3, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        nickname = new JLabel("Nick name: " + player.getNickname());
        nickname.setFont(new Font("Arial", Font.BOLD, 14));
        totalgame = new JLabel("Số ván chơi: " + player.getTotalGames());
        totalgame.setFont(new Font("Arial", Font.BOLD, 14));
        totalwins = new JLabel("Số ván thắng: " + player.getWins());
        totalwins.setFont(new Font("Arial", Font.BOLD, 14));
        int totalGames = player.getTotalGames();
        double winRate = 0.0;

        String formattedWinRate = null;
        if (totalGames != 0) {
            winRate = (double) player.getWins() / totalGames * 100;
            formattedWinRate = String.format("%.2f", winRate);
        } else {
            winRate = 0.0;
        }

        ratewins = new JLabel("Tỉ lệ thắng: " + formattedWinRate + "%");
        ratewins.setFont(new Font("Arial", Font.BOLD, 14));

        coregames = new JLabel("ELO: " + player.getScore());
        coregames.setFont(new Font("Arial", Font.BOLD, 14));
        ImageIcon sendIconRank = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/ranking.png")));
        JButton leaderboardButton = new JButton("Bảng xếp hạng");
        leaderboardButton.setIcon(sendIconRank);
        leaderboardButton.addActionListener(e -> openLeaderboardUI(user));
        leaderboardButton.setFont(new Font("Arial", Font.BOLD, 14));
        leaderboardButton.setBackground(new Color(24, 117, 214));
        leaderboardButton.setForeground(Color.WHITE);

        infouser.add(nickname);
        infouser.add(totalgame);
        infouser.add(totalwins);
        infouser.add(ratewins);
        infouser.add(coregames);
        infouser.add(leaderboardButton);

        JPanel flowinfouser = new JPanel();
        flowinfouser.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        flowinfouser.setBackground(new Color(198, 226, 255));
        flowinfouser.add(userPanel);
        flowinfouser.add(infouser);

        JLabel imageLabel = new JLabel();
        ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/tic-tac.png"))); // Đảm bảo đường dẫn hình ảnh đúng
        imageLabel.setIcon(icon);

        JPanel flowTitle = new JPanel();
        flowTitle.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        flowTitle.setBackground(new Color(198, 226, 255));
        flowTitle.add(imageLabel);
        flowTitle.add(titleLabel);

        JPanel northPanel = new JPanel();
        northPanel.setLayout(new GridLayout(2, 1, 5, 5));
        northPanel.add(flowTitle);
        northPanel.add(flowinfouser);
        northPanel.setBackground(new Color(198, 226, 255));

        container.add(northPanel, BorderLayout.NORTH);

        JPanel FlowCenter = new JPanel();
        FlowCenter.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(2, 2, 30, 30));
        buttonPanel.setBackground(new Color(255, 193, 193));

        ImageIcon sendIconQuick = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/fast-time.png")));  // Đảm bảo đường dẫn đúng
        ImageIcon sendIconJoin = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/join.png")));  // Đảm bảo đường dẫn đúng
        ImageIcon sendIconCreate = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/box.png")));  // Đảm bảo đường dẫn đúng
        ImageIcon sendIconFind = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/research.png")));  // Đảm bảo đường dẫn đúng

        JButton quickPlayButton = new JButton("Chơi nhanh");
        quickPlayButton.setIcon(sendIconQuick);
        quickPlayButton.setBackground(new Color(255, 193, 193));
        quickPlayButton.addActionListener(e -> openQuickPlayForm(user));
        JButton joinRoomButton = new JButton("Vào phòng");
        joinRoomButton.setIcon(sendIconJoin);
        joinRoomButton.setBackground(new Color(255, 193, 193));
        joinRoomButton.addActionListener(e -> openJoinRoomDialog(user));
        JButton createRoomButton = new JButton("Tạo phòng");
        createRoomButton.setIcon(sendIconCreate);
        createRoomButton.setBackground(new Color(255, 193, 193));
        createRoomButton.addActionListener(e -> openCreateRoomForm(user));
        JButton findRoomButton = new JButton("Tìm phòng");
        findRoomButton.setIcon(sendIconFind);
        findRoomButton.setBackground(new Color(255, 193, 193));
        findRoomButton.addActionListener(e -> openFindRoomForm(user));

        buttonPanel.add(quickPlayButton);
        buttonPanel.add(joinRoomButton);
        buttonPanel.add(createRoomButton);
        buttonPanel.add(findRoomButton);

        FlowCenter.add(buttonPanel);
        FlowCenter.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 70));
        FlowCenter.setBackground(new Color(255, 193, 193));

        container.add(FlowCenter, BorderLayout.CENTER);

        chatInputField = new JTextField();
        chatInputField.setBackground(new Color(255, 193, 193));
        chatInputField.setPreferredSize(new Dimension(200, 40));
        sendButton = new JButton();
        ImageIcon sendIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/send-message.png")));
        sendButton.setIcon(sendIcon);
        sendButton.setBackground(new Color(255, 193, 193));
        sendButton.addActionListener(e -> {
            String message = chatInputField.getText().trim();
            if (!message.isEmpty()) {
                out.println("CHAT_MESSAGE");
                out.println(user.getId());
                out.println(message);
                out.flush();

                chatInputField.setText("");

                System.out.println(isRunning);
            }
        });

        JPanel FlowInputChat = new JPanel();
        FlowInputChat.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        FlowInputChat.add(chatInputField);
        FlowInputChat.add(sendButton);
        FlowInputChat.setBackground(new Color(255, 193, 193));

        chatArea = new JTextArea(10, 30);
        chatArea.setBackground(new Color(0, 0, 0));
        chatArea.setForeground(Color.WHITE);
        chatArea.setFont(new Font("Arial", Font.BOLD, 14));
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setMargin(new Insets(10, 20, 10, 10));
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBackground(new Color(255, 193, 193));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(255, 225, 82), 3, true));

        JPanel chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.add(scrollPane);
        chatPanel.add(FlowInputChat);
        chatPanel.setBackground(new Color(255, 193, 193));

        container.add(chatPanel, BorderLayout.WEST);

        startCheckInfoPlayer(user, player);
    }

    private void openFindRoomForm(User user) {
        SwingUtilities.invokeLater(() -> {
            FindRoomUI findRoomUI = new FindRoomUI(user, socket, out, in, this);
            findRoomUI.setVisible(true);
        });
    }

    private void openLeaderboardUI(User user) {
        SwingUtilities.invokeLater(() -> {
            LeaderboardUI leaderboardUI = new LeaderboardUI(user, socket, out, in, this);
            leaderboardUI.setVisible(true);
        });
    }

    private void openQuickPlayForm(User user) {
        out.println("QUICK_PLAY");
        out.println(user.getId());
    }

    private void openCreateRoomForm(User user) {
        int option = JOptionPane.showConfirmDialog(this, "Bạn có muốn tạo phòng có mật khẩu?", "Tạo phòng", JOptionPane.YES_NO_OPTION);

        try {
            if (option == JOptionPane.YES_OPTION) {
                JPasswordField passwordField = new JPasswordField();
                int passwordOption = JOptionPane.showConfirmDialog(this, passwordField, "Nhập mật khẩu phòng", JOptionPane.OK_CANCEL_OPTION);

                if (passwordOption == JOptionPane.OK_OPTION) {
                    String password = new String(passwordField.getPassword());

                    out.println("CREATE_ROOM");
                    out.println(user.getId());
                    out.println(password);
                } else {
                    return;
                }
            } else {
                out.println("CREATE_ROOM");
                out.println(user.getId());
                out.println("");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Đã có lỗi xảy ra khi tạo phòng.");
        }
    }

    public void openJoinRoomDialog(User user) {
        JTextField roomNameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);

        Font labelFont = new Font("Arial", Font.BOLD, 14);
        Font textFieldFont = new Font("Arial", Font.PLAIN, 14);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(89, 218, 145));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel roomNameLabel = new JLabel("Nhập tên phòng:");
        roomNameLabel.setFont(labelFont);
        roomNameField.setFont(textFieldFont);
        roomNameField.setBorder(BorderFactory.createLineBorder(new Color(37, 246, 126), 2));

        JLabel passwordLabel = new JLabel("Nhập mật khẩu:");
        passwordLabel.setFont(labelFont);
        passwordField.setFont(textFieldFont);
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(37, 246, 126), 2));

        JLabel notePass = new JLabel("Nếu phòng không có mật khẩu thì vui lòng để trống!");
        notePass.setFont(new Font("Arial", Font.ITALIC, 14));

        JLabel title = new JLabel("     THÔNG TIN VÀO PHÒNG");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        ImageIcon Icontitle = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/meeting.png")));
        title.setIcon(Icontitle);

        panel.add(title);
        panel.add(Box.createVerticalStrut(15));
        panel.add(roomNameLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(roomNameField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(passwordLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(notePass);

        int option = JOptionPane.showConfirmDialog(this, panel, "Vào phòng", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String roomName = roomNameField.getText();
            String password = new String(passwordField.getPassword());
            joinRoom(user, roomName, password);
        }
    }

    private void joinRoom(User user, String roomName, String password) {
        out.println("FIND_ROOM");
        out.println(roomName);
        out.println(password);
        out.println(user.getId());
        out.flush();
    }

    public void stopHome() {
        isRunning = false;
    }

    public void startCheckInfoPlayer(User user, Player player) {
        Thread checkInfoPlayer = new Thread(() -> {
            try {
                while (isRunning) {
                    String response = in.readLine();
                    System.out.println("Server response: " + response);
                    System.out.println(isRunning);

                    if (response != null && !response.isEmpty()) {
                        if (response.startsWith("START_GAME:")) {
                            String roomName = response.substring("START_GAME:".length()).trim();

                            stopHome();

                            SwingUtilities.invokeLater(() -> {
                                new CaroGameUI(user, socket, out, in, roomName, this);
                                JOptionPane.showMessageDialog(this, "Đã tìm thấy đối thủ của bạn, bạn là người đi sau!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                            });
                        } else if (response.equals("Phòng này không có mật khẩu. Không cần nhập mật khẩu.") ||
                                response.equals("Mật khẩu không đúng") ||
                                response.equals("Phòng không tồn tại")) {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(this, response, "Lỗi", JOptionPane.ERROR_MESSAGE);
                            });
                        } else if(response.startsWith("NO_ROOM_WAITING")) {
                            String roomName = in.readLine();

                            stopHome();

                            JOptionPane.showMessageDialog(this, "Không có phòng nào đang chờ, hệ thống sẽ tự tạo cho bạn 1 phòng!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                            SwingUtilities.invokeLater(() -> {
                                WaitingRoomForm waitingRoom = new WaitingRoomForm(user, player, socket, out, in, roomName, this);
                                waitingRoom.setVisible(true);
                            });
                        } else if (response.startsWith("CHAT_MESSAGE")) {
                            int userId = Integer.parseInt(in.readLine());
                            String username = in.readLine();
                            String message = in.readLine();

                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String currentTime = sdf.format(new Date());

                            String formattedMessage = "";
                            if(userId == user.getId()) {
                                formattedMessage = "Bạn: " + message + "\n" + currentTime;
                            } else {
                                formattedMessage = username + "(" + userId + ")" + " : " + message + "\n" + currentTime;
                            }

                            String finalFormattedMessage = formattedMessage;
                            SwingUtilities.invokeLater(() -> {
                                chatArea.append(finalFormattedMessage + "\n");
                            });
                        } else if (response.startsWith("Room_")) {
                            String roomName = response;

                            stopHome();

                            JOptionPane.showMessageDialog(this, "Tạo phòng thành công, bạn sẽ vào phòng chờ!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);

                            SwingUtilities.invokeLater(() -> {
                                WaitingRoomForm waitingRoom = new WaitingRoomForm(user, player, socket, out, in, roomName, this);
                                waitingRoom.setVisible(true);
                            });
                        } else if (response.startsWith("SUCCESS_INFO")) {
                            String[] playerInfo = response.substring("SUCCESS_INFO:".length()).split(":");
                            String nicknameUser = playerInfo[1];
                            int score = Integer.parseInt(playerInfo[2]);
                            int totalGames = Integer.parseInt(playerInfo[3]);
                            int wins = Integer.parseInt(playerInfo[4]);
                            int isAI = Integer.parseInt(playerInfo[5]);

                            player.setNickname(nicknameUser);
                            player.setScore(score);
                            player.setTotalGames(totalGames);
                            player.setWins(wins);
                            player.setIsAI(isAI);

                            SwingUtilities.invokeLater(() -> {
                                nickname.setText("Nick name: " + player.getNickname());
                                totalgame.setText("Số ván chơi: " + player.getTotalGames());
                                totalwins.setText("Số ván thắng: " + player.getWins());

                                int totalGamesUpdate = player.getTotalGames();
                                double winRate = 0.0;
                                if (totalGamesUpdate != 0) {
                                    winRate = (double) player.getWins() / totalGamesUpdate * 100;
                                }
                                ratewins.setText("Tỉ lệ thắng: " + String.format("%.2f", winRate) + "%");

                                coregames.setText("ELO: " + player.getScore());
                            });
                        } else if(response.startsWith("USER_LOGIN")) {
                            int userId = Integer.parseInt(in.readLine());
                            String username = in.readLine();

                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String currentTime = sdf.format(new Date());

                            String formattedMessage = username + "(" + userId + ")" + " : " + "đã online." + "\n" + currentTime;

                            SwingUtilities.invokeLater(() -> {
                                chatArea.append(formattedMessage + "\n");
                            });
                        } else if ("SUCCESS_LOGOUT".equals(response)) {
                            stopHome();
                            openLoginForm();
                            dispose();
                            System.out.println("User logged out successfully.");
                        }
                    }

                    Thread.sleep(300);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        checkInfoPlayer.start();
    }

    private ImageIcon createCircularImage(Image img, int size) {
        BufferedImage bimg = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = bimg.createGraphics();
        g2d.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, size, size));
        g2d.drawImage(img, 0, 0, size, size, null);

        g2d.setColor(new Color(244, 4, 4));
        g2d.setStroke(new BasicStroke(5));
        g2d.draw(new java.awt.geom.Ellipse2D.Float(0, 0, size, size));
        g2d.dispose();
        return new ImageIcon(bimg);
    }

    private void handleLogout(User user) {
        try {
            if (out != null) {
                out.println("LOGOUT");
                out.println(user.getId());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openLoginForm() {
        this.dispose();
        Login login = new Login(socket, out, in);
        login.setVisible(true);
    }
}
