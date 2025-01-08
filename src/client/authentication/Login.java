package client.authentication;

import client.models.Player;
import client.view.HomeClient;
import client.models.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Objects;

public class Login extends JFrame {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private JTextField emailTextField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton switchToRegisterButton;

    public Login(Socket socket, PrintWriter out, BufferedReader in) {
        this.socket = socket;
        this.out = out;
        this.in = in;

        setTitle("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 300);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        Container container = getContentPane();
        container.setLayout(new BorderLayout());

        // Tiêu đề form đăng nhập
        JLabel titleLabel = new JLabel("ĐĂNG NHẬP TÀI KHOẢN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        setIconImage(Toolkit.getDefaultToolkit().getImage(HomeClient.class.getResource("/client/image/tic-tac-toe.png")));

        // Thêm icon cho form
        JLabel imageLabel = new JLabel();
        ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/tic-tac-toe.png"))); // Đảm bảo đường dẫn hình ảnh đúng
        imageLabel.setIcon(icon);

        // Panel cho tiêu đề và ảnh
        JPanel northFlow = new JPanel();
        northFlow.setLayout(new FlowLayout(FlowLayout.CENTER));
        northFlow.add(imageLabel);
        northFlow.add(titleLabel);
        northFlow.setBackground(new Color(0, 156, 255));  // Màu nền của panel

        container.add(northFlow, BorderLayout.NORTH);

        // Panel chứa các trường nhập liệu
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        formPanel.setBackground(new Color(0, 156, 255));  // Màu nền của panel

        // Trường Email
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setForeground(Color.WHITE);
        emailTextField = new JTextField();
        emailTextField.setBorder(BorderFactory.createLineBorder(new Color(234, 61, 113), 2)); // Viền cho emailTextField

        // Trường Password
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(Color.WHITE);
        passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(234, 61, 113), 2)); // Viền cho passwordField

        // Thêm các trường vào formPanel
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(emailLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(emailTextField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(passwordLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(passwordField);

        container.add(formPanel, BorderLayout.CENTER);

        // Panel chứa các nút bấm
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        loginButton = new JButton("Đăng nhập");
        loginButton.setBackground(new Color(12, 191, 0)); // Màu nền của nút đăng nhập
        loginButton.setForeground(Color.WHITE);
        switchToRegisterButton = new JButton("Chuyển sang đăng ký");
        switchToRegisterButton.setBackground(new Color(189, 0, 21)); // Màu nền của nút chuyển sang đăng ký
        switchToRegisterButton.setForeground(Color.WHITE);
        buttonPanel.setBackground(new Color(0, 156, 255)); // Màu nền của panel chứa nút

        buttonPanel.add(loginButton);
        buttonPanel.add(switchToRegisterButton);

        container.add(buttonPanel, BorderLayout.SOUTH);

        // Xử lý sự kiện cho nút đăng nhập
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();  // Gọi hàm xử lý đăng nhập
            }
        });

        // Xử lý sự kiện cho nút chuyển sang đăng ký
        switchToRegisterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegisterForm();  // Mở form đăng ký
            }
        });
    }


    private void handleLogin() {
        String email = emailTextField.getText();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tất cả các trường đều là bắt buộc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        out.println("LOGIN");
        out.println(email);
        out.println(password);

        try {
            String response = in.readLine();
            if (response.startsWith("SUCCESS")) {
                String userInfo = response.substring("SUCCESS:".length());
                String[] parts = userInfo.split(":");
                int id = Integer.parseInt(parts[0]);
                String username = parts[1];
                String avatar = parts[2];
                int playerId = Integer.parseInt(parts[3]);
                String nickname = parts[4];
                int score = Integer.parseInt(parts[5]);
                int totalGames = Integer.parseInt(parts[6]);
                int wins = Integer.parseInt(parts[7]);
                int isAI = Integer.parseInt(parts[8]);

                User user = new User(id, email, username, password, avatar);

                Player player = new Player(nickname, playerId, id, isAI, score, totalGames, wins);

                JOptionPane.showMessageDialog(this, "Đăng nhập thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);

                SwingUtilities.invokeLater(() -> {
                    HomeClient homeClient = new HomeClient(user, player, socket, out, in);
                    homeClient.setVisible(true);
                    Login.this.dispose();
                });

            } else {
                JOptionPane.showMessageDialog(this, "Đăng nhập thất bại: " + response, "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi kết nối tới server: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegisterForm() {
        this.dispose();
        Register register = new Register(socket, out, in);
        register.setVisible(true);
    }
}