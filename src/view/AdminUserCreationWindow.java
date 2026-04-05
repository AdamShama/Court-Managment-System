package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class AdminUserCreationWindow extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JLabel profilePicLabel;
    private String profilePicPath = null;

    public AdminUserCreationWindow() {
        setTitle("Admin - Create User");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245,245,245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Profile picture label
        profilePicLabel = new JLabel();
        profilePicLabel.setPreferredSize(new Dimension(100,100));
        profilePicLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        profilePicLabel.setIcon(new ImageIcon(new BufferedImage(100,100,BufferedImage.TYPE_INT_RGB)));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        mainPanel.add(profilePicLabel, gbc);

        // Choose Image button
        JButton chooseImageButton = new JButton("Choose Profile Picture");
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(chooseImageButton, gbc);
        chooseImageButton.addActionListener(e -> chooseProfileImage());

        // Form title
        JLabel titleLabel = new JLabel("Create a New User Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        mainPanel.add(titleLabel, gbc);
        gbc.gridwidth = 1;

        // Username
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(usernameField, gbc);
        gbc.gridwidth = 1;

        // Password
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(passwordField, gbc);
        gbc.gridwidth = 1;

        // Role
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(new JLabel("Role:"), gbc);
        roleCombo = new JComboBox<>(new String[]{"Judge", "Lawyer", "Employee"});
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(roleCombo, gbc);
        gbc.gridwidth = 1;

        // Create button
        JButton createButton = new JButton("Create User");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        mainPanel.add(createButton, gbc);
        createButton.addActionListener(e -> createUser());

        add(mainPanel);
    }

    private void chooseProfileImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Profile Picture");
        fileChooser.setAcceptAllFileFilterUsed(false);
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileFilter(){
            public boolean accept(File f) {
                if(f.isDirectory()) return true;
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                       name.endsWith(".png") || name.endsWith(".gif");
            }
            public String getDescription() {
                return "Image Files (jpg, jpeg, png, gif)";
            }
        });
        int result = fileChooser.showOpenDialog(this);
        if(result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            profilePicPath = file.getAbsolutePath();
            ImageIcon icon = new ImageIcon(profilePicPath);
            Image scaled = icon.getImage().getScaledInstance(profilePicLabel.getWidth(), profilePicLabel.getHeight(), Image.SCALE_SMOOTH);
            profilePicLabel.setIcon(new ImageIcon(scaled));
        }
    }

    private void createUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = (String) roleCombo.getSelectedItem();

        if(username.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.","Input Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(LOGIN.userDatabase.containsKey(username)){
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose another.","Creation Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        LOGIN.userDatabase.put(username, password);
        LOGIN.roleDatabase.put(username, role);
        LOGIN.userPicMap.put(username, profilePicPath);

        JOptionPane.showMessageDialog(this, "User created successfully!\nUsername: " + username + "\nRole: " + role,
                "Success", JOptionPane.INFORMATION_MESSAGE);

        // Clear fields and reset
        usernameField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);
        profilePicLabel.setIcon(new ImageIcon(new BufferedImage(100,100,BufferedImage.TYPE_INT_RGB)));
        profilePicPath = null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminUserCreationWindow().setVisible(true));
    }
}
