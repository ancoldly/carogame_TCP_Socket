package client.view;

import client.models.Player;
import client.models.Room;
import client.models.User;
import server.authentication.UserService;
import server.service.RoomService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

public class CaroGameUI extends JFrame {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String roomName;
    private HomeClient homeFrame;
    private volatile boolean isRunning = true;
    private JButton[][] cells = new JButton[18][18];
    private JLabel lblScore;
    private JLabel lblTime;
    private int player1Wins = 0;
    private int player2Wins = 0;
    private int player1Total = 0;
    private int player2Total = 0;
    private int player1TotalWins = 0;
    private int player2TotalWins = 0;
    private boolean isGameOver = false;
    private boolean isGameActive = true;
    private JLabel lblYourGames;
    private JLabel lblYourWins;
    private JLabel lblOpponentGames;
    private JLabel lblOpponentWins;
    private JTextArea chatArea;
    private JTextField chatInputField;
    private JButton sendButton;

    public CaroGameUI(User user, Socket socket, PrintWriter out, BufferedReader in, String roomName, HomeClient homeClient) {
        this.socket = socket;
        this.out = out;
        this.in = in;
        this.roomName = roomName;
        this.homeFrame = homeClient;

        setTitle("Caro Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 830);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        RoomService roomService = new RoomService();
        Room room = roomService.findRoomByName(roomName);

        UserService userService = new UserService();
        Player player1 = userService.getPlayerByUserId(room.getPlayer1().getId());
        Player player2 = userService.getPlayerByUserId(room.getPlayer2().getId());

        if (homeFrame != null) {
            homeFrame.setVisible(false);
        }

        JPanel playerInfoPanel = new JPanel();
        playerInfoPanel.setLayout(new BoxLayout(playerInfoPanel, BoxLayout.Y_AXIS));
        playerInfoPanel.setPreferredSize(new Dimension(350, 0));
        playerInfoPanel.setBackground(new Color(255, 193, 193));

        String playerSymbol;
        String opponentSymbol;

        if (user.getId() == player1.getUserId()) {
            playerSymbol = "X";
            opponentSymbol = "O";
        } else {
            playerSymbol = "O";
            opponentSymbol = "X";
        }

        JButton btnExit = new JButton("Thoát");
        btnExit.setBackground(Color.GREEN);
        btnExit.setForeground(Color.WHITE);
        btnExit.addActionListener(e -> {
            if(user.getId() == player1.getUserId()) {
                out.println("OUT_ROOM");
                out.println(roomName);
                out.println(user.getId());

                stopCountdown();
                stopCaroGameUI();

                if (homeFrame != null) {
                    homeFrame.setVisible(true);
                    homeFrame.isRunning = true;
                    homeFrame.startCheckInfoPlayer(user, player1);
                }

            } else if (user.getId() == player2.getUserId()) {
                out.println("OUT_ROOM");
                out.println(roomName);
                out.println(user.getId());

                stopCountdown();
                stopCaroGameUI();

                if (homeFrame != null) {
                    homeFrame.setVisible(true);
                    homeFrame.isRunning = true;
                    homeFrame.startCheckInfoPlayer(user, player2);
                }
            }

            dispose();
        });

        lblTime = new JLabel();
        lblTime.setFont(new Font("Monospaced", Font.BOLD, 16));

        JLabel lblPlayerInfo = new JLabel("Bạn là: " + playerSymbol);
        lblPlayerInfo.setFont(new Font("Monospaced", Font.BOLD, 16));
        JLabel lblOpponentInfo = new JLabel("Đối thủ là: " + opponentSymbol);
        lblOpponentInfo.setFont(new Font("Monospaced", Font.BOLD, 16));

        JPanel yourInfoPanel = new JPanel();
        yourInfoPanel.setLayout(new BoxLayout(yourInfoPanel, BoxLayout.Y_AXIS));
        JLabel lbYour = new JLabel("      Info Your      ");
        lbYour.setBackground(Color.GRAY);
        lbYour.setOpaque(true);
        lbYour.setBorder(new EmptyBorder(10, 10, 10, 10));
        lbYour.setFont(new Font("Arial", Font.BOLD, 18));
        lbYour.setForeground(Color.WHITE);
        yourInfoPanel.setBackground(new Color(255, 193, 193));

        Player currentPlayer = (user.getId() == player1.getUserId()) ? player1 : player2;

        JLabel lblYourNickname = new JLabel("Nickname: " + currentPlayer.getNickname());
        lblYourNickname.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblYourGames = new JLabel("Số ván chơi: " + currentPlayer.getTotalGames());
        lblYourGames.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblYourWins = new JLabel("Số ván thắng: " + currentPlayer.getWins());
        lblYourWins.setFont(new Font("Monospaced", Font.BOLD, 16));
        yourInfoPanel.add(lbYour);
        yourInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        yourInfoPanel.add(lblPlayerInfo);
        yourInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        yourInfoPanel.add(lblYourNickname);
        yourInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        yourInfoPanel.add(lblYourGames);
        yourInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        yourInfoPanel.add(lblYourWins);

        JPanel opponentInfoPanel = new JPanel();
        opponentInfoPanel.setLayout(new BoxLayout(opponentInfoPanel, BoxLayout.Y_AXIS));
        JLabel lbcompetitor = new JLabel("Info Competitor");
        lbcompetitor.setBackground(Color.GRAY);
        lbcompetitor.setOpaque(true);
        lbcompetitor.setBorder(new EmptyBorder(10, 10, 10, 10));
        lbcompetitor.setFont(new Font("Arial", Font.BOLD, 18));
        lbcompetitor.setForeground(Color.WHITE);
        opponentInfoPanel.setBackground(new Color(255, 193, 193));

        Player opponentPlayer = (user.getId() == player1.getUserId()) ? player2 : player1;

        JLabel lblOpponentNickname = new JLabel("Nickname: " + opponentPlayer.getNickname());
        lblOpponentNickname.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblOpponentGames = new JLabel("Số ván chơi: " + opponentPlayer.getTotalGames());
        lblOpponentGames.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblOpponentWins = new JLabel("Số ván thắng: " + opponentPlayer.getWins());
        lblOpponentWins.setFont(new Font("Monospaced", Font.BOLD, 16));
        opponentInfoPanel.add(lbcompetitor);
        opponentInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        opponentInfoPanel.add(lblOpponentInfo);
        opponentInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        opponentInfoPanel.add(lblOpponentNickname);
        opponentInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        opponentInfoPanel.add(lblOpponentGames);
        opponentInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        opponentInfoPanel.add(lblOpponentWins);

        JLabel lblRoom = new JLabel(roomName);
        lblRoom.setFont(new Font("Monospaced", Font.BOLD, 18));
        lblRoom.setForeground(Color.RED);

        JLabel userCreateRoom = new JLabel("Room owner: "+ player1.getNickname());
        userCreateRoom.setFont(new Font("Monospaced", Font.BOLD, 14));
        userCreateRoom.setForeground(Color.RED);

        playerInfoPanel.add(lblTime);
        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        playerInfoPanel.add(yourInfoPanel);
        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        playerInfoPanel.add(opponentInfoPanel);
        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        playerInfoPanel.add(lblRoom);
        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        playerInfoPanel.add(userCreateRoom);

        JPanel chatPanel = new JPanel();
        chatPanel.setLayout(new BorderLayout());

        chatArea = new JTextArea();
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
        chatPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout());
        chatInputField = new JTextField();
        chatInputField.setBackground(new Color(255, 193, 193));
        chatInputField.setPreferredSize(new Dimension(200, 40));
        ImageIcon sendIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/send-message.png")));
        sendButton = new JButton("Gửi");
        sendButton.setIcon(sendIcon);
        sendButton.setBackground(new Color(255, 193, 193));
        sendButton.addActionListener(e -> {
            String message = chatInputField.getText().trim();
            if (!message.isEmpty()) {
                out.println("MESSAGE_ROOM");
                out.println(roomName);
                out.println(user.getId());
                out.println(message);
                out.flush();

                chatInputField.setText("");

                System.out.println(isRunning);
            }
        });

        inputPanel.add(chatInputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        playerInfoPanel.add(chatPanel);

        add(playerInfoPanel, BorderLayout.WEST);

        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BorderLayout());
        statusPanel.setBackground(new Color(255, 193, 193));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblStatus = new JLabel();
        lblStatus.setForeground(Color.RED);
        lblStatus.setFont(new Font("Arial", Font.BOLD, 16));
        lblStatus.setHorizontalAlignment(SwingConstants.LEFT);

        lblScore = new JLabel("X  0 - 0  O");
        lblScore.setFont(new Font("Arial", Font.BOLD, 16));
        lblScore.setHorizontalAlignment(SwingConstants.CENTER);

        statusPanel.add(lblStatus, BorderLayout.WEST);
        statusPanel.add(lblScore, BorderLayout.CENTER);
        statusPanel.add(btnExit, BorderLayout.EAST);

        add(statusPanel, BorderLayout.NORTH);

        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(18, 18));
        boardPanel.setBackground(new Color(8, 116, 232));
        boardPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        for (int i = 0; i < 18; i++) {
            for (int j = 0; j < 18; j++) {
                cells[i][j] = new JButton();
                cells[i][j].setPreferredSize(new Dimension(40, 40));
                cells[i][j].setBackground(new Color(182, 255, 208));
                cells[i][j].setBorder(BorderFactory.createLineBorder(new Color(8, 116, 232), 1));
                boardPanel.add(cells[i][j]);

                final int x = i;
                final int y = j;

                cells[i][j].addActionListener(e -> {
                    if(user.getId() == player1.getUserId()) {

                        out.println("MOVE_ON");
                        out.println(roomName);
                        out.println(player1.getPlayerId());
                        out.println(x + "," + y);

                    } else if(user.getId() == player2.getUserId()) {

                        out.println("MOVE_ON");
                        out.println(roomName);
                        out.println(player2.getPlayerId());
                        out.println(x + "," + y);

                    }
                });
            }
        }

        if (user.getId() == player1.getUserId()) {
            playerSymbol = "X";
            lblStatus.setText("Đến lượt bạn: " + playerSymbol);
            enableBoard(true);
            startCountdown(lblTime, player1, player2);
        } else if (user.getId() == player2.getUserId()) {
            lblStatus.setText("Đang đợi đối thủ...");
            enableBoard(false);
            lblTime.setText("Đang đợi đối thủ...");
        }

        add(boardPanel, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();
        JMenu menuGame = new JMenu("Menu");
        JMenuItem exitItem = new JMenuItem("Thoát");
        exitItem.addActionListener(e -> System.exit(0));
        menuGame.add(exitItem);
        menuBar.add(menuGame);
        setJMenuBar(menuBar);

        startWaitingForOpponent(user, player1, player2, room, lblStatus);
        setVisible(true);
    }

    private Timer countdownTimer;
    private int timeLeft;

    private void startCountdown(JLabel lblTime, Player currentPlayer, Player opponentPlayer) {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }

        timeLeft = 60;

        countdownTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (timeLeft > 0) {
                    timeLeft--;
                    lblTime.setText("Thời Gian: " + String.format("00:%02d", timeLeft));
                } else {
                    countdownTimer.stop();
                    lblTime.setText("Hết thời gian.");

                    out.println("TIME_OUT");
                    out.println(roomName);
                    out.println(currentPlayer.getPlayerId());
                    out.println(opponentPlayer.getPlayerId());
                }
            }
        });

        countdownTimer.start();
    }

    private void stopCountdown() {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
    }

    private void resumeCountdown() {
        if (countdownTimer != null) {
            countdownTimer.start();
        }
    }

    private void resetCountdown(JLabel lblTime) {
        stopCountdown();
        timeLeft = 60;
        lblTime.setText("Thời Gian: 00:60");
    }

    private boolean isCountdownRunning() {
        return countdownTimer != null && countdownTimer.isRunning();
    }

    public void startWaitingForOpponent(User user, Player player1, Player player2, Room room, JLabel lblStatus) {
        Thread waitingThread = new Thread(() -> {
            try {
                while (isRunning) {
                        String response = in.readLine();
                        String roomNameCheck = in.readLine();

                        System.out.println(response + roomNameCheck);
                        boolean checkWin = false;

                        if (roomNameCheck.equals(room.getRoomName())) {
                            if (response.startsWith("room_closed")) {
                                stopCountdown();
                                stopCaroGameUI();
                                if (user.getId() == room.getPlayer2().getId()) {
                                    SwingUtilities.invokeLater(() -> {
                                        JOptionPane.showMessageDialog(this,
                                                "Player 1 đã thoát. Phòng sẽ bị đóng.",
                                                "Thông báo",
                                                JOptionPane.INFORMATION_MESSAGE);

                                        if (homeFrame != null) {
                                            homeFrame.setVisible(true);
                                            homeFrame.isRunning = true;
                                            homeFrame.startCheckInfoPlayer(user, player2);
                                        }

                                        dispose();
                                    });
                                    break;
                                }
                            } else if (response.startsWith("player2_left")) {
                                stopCountdown();
                                stopCaroGameUI();
                                if (user.getId() == room.getPlayer1().getId()) {
                                    SwingUtilities.invokeLater(() -> {
                                        JOptionPane.showMessageDialog(this,
                                                "Player 2 đã thoát. Quay về phòng chờ.",
                                                "Thông báo",
                                                JOptionPane.INFORMATION_MESSAGE);
                                        SwingUtilities.invokeLater(() -> {
                                            WaitingRoomForm waitingRoom = new WaitingRoomForm(user, player1, socket, out, in, roomName, homeFrame);
                                            waitingRoom.setVisible(true);
                                        });
                                        dispose();
                                    });
                                    break;
                                }
                            } else if (response.startsWith("Player")) {
                                String[] parts = response.split(" wins ");
                                if (parts.length > 1) {
                                    String playerPart = parts[0];
                                    String[] playerParts = playerPart.split(" ");
                                    int playerId = Integer.parseInt(playerParts[1]);

                                    String coordinates = parts[1];
                                    String[] coordParts = coordinates.split(",");
                                    if (coordParts.length == 2) {
                                        int x = Integer.parseInt(coordParts[0]);
                                        int y = Integer.parseInt(coordParts[1]);

                                        System.out.println("Winner: Player " + playerId + " at position: " + x + "," + y);

                                        checkWin = true;

                                        if(isGameActive) {
                                            isGameOver = true;
                                            updateBoard(user, player1, player2, playerId, x, y, lblStatus, checkWin);
                                        }
                                    }
                                }
                            }
                            else if (response.startsWith("TIME_OUT")) {
                                String timeOut = response.substring("TIME_OUT: ".length());
                                String[] parts = timeOut.split(",");

                                if(parts.length == 5) {
                                    int playerId = Integer.parseInt(parts[0]);
                                    int x = Integer.parseInt(parts[1]);
                                    int y = Integer.parseInt(parts[2]);
                                    int playerId_TimeOut = Integer.parseInt(parts[3]);
                                    int playerId_Win = Integer.parseInt(parts[4]);

                                    if(roomNameCheck.equals(roomName)) {
                                        checkWin = true;

                                        if(isGameActive) {
                                            isGameOver = true;
                                            updateBoard(user, player1, player2, playerId_Win, x, y, lblStatus, checkWin);
                                        }
                                    }
                                }
                            } else if (response.startsWith("LAST_MOVE:")) {
                                String lastMove = response.substring("LAST_MOVE: ".length());
                                String[] parts = lastMove.split(",");
                                if (parts.length == 3) {
                                    int playerId = Integer.parseInt(parts[0]);
                                    int x = Integer.parseInt(parts[1]);
                                    int y = Integer.parseInt(parts[2]);
                                    System.out.println("playerId: " + playerId + ", x: " + x + ", y: " + y);

                                    if(isGameActive) {
                                        updateBoard(user, player1, player2, playerId, x, y, lblStatus, checkWin);
                                    }
                                }
                            } else if (response.startsWith("MESSAGE_ROOM")) {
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
                            }
                        }
                    Thread.sleep(300);
                }
            } catch (InterruptedException e) {
                System.err.println("Thread bị dừng: " + e.getMessage());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        waitingThread.start();
    }

    private void enableBoard(boolean enable) {
        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[i].length; j++) {
                if (cells[i][j].getText().isEmpty()) {
                    cells[i][j].setEnabled(enable);
                }
            }
        }
    }

    private JButton lastMoveCell;

    public void updateBoard(User user, Player player1, Player player2, int playerId, int x, int y, JLabel lblStatus, boolean checkWin) {

        ImageIcon xIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/letter-x.png")));
        ImageIcon oIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/letter-o.png")));

        String mark = (playerId == player1.getPlayerId()) ? "X" : "O";

        JButton cell = cells[x][y];

        cell.setIcon(mark.equals("X") ? xIcon : oIcon);
        cell.setEnabled(false);
        cell.setBackground(mark.equals("X") ? new Color(255, 193, 193) : new Color(187, 255, 255));


        if (lastMoveCell != null) {
            lastMoveCell.setBorder(null);
        }

        cell.setBorder(BorderFactory.createLineBorder(new Color(255, 225, 82), 2));
        lastMoveCell = cell;

        if (checkWin) {
            if (isGameOver) {
                isGameActive = false;

                if (playerId == player1.getPlayerId()) {
                    if (user.getId() == player2.getUserId()) {
                        lblStatus.setText("Bạn đã thua!");
                        lblStatus.setForeground(Color.RED);
                        JOptionPane.showMessageDialog(this,
                                "Bạn đã thua ván này!",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE);
                        player1Wins++;
                        lblScore.setText("X  " + player1Wins + " - " + player2Wins + "  O");

                        player2Total++;
                        player1Total++;
                        player1TotalWins++;

                        lblYourGames.setText("Số ván chơi: " + (player2.getTotalGames() + player2Total));
                        lblYourWins.setText("Số ván thắng: " + (player2.getWins() + player2TotalWins));

                        lblOpponentGames.setText("Số ván chơi: " + (player1.getTotalGames() + player1Total));
                        lblOpponentWins.setText("Số ván thắng: " + (player1.getWins() + player1TotalWins));

                        String formattedMessage = "Bạn đã thua, tỉ số hiện tại là: " + "X  " + player1Wins + " - " + player2Wins + "  O";

                        SwingUtilities.invokeLater(() -> {
                            chatArea.append(formattedMessage + "\n");
                        });
                    } else if (user.getId() == player1.getUserId()) {
                        lblStatus.setText("Bạn đã thắng!");
                        lblStatus.setForeground(new Color(34, 139, 34));
                        JOptionPane.showMessageDialog(this,
                                "Bạn đã thắng ván này!",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE);

                        player1Wins++;
                        lblScore.setText("X  " + player1Wins + " - " + player2Wins + "  O");

                        player2Total++;
                        player1Total++;
                        player1TotalWins++;

                        lblYourGames.setText("Số ván chơi: " + (player1.getTotalGames() + player1Total));
                        lblYourWins.setText("Số ván thắng: " + (player1.getWins() + player1TotalWins));

                        lblOpponentGames.setText("Số ván chơi: " + (player2.getTotalGames() + player2Total));
                        lblOpponentWins.setText("Số ván thắng: " + (player2.getWins() + player2TotalWins));

                        String formattedMessage = "Bạn đã thắng, tỉ số hiện tại là: " + "X  " + player1Wins + " - " + player2Wins + "  O";

                        SwingUtilities.invokeLater(() -> {
                            chatArea.append(formattedMessage + "\n");
                        });
                    }
                } else if (playerId == player2.getPlayerId()) {
                    if (user.getId() == player1.getUserId()) {
                        lblStatus.setText("Bạn đã thua!");
                        lblStatus.setForeground(Color.RED);
                        JOptionPane.showMessageDialog(this,
                                "Bạn đã thua ván này!",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE);
                        player2Wins++;
                        lblScore.setText("X  " + player1Wins + " - " + player2Wins + "  O");

                        player1Total++;
                        player2Total++;
                        player2TotalWins++;

                        lblYourGames.setText("Số ván chơi: " + (player1.getTotalGames() + player1Total));
                        lblYourWins.setText("Số ván thắng: " + (player1.getWins() + player1TotalWins));

                        lblOpponentGames.setText("Số ván chơi: " + (player2.getTotalGames() + player2Total));
                        lblOpponentWins.setText("Số ván thắng: " + (player2.getWins() + player2TotalWins));

                        String formattedMessage = "Bạn đã thua, tỉ số hiện tại là: " + "X  " + player1Wins + " - " + player2Wins + "  O";

                        SwingUtilities.invokeLater(() -> {
                            chatArea.append(formattedMessage + "\n");
                        });
                    } else if (user.getId() == player2.getUserId()) {
                        lblStatus.setText("Bạn đã thắng!");
                        lblStatus.setForeground(new Color(34, 139, 34));
                        JOptionPane.showMessageDialog(this,
                                "Bạn đã thắng ván này!",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE);

                        player2Wins++;
                        lblScore.setText("X  " + player1Wins + " - " + player2Wins + "  O");

                        player1Total++;
                        player2Total++;
                        player2TotalWins++;

                        lblYourGames.setText("Số ván chơi: " + (player2.getTotalGames() + player2Total));
                        lblYourWins.setText("Số ván thắng: " + (player2.getWins() + player2TotalWins));

                        lblOpponentGames.setText("Số ván chơi: " + (player1.getTotalGames() + player1Total));
                        lblOpponentWins.setText("Số ván thắng: " + (player1.getWins() + player1TotalWins));

                        String formattedMessage = "Bạn đã thắng, tỉ số hiện tại là: " + "X  " + player1Wins + " - " + player2Wins + "  O";

                        SwingUtilities.invokeLater(() -> {
                            chatArea.append(formattedMessage + "\n");
                        });
                    }
                }

                resetBoard(user, player1, player2, lblStatus, roomName, playerId);
            }
        } else {
            if (playerId == player1.getPlayerId()) {
                if (user.getId() == player2.getUserId()) {
                    lblStatus.setText("Đến lượt bạn: O");
                    if (!isCountdownRunning()) {
                        startCountdown(lblTime, player2, player1);
                    }
                    enableBoard(true);
                } else {
                    lblStatus.setText("Đang đợi đối thủ...");
                    enableBoard(false);
                    stopCountdown();
                    lblTime.setText("Đang đợi đối thủ...");
                }
            } else if (playerId == player2.getPlayerId()) {
                if (user.getId() == player1.getUserId()) {
                    lblStatus.setText("Đến lượt bạn: X");
                    if (!isCountdownRunning()) {
                        startCountdown(lblTime, player1, player2);
                    }
                    enableBoard(true);
                } else {
                    lblStatus.setText("Đang đợi đối thủ...");
                    enableBoard(false);
                    stopCountdown();
                    lblTime.setText("Đang đợi đối thủ...");
                }
            }
        }
    }

    private void resetBoard(User user, Player player1, Player player2, JLabel lblStatus, String roomName, int playerId) {
        out.println("RESET_BOARD");
        out.println(roomName);
        out.println(playerId);
        out.println(player1.getPlayerId());
        out.println(player2.getPlayerId());

        for (int i = 0; i < 18; i++) {
            for (int j = 0; j < 18; j++) {
                JButton cell = cells[i][j];
                cell.setIcon(null);
                cell.setBackground(new Color(182, 255, 208));
                cells[i][j].setBorder(BorderFactory.createLineBorder(new Color(8, 116, 232), 1));
                cell.setEnabled(true);
            }
        }

        lastMoveCell.setBorder(BorderFactory.createLineBorder(new Color(8, 116, 232), 1));

        if(playerId == player1.getPlayerId()) {
            if (user.getId() == player2.getUserId()) {
                JOptionPane.showMessageDialog(this, "Bạn là người đi trước!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                lblStatus.setText("Đến lượt bạn: O");
                if (!isCountdownRunning()) {
                    startCountdown(lblTime, player2, player1);
                }
                lblStatus.setForeground(Color.RED);
                enableBoard(true);
            } else if (user.getId() == player1.getUserId()) {
                JOptionPane.showMessageDialog(this, "Đối thủ là người đi trước!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                lblStatus.setText("Đang đợi đối thủ...");
                stopCountdown();
                lblTime.setText("Đang đợi đối thủ...");
                lblStatus.setForeground(Color.RED);
                enableBoard(false);
            }
        } else if(playerId == player2.getPlayerId()) {
            if (user.getId() == player1.getUserId()) {
                JOptionPane.showMessageDialog(this, "Bạn là người đi trước!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                lblStatus.setText("Đến lượt bạn: X");
                if (!isCountdownRunning()) {
                    startCountdown(lblTime, player1, player2);
                }
                lblStatus.setForeground(Color.RED);
                enableBoard(true);

            } else if (user.getId() == player2.getUserId()) {
                JOptionPane.showMessageDialog(this, "Đối thủ là người đi trước!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                lblStatus.setText("Đang đợi đối thủ...");
                stopCountdown();
                lblTime.setText("Đang đợi đối thủ...");
                lblStatus.setForeground(Color.RED);
                enableBoard(false);
            }
        }

        isGameOver = false;
        isGameActive = true;
    }

    public void stopCaroGameUI() {
        isRunning = false;
    }
}
