package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginScreen extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginScreen() {
        setTitle("Login");
        setSize(400, 300);
        setLocationRelativeTo(null); // Center the window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main panel with GridLayout
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2, 10, 10));

        // Username and Password fields
        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        // Login Button
        JButton loginButton = new JButton("Login");
        panel.add(loginButton);

        // Add an action listener to handle the login action
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            try {
                if (username.equals("admin") && password.equals("password")) {
                    JOptionPane.showMessageDialog(LoginScreen.this, "Login successful!");
                    dispose(); 
                    new DashBoard().setVisible(true);
                } else {
                    throw new Exception("Invalid username or password!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(LoginScreen.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });


        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginScreen().setVisible(true);
        });
    }
}
