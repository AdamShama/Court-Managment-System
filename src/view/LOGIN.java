package view;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

import control.AuthService;
import control.LoginResult;

public class LOGIN extends JFrame {

    public static final Map<String, String> userDatabase = new HashMap<>();
    public static final Map<String, String> roleDatabase = new HashMap<>();
    public static final Map<String, String> userPicMap = new HashMap<>();

    public LOGIN() {
        setTitle("Court Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 460);
        setLocationRelativeTo(null);

        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(550, 460));

        ImageIcon bgIcon = new ImageIcon(getClass().getResource("/Themes/firstscreen.gif"));
        JLabel bgLabel = new JLabel(bgIcon);
        bgLabel.setBounds(0, 0, 550, 460);
        layeredPane.add(bgLabel, Integer.valueOf(0));

        JPanel mainPanel = new JPanel(null);
        mainPanel.setOpaque(false);
        mainPanel.setBounds(0, 0, 550, 460);

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        titlePanel.setBackground(new Color(0, 0, 0, 120));
        titlePanel.setBounds(80, 10, 390, 50);

        JLabel titleLabel = new JLabel("Court Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel);

        JPanel centerPanel = new JPanel(null);
        centerPanel.setOpaque(false);
        centerPanel.setBounds(100, 80, 350, 160);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setBounds(0, 0, 90, 25);

        JTextField userText = new JTextField(15);
        userText.setBounds(100, 0, 150, 25);
        userText.setBackground(new Color(70, 70, 70));
        userText.setForeground(Color.WHITE);
        userText.setCaretColor(Color.WHITE);
        userText.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(Color.WHITE);
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passwordLabel.setBounds(0, 40, 90, 25);

        JPasswordField passwordField = new JPasswordField(15);
        passwordField.setBounds(100, 40, 150, 25);
        passwordField.setBackground(new Color(70, 70, 70));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        passwordField.setEchoChar('\u2022');

        JCheckBox showPasswordCheck = new JCheckBox("Show Password");
        showPasswordCheck.setForeground(Color.WHITE);
        showPasswordCheck.setBackground(new Color(0, 0, 0, 80));
        showPasswordCheck.setBounds(100, 75, 150, 25);

        showPasswordCheck.addActionListener(e -> {
            if (showPasswordCheck.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('\u2022');
            }
        });

        roundButton loginButton = new roundButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(30, 144, 255));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBounds(110, 110, 90, 35);

        loginButton.addActionListener(e -> {
            String username = userText.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(
                        mainPanel,
                        "Please enter both username and password.",
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            LoginResult result = AuthService.login(username, password);

            if (!result.isSuccess()) {
                JOptionPane.showMessageDialog(
                        mainPanel,
                        "Invalid credentials. Try again.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            String role = result.getRole();
            int personId = result.getPersonId();

            userDatabase.put(username, password);
            roleDatabase.put(username, role);

            if (!userPicMap.containsKey(username)) {
                userPicMap.put(username, null);
            }

            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Login successful as " + role,
                    "Welcome",
                    JOptionPane.INFORMATION_MESSAGE
            );

            switch (role) {
                case "Admin" -> new adminDashBoard(username);
                case "Judge" -> new judgeDashboard(personId);
                case "Lawyer" -> new lawyerDashboard(personId);
                case "Employee" -> new employeeDashboard(personId);
                default -> new RoleDashBoard(role);
            }

            dispose();
        });

        centerPanel.add(userLabel);
        centerPanel.add(userText);
        centerPanel.add(passwordLabel);
        centerPanel.add(passwordField);
        centerPanel.add(showPasswordCheck);
        centerPanel.add(loginButton);

        mainPanel.add(centerPanel);

        roundButton publicTestimonyButton = new roundButton("Public Testimony");
        publicTestimonyButton.setFont(new Font("Arial", Font.BOLD, 12));
        publicTestimonyButton.setBackground(new Color(70, 70, 70));
        publicTestimonyButton.setForeground(Color.WHITE);
        publicTestimonyButton.setBounds(20, 370, 150, 40);
        publicTestimonyButton.addActionListener(e -> new publicTestimonyWindow().setVisible(true));

        roundButton visitorReportingButton = new roundButton("Visitor Reporting");
        visitorReportingButton.setFont(new Font("Arial", Font.BOLD, 12));
        visitorReportingButton.setBackground(new Color(70, 70, 70));
        visitorReportingButton.setForeground(Color.WHITE);
        visitorReportingButton.setBounds(190, 370, 150, 40);
        visitorReportingButton.addActionListener(e -> new visitorReporting().setVisible(true));

        roundButton publicVerdictButton = new roundButton("Public Verdict Viewing");
        publicVerdictButton.setFont(new Font("Arial", Font.BOLD, 12));
        publicVerdictButton.setBackground(new Color(70, 70, 70));
        publicVerdictButton.setForeground(Color.WHITE);
        publicVerdictButton.setBounds(360, 370, 170, 40);
        publicVerdictButton.addActionListener(e -> new PublicVerdictViewingWindow().setVisible(true));

        mainPanel.add(publicTestimonyButton);
        mainPanel.add(visitorReportingButton);
        mainPanel.add(publicVerdictButton);

        layeredPane.add(mainPanel, Integer.valueOf(1));
        setContentPane(layeredPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LOGIN login = new LOGIN();
            login.setVisible(true);
        });
    }
}