package view;

import control.Court;
import enums.Gender;
import enums.Position;
import enums.Specialization;
import enums.Status;
import model.*;
import utils.UtilsMethods;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

public class adminDashBoard extends JFrame {

    private final Court court;
    private final String username;  // Logged-in admin username
    private final JLabel profilePicLabel;

    // Constructor receives the logged-in username
    public adminDashBoard(String username) {
        this.username = username;
        this.court = Court.getInstance();

        setTitle("Admin Dashboard");
        setSize(950, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Use a custom background panel (image-based)
        BackgroundImagePanel mainPanel = new BackgroundImagePanel("/Themes/admindashboard.png");
        mainPanel.setLayout(new BorderLayout());
        setContentPane(mainPanel);

        // Top panel: profile picture (top-left) and title (center)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Profile picture label (100x100)
        profilePicLabel = new JLabel();
        profilePicLabel.setPreferredSize(new Dimension(100, 100));
        profilePicLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        loadUserProfilePic();
        topPanel.add(profilePicLabel, BorderLayout.WEST);

        // Title label with a semi-transparent background for readability
        JPanel titleWrapper = new JPanel(new BorderLayout());
        titleWrapper.setOpaque(false);
        JLabel titleLabel = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        // Add a semi-transparent dark background behind the title text
        titleWrapper.setBackground(new Color(0, 0, 0, 150));
        titleWrapper.setOpaque(true);
        titleWrapper.add(titleLabel, BorderLayout.CENTER);

        topPanel.add(titleWrapper, BorderLayout.CENTER);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Button panel: 5 rows x 2 columns
        JPanel buttonPanel = new JPanel(new GridLayout(5, 2, 15, 15));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Row 1: Add buttons
        buttonPanel.add(createRoundedButton("Add Judge", e -> openAddJudgeDialog()));
        buttonPanel.add(createRoundedButton("Add Lawyer", e -> openAddLawyerDialog()));

        // Row 2: Add Employee & Remove Judge
        buttonPanel.add(createRoundedButton("Add Employee", e -> openAddEmployeeDialog()));
        buttonPanel.add(createRoundedButton("Remove Judge", e -> openRemoveJudgeDialog()));

        // Row 3: Remove Lawyer & Remove Employee
        buttonPanel.add(createRoundedButton("Remove Lawyer", e -> openRemoveLawyerDialog()));
        buttonPanel.add(createRoundedButton("Remove Employee", e -> openRemoveEmployeeDialog()));

        // Row 4: View System Data & Appoint Admin
        buttonPanel.add(createRoundedButton("View System Data", e -> openSystemDataPanel()));
        buttonPanel.add(createRoundedButton("Appoint Admin", e -> openAppointAdminDialog()));

        // Row 5: Create User
        buttonPanel.add(createRoundedButton("Create User", e -> openUserCreationWindow()));
        buttonPanel.add(new JLabel(""));  // Empty cell

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // South panel: Logout button (small, bottom-right)
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.setOpaque(false);
        RoundedButton logoutButton = createRoundedButton("Logout", e -> logout());
        logoutButton.setPreferredSize(new Dimension(90, 35));
        logoutButton.setBackground(new Color(0, 0, 0, 180)); // Black with transparency
        southPanel.add(logoutButton);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void openSystemDataPanel() {
        new systemDataPanel().setVisible(true);
    }

    private void openAppointAdminDialog() {
        String uname = JOptionPane.showInputDialog(this, "Enter the username to appoint as Admin:");
        if (uname == null || uname.trim().isEmpty()) return;
        uname = uname.trim();
        if (!LOGIN.userDatabase.containsKey(uname)) {
            JOptionPane.showMessageDialog(this, "User '" + uname + "' not found.", "Appoint Admin", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LOGIN.roleDatabase.put(uname, "Admin");
        JOptionPane.showMessageDialog(this, "User '" + uname + "' is now appointed as Admin.", "Appoint Admin", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openUserCreationWindow() {
        new AdminUserCreationWindow().setVisible(true);
    }

	// Load the logged-in user's profile picture (or default if none provided)
    private void loadUserProfilePic() {
        // LOGIN.userPicMap should contain a mapping from username to image file path.
        // If not found, use default "/Themes/adminpfp.jpeg".
        String picPath = LOGIN.userPicMap.get(username);
        ImageIcon icon;
        if (picPath != null && !picPath.isEmpty()) {
            icon = new ImageIcon(picPath);
        } else {
            try {
                icon = new ImageIcon(getClass().getResource("/Themes/adminpfp.jpeg"));
            } catch (Exception e) {
                // If default image not found, create a placeholder.
                icon = new ImageIcon(new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB));
            }
        }
        Image scaled = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        profilePicLabel.setIcon(new ImageIcon(scaled));
    }

    // Helper method to create a rounded button with semi-transparent black background
    private RoundedButton createRoundedButton(String text, ActionListener action) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setBackground(new Color(0, 0, 0, 180)); // Black with transparency
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(action);
        return button;
    }

    // --------------- ADD/REMOVE DIALOG METHODS ---------------

    private void openAddJudgeDialog() {
        JPanel panel = new JPanel(new GridLayout(12, 2, 10, 10));
        JTextField idField = new JTextField();
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField birthDateField = new JTextField(); // dd/MM/yyyy
        JTextField addressField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<Gender> genderCombo = new JComboBox<>(Gender.values());
        JComboBox<Specialization> specCombo = new JComboBox<>(Specialization.values());
        JTextField licenseField = new JTextField();
        JTextField salaryField = new JTextField();
        JTextField experienceField = new JTextField();

        panel.add(new JLabel("Judge ID (int):"));       panel.add(idField);
        panel.add(new JLabel("First Name (alphabet only):")); panel.add(firstNameField);
        panel.add(new JLabel("Last Name (alphabet only):"));  panel.add(lastNameField);
        panel.add(new JLabel("Birth Date (dd/MM/yyyy):"));  panel.add(birthDateField);
        panel.add(new JLabel("Address:"));             panel.add(addressField);
        panel.add(new JLabel("Phone Number (digits, max 10):")); panel.add(phoneField);
        panel.add(new JLabel("Email:"));               panel.add(emailField);
        panel.add(new JLabel("Gender:"));              panel.add(genderCombo);
        panel.add(new JLabel("Specialization:"));      panel.add(specCombo);
        panel.add(new JLabel("License Number (int):"));  panel.add(licenseField);
        panel.add(new JLabel("Salary (double):"));       panel.add(salaryField);
        panel.add(new JLabel("Experience (Years, int):")); panel.add(experienceField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Judge", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(result == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                if (!firstName.matches("[A-Za-z]+") || !lastName.matches("[A-Za-z]+")) {
                    JOptionPane.showMessageDialog(this, "First and Last names must be alphabetic.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String birthDateStr = birthDateField.getText().trim();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                Date birthDate = sdf.parse(birthDateStr);
                String address = addressField.getText().trim();
                String phone = phoneField.getText().trim();
                if (!phone.matches("[0-9]+") || phone.length() > 10) {
                    JOptionPane.showMessageDialog(this, "Phone number must be digits and at most 10 digits.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String email = emailField.getText().trim();
                Gender gender = (Gender) genderCombo.getSelectedItem();
                Specialization specialization = (Specialization) specCombo.getSelectedItem();
                int license = Integer.parseInt(licenseField.getText().trim());
                double salary = Double.parseDouble(salaryField.getText().trim());
                int experience = Integer.parseInt(experienceField.getText().trim());

                Judge judge = new Judge(id, firstName, lastName, birthDate, address, phone, email,
                        gender, specialization, license, salary, experience);
                if (court.addJudge(judge)) {
                    JOptionPane.showMessageDialog(this, "Judge added successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add Judge.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch(NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Numeric fields must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding Judge: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openAddLawyerDialog() {
        JPanel panel = new JPanel(new GridLayout(11, 2, 10, 10));
        JTextField idField = new JTextField();
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField birthDateField = new JTextField(); // dd/MM/yyyy
        JTextField addressField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<Gender> genderCombo = new JComboBox<>(Gender.values());
        JComboBox<Specialization> specCombo = new JComboBox<>(Specialization.values());
        JTextField licenseField = new JTextField();
        JTextField salaryField = new JTextField();

        panel.add(new JLabel("Lawyer ID (int):"));       panel.add(idField);
        panel.add(new JLabel("First Name (alphabet only):")); panel.add(firstNameField);
        panel.add(new JLabel("Last Name (alphabet only):"));  panel.add(lastNameField);
        panel.add(new JLabel("Birth Date (dd/MM/yyyy):"));  panel.add(birthDateField);
        panel.add(new JLabel("Address:"));             panel.add(addressField);
        panel.add(new JLabel("Phone Number (digits, max 10):")); panel.add(phoneField);
        panel.add(new JLabel("Email:"));               panel.add(emailField);
        panel.add(new JLabel("Gender:"));              panel.add(genderCombo);
        panel.add(new JLabel("Specialization:"));      panel.add(specCombo);
        panel.add(new JLabel("License Number (int):"));  panel.add(licenseField);
        panel.add(new JLabel("Salary (double):"));       panel.add(salaryField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Lawyer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(result == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                if (!firstName.matches("[A-Za-z]+") || !lastName.matches("[A-Za-z]+")) {
                    JOptionPane.showMessageDialog(this, "First and Last names must be alphabetic.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String birthDateStr = birthDateField.getText().trim();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                Date birthDate = sdf.parse(birthDateStr);
                String address = addressField.getText().trim();
                String phone = phoneField.getText().trim();
                if (!phone.matches("[0-9]+") || phone.length() > 10) {
                    JOptionPane.showMessageDialog(this, "Phone number must be digits and at most 10 digits.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String email = emailField.getText().trim();
                Gender gender = (Gender) genderCombo.getSelectedItem();
                Specialization specialization = (Specialization) specCombo.getSelectedItem();
                int license = Integer.parseInt(licenseField.getText().trim());
                double salary = Double.parseDouble(salaryField.getText().trim());

                Lawyer lawyer = new Lawyer(id, firstName, lastName, birthDate, address, phone, email,
                        gender, specialization, license, salary);
                if (court.addLawyer(lawyer)) {
                    JOptionPane.showMessageDialog(this, "Lawyer added successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add Lawyer.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch(NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Numeric fields must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding Lawyer: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openAddEmployeeDialog() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        JTextField idField = new JTextField();
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField birthDateField = new JTextField();  // dd/MM/yyyy
        JTextField workStartField = new JTextField();    // dd/MM/yyyy
        JTextField salaryField = new JTextField();
        JComboBox<Position> positionCombo = new JComboBox<>(Position.values());
        JComboBox<Gender> genderCombo = new JComboBox<>(Gender.values());

        panel.add(new JLabel("Employee ID (int):"));      panel.add(idField);
        panel.add(new JLabel("First Name (alphabet only):")); panel.add(firstNameField);
        panel.add(new JLabel("Last Name (alphabet only):"));  panel.add(lastNameField);
        panel.add(new JLabel("Birth Date (dd/MM/yyyy):")); panel.add(birthDateField);
        panel.add(new JLabel("Work Start Date (dd/MM/yyyy):")); panel.add(workStartField);
        panel.add(new JLabel("Salary (double):"));             panel.add(salaryField);
        panel.add(new JLabel("Position:"));           panel.add(positionCombo);
        panel.add(new JLabel("Gender:"));             panel.add(genderCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Employee", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(result == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                if (!firstName.matches("[A-Za-z]+") || !lastName.matches("[A-Za-z]+")) {
                    JOptionPane.showMessageDialog(this, "First and Last names must be alphabetic.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                Date birthDate = sdf.parse(birthDateField.getText().trim());
                Date workStartDate = sdf.parse(workStartField.getText().trim());
                double salary = Double.parseDouble(salaryField.getText().trim());
                Position position = (Position) positionCombo.getSelectedItem();
                Gender gender = (Gender) genderCombo.getSelectedItem();

                Employee employee = new Employee(id, firstName, lastName, birthDate, "Default Address", "Default Phone", "default@example.com",
                        gender, workStartDate, salary, position);
                if (court.addEmployee(employee)) {
                    JOptionPane.showMessageDialog(this, "Employee added successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add Employee.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch(NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Numeric fields must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding Employee: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openRemoveJudgeDialog() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Judge ID to remove:");
        if(idStr == null || idStr.trim().isEmpty()) return;
        try {
            int id = Integer.parseInt(idStr.trim());
            Judge judge = court.getRealJudge(id);
            if(judge == null) {
                JOptionPane.showMessageDialog(this, "Judge with ID " + id + " not found.", "Remove Judge", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove Judge ID " + id + "?", "Confirm Removal", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                if(court.removeJudge(judge)) {
                    JOptionPane.showMessageDialog(this, "Judge removed successfully.", "Remove Judge", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to remove Judge (system error).", "Remove Judge", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input. ID must be an integer.", "Remove Judge", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRemoveLawyerDialog() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Lawyer ID to remove:");
        if(idStr == null || idStr.trim().isEmpty()) return;
        try {
            int id = Integer.parseInt(idStr.trim());
            Lawyer lawyer = court.getRealLawyer(id);
            if(lawyer == null) {
                JOptionPane.showMessageDialog(this, "Lawyer with ID " + id + " not found.", "Remove Lawyer", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove Lawyer ID " + id + "?", "Confirm Removal", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                if(court.removeLawyer(lawyer)) {
                    JOptionPane.showMessageDialog(this, "Lawyer removed successfully.", "Remove Lawyer", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to remove Lawyer (system error).", "Remove Lawyer", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input. ID must be an integer.", "Remove Lawyer", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRemoveEmployeeDialog() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Employee ID to remove:");
        if(idStr == null || idStr.trim().isEmpty()) return;
        try {
            int id = Integer.parseInt(idStr.trim());
            Employee emp = court.getRealEmployee(id);
            if(emp == null) {
                JOptionPane.showMessageDialog(this, "Employee with ID " + id + " not found.", "Remove Employee", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove Employee ID " + id + "?", "Confirm Removal", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                if(court.removeEmployee(emp)) {
                    JOptionPane.showMessageDialog(this, "Employee removed successfully.", "Remove Employee", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to remove Employee (system error).", "Remove Employee", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input. ID must be an integer.", "Remove Employee", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------
    // 3) QUERIES
    // -----------------------------------------
    private void countCasesBefore() {
        String dateStr = JOptionPane.showInputDialog(this, "Enter a date (dd/MM/yyyy):");
        if (dateStr == null || dateStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Date is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            Date date = sdf.parse(dateStr.trim());
            int count = court.howManyCasesBefore(date);
            JOptionPane.showMessageDialog(this,
                    "Number of cases with verdicts before " + dateStr + ": " + count,
                    "Query Result",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void inactiveCasesByDepartment() {
        try {
            HashMap<Department, Integer> result = court.findInActiveCasesCountByDepartment();
            if (result.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No inactive cases found.", "Query Result", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (Department dep : result.keySet()) {
                sb.append("Department: ").append(dep.getName())
                  .append(" (").append(dep.getNumber()).append(") - Inactive Cases: ")
                  .append(result.get(dep)).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Inactive Cases by Department", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void findSuitableLawyer() {
        String caseCode = JOptionPane.showInputDialog(this, "Enter Case Code:");
        if (caseCode == null || caseCode.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Case code is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Case c = court.getRealCase(caseCode.trim());
            if (c == null) {
                JOptionPane.showMessageDialog(this, "Case not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Lawyer lawyer = court.findTheSuitableLawyer(c);
            if (lawyer != null) {
                JOptionPane.showMessageDialog(this,
                        "Suitable Lawyer found: " + lawyer.getFirstName() + " " + lawyer.getLastName(),
                        "Query Result",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(this, "No suitable lawyer found.", "Query Result", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error finding lawyer: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void appointNewManager() {
        String depNumStr = JOptionPane.showInputDialog(this, "Enter Department Number:");
        if (depNumStr == null || depNumStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department number is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            int depNum = Integer.parseInt(depNumStr.trim());
            Department dep = court.getRealDepartment(depNum);
            if (dep == null) {
                JOptionPane.showMessageDialog(this, "Department not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Employee oldManager = dep.getManager();
            Employee newManager = court.AppointANewManager(dep);
            if (newManager != null) {
                JOptionPane.showMessageDialog(this,
                        "New Manager appointed: " + newManager.getFirstName() + " " + newManager.getLastName(),
                        "Query Result",
                        JOptionPane.INFORMATION_MESSAGE
                );
                if (oldManager != null && oldManager.getId() != newManager.getId()) {
                    JOptionPane.showMessageDialog(this,
                            "Old manager (ID " + oldManager.getId() + ") has been replaced.",
                            "Manager Replaced",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            } else {
                JOptionPane.showMessageDialog(this, "Failed to appoint new manager.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Department number must be an integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error appointing new manager: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------
    // LOGOUT
    // -----------------------------------------
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LOGIN().setVisible(true);
            dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new adminDashBoard("admin").setVisible(true));
    }
}

/**
 * A custom panel that draws a background image.
 */
class BackgroundImagePanel extends JPanel {
    private Image backgroundImage;

    public BackgroundImagePanel(String imagePath) {
        try {
            backgroundImage = new ImageIcon(getClass().getResource(imagePath)).getImage();
        } catch (Exception e) {
            System.err.println("Background image not found: " + imagePath);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            // Scale the image to fill the panel
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}

/**
 * A custom rounded button with transparent background.
 */
class RoundedButton extends JButton {
    private int cornerRadius = 20;

    public RoundedButton(String text) {
        super(text);
        setOpaque(false);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        // Enable anti-aliasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill rounded rectangle with button background color
        if (getModel().isArmed()) {
            g2.setColor(getBackground().darker());
        } else {
            g2.setColor(getBackground());
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        // Draw the text centered
        FontMetrics fm = g2.getFontMetrics();
        Rectangle stringBounds = fm.getStringBounds(getText(), g2).getBounds();
        int textX = (getWidth() - stringBounds.width) / 2;
        int textY = (getHeight() - stringBounds.height) / 2 + fm.getAscent();
        g2.setColor(getForeground());
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.width = Math.max(d.width, 100);
        d.height = Math.max(d.height, 40);
        return d;
    }
}
