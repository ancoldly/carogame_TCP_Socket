package client.authentication;

import client.view.HomeClient;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Objects;

public class Register extends JFrame {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private JTextField emailTextField;
    private JTextField usernameTextField;
    private JPasswordField passwordField;
    private JButton registerButton;
    private JButton switchToLoginButton;

    public Register(Socket socket, PrintWriter out, BufferedReader in) {
        this.socket = socket;
        this.out = out;
        this.in = in;

        setTitle("Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 364);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        Container container = getContentPane();
        container.setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("ĐĂNG KÝ TÀI KHOẢN", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        setIconImage(Toolkit.getDefaultToolkit().getImage(HomeClient.class.getResource("/client/image/tic-tac-toe.png")));

        JLabel imageLabel = new JLabel();
        ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/client/image/tic-tac-toe.png"))); // Đảm bảo đường dẫn hình ảnh đúng
        imageLabel.setIcon(icon);

        JPanel northFlow = new JPanel();
        northFlow.setLayout(new FlowLayout(FlowLayout.CENTER));
        northFlow.add(imageLabel);
        northFlow.add(titleLabel);
        northFlow.setBackground(new Color(0, 156, 255));

        container.add(northFlow, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        formPanel.setBackground(new Color(0, 156, 255));

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setForeground(Color.WHITE);
        emailTextField = new JTextField();
        emailTextField.setBorder(BorderFactory.createLineBorder(new Color(234, 61, 113), 2));
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setForeground(Color.WHITE);
        usernameTextField = new JTextField();
        usernameTextField.setBorder(BorderFactory.createLineBorder(new Color(234, 61, 113), 2));
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(Color.WHITE);
        passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(234, 61, 113), 2));

        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(emailLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(emailTextField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(usernameLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(usernameTextField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(passwordLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(passwordField);

        container.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        registerButton = new JButton("Đăng ký");
        registerButton.setBackground(new Color(12, 191, 0));
        registerButton.setForeground(Color.WHITE);
        switchToLoginButton = new JButton("Chuyển sang đăng nhập");
        switchToLoginButton.setBackground(new Color(189, 0, 21));
        switchToLoginButton.setForeground(Color.WHITE);
        buttonPanel.setBackground(new Color(0, 156, 255));

        buttonPanel.add(registerButton);
        buttonPanel.add(switchToLoginButton);

        container.add(buttonPanel, BorderLayout.SOUTH);

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });

        switchToLoginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openLoginForm();
            }
        });
    }

    private void handleRegister() {
        String email = emailTextField.getText();
        String username = usernameTextField.getText();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tất cả các trường đều là bắt buộc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        out.println("REGISTER");
        out.println(email);
        out.println(username);
        out.println(password);

        try {
            String response = in.readLine();
            if ("SUCCESS".equals(response)) {
                JOptionPane.showMessageDialog(this, "Đăng ký thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                SwingUtilities.invokeLater(() -> {
                    Login login = new Login(socket, out, in);
                    login.setVisible(true);
                    this.dispose();
                });
            } else {
                JOptionPane.showMessageDialog(this, "Đăng ký thất bại: " + response, "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi kết nối tới server: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openLoginForm() {
        this.dispose();
        Login login = new Login(socket, out, in);
        login.setVisible(true);
    }
}
