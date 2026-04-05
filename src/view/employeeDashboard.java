package view;

import control.Court;
import enums.Gender;
import enums.Specialization;
import enums.Status;
import model.*;
import utils.UtilsMethods;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

@SuppressWarnings("serial")
public class employeeDashboard extends JFrame {

    private final Court court;
    private final int employeeId; // ID of the logged-in court employee

    public employeeDashboard(int employeeId) {
        this.employeeId = employeeId;
        this.court = Court.getInstance();

        setTitle("Employee Dashboard (Modern UI)");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Background panel that draws the image from Themes/employeedashboard.png
        BackgroundImagePanel mainPanel = new BackgroundImagePanel("/Themes/employeedashboard.png");
        mainPanel.setLayout(new BorderLayout());
        setContentPane(mainPanel);

        // Semi‐transparent panel for the title
        JPanel titlePanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                // semi‐transparent black overlay
                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        titlePanel.setPreferredSize(new Dimension(getWidth(), 80));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Employee Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // We create two main sections:
        //   1) Primary panel for main actions
        //   2) A query panel with a titled border
        // We'll place them in a single container (centerPanel).

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);

        // 1) Primary panel with 2 buttons
        JPanel primaryPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        primaryPanel.setOpaque(false);
        primaryPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Buttons for "Manage Courtrooms & Departments" and "Add/Update Cases & Accused"
        RoundedButton manageCDButton = createRoundedButton("Manage Courtrooms & Departments", e -> manageCourtroomsDepartments());
        RoundedButton casesAccusedButton = createRoundedButton("Add/Update Cases & Accused", e -> addUpdateCasesAccused());

        primaryPanel.add(manageCDButton);
        primaryPanel.add(casesAccusedButton);

        // 2) A query panel with a 2x2 grid
        JPanel queryPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        queryPanel.setOpaque(false);
        queryPanel.setBorder(BorderFactory.createTitledBorder("Employee Queries"));

        queryPanel.add(createRoundedButton("Count Cases Before Date", e -> countCasesBefore()));
        queryPanel.add(createRoundedButton("Inactive Cases by Department", e -> inactiveCasesByDepartment()));
        queryPanel.add(createRoundedButton("Find Suitable Lawyer", e -> findSuitableLawyer()));
        queryPanel.add(createRoundedButton("Appoint New Manager", e -> appointNewManager()));

        centerPanel.add(primaryPanel, BorderLayout.NORTH);
        centerPanel.add(queryPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // South panel for a smaller logout button
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.setOpaque(false);

        RoundedButton logoutButton = createRoundedButton("Logout", e -> logout());
        // Make logout button smaller
        logoutButton.setPreferredSize(new Dimension(90, 35));
        // Optionally color it differently
        logoutButton.setBackground(new Color(220, 20, 60));

        southPanel.add(logoutButton);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // -------------------------------
    // 1) MANAGE COURTROOMS & DEPARTMENTS (Add Only)
    // -------------------------------
    private void manageCourtroomsDepartments() {
        String[] options = {
            "Add Department",
            "Add Courtroom",
            "Connect Lawyer to Department",
            "Connect Judge to Department"
        };
        int choice = JOptionPane.showOptionDialog(
                this,
                "Choose an action:",
                "Manage Courtrooms & Departments",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        switch (options[choice]) {
            case "Add Department" -> addDepartment();
            case "Add Courtroom" -> addCourtroom();
            case "Connect Lawyer to Department" -> connectLawyerToDepartment();
            case "Connect Judge to Department" -> connectJudgeToDepartment();
        }
    }

    private void addDepartment() {
        try {
            String depNumStr = JOptionPane.showInputDialog(this, "Enter Department Number :");
            if (depNumStr == null || depNumStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Department number is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int depNum = Integer.parseInt(depNumStr.trim());

            String depName = JOptionPane.showInputDialog(this, "Enter Department Name :");
            if (depName == null || depName.isBlank() || !depName.matches("[A-Za-z ]+")) {
                JOptionPane.showMessageDialog(this, "Department name must contain only alphabets and spaces.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Default building and specialization
            String building = "Main Building";
            Specialization spec = Specialization.family; // example default specialization

            Department newDep = new Department(depNum, depName, null, building, spec);
            boolean success = court.addDepartment(newDep);
            if (success) {
                JOptionPane.showMessageDialog(this, "Department added successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add department (may already exist or error).");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Department number must be an integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding department: " + ex.getMessage());
        }
    }

    private void addCourtroom() {
        try {
            String crNumStr = JOptionPane.showInputDialog(this, "Enter Courtroom Number :");
            if (crNumStr == null || crNumStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Courtroom number is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int crNum = Integer.parseInt(crNumStr.trim());

            String depNumStr = JOptionPane.showInputDialog(this, "Enter Department Number for this Courtroom:");
            if (depNumStr == null || depNumStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Department number is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int depNum = Integer.parseInt(depNumStr.trim());

            Department dep = court.getRealDepartment(depNum);
            if (dep == null) {
                JOptionPane.showMessageDialog(this, "Department not found. Please add the department first.");
                return;
            }

            Courtroom cr = new Courtroom(crNum, dep);
            boolean success = court.addCourtroom(cr);
            if (success) {
                JOptionPane.showMessageDialog(this, "Courtroom added successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add courtroom (may already exist or error).");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Courtroom and Department numbers must be integers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding courtroom: " + ex.getMessage());
        }
    }

    private void connectLawyerToDepartment() {
        try {
            String lawyerIdStr = JOptionPane.showInputDialog(this, "Enter Lawyer ID :");
            if (lawyerIdStr == null || lawyerIdStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lawyer ID is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int lawyerId = Integer.parseInt(lawyerIdStr.trim());

            Lawyer lw = court.getRealLawyer(lawyerId);
            if (lw == null || (lw instanceof Judge)) {
                JOptionPane.showMessageDialog(this, "Lawyer not found (or this ID belongs to a Judge).", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String depNumStr = JOptionPane.showInputDialog(this, "Enter Department Number to connect to :");
            if (depNumStr == null || depNumStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Department number is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int depNum = Integer.parseInt(depNumStr.trim());

            Department dep = court.getRealDepartment(depNum);
            if (dep == null) {
                JOptionPane.showMessageDialog(this, "Department not found.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = court.addLawyerToDepartment(dep, lw);
            if (success) {
                JOptionPane.showMessageDialog(this, "Lawyer connected to department successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to connect lawyer (may already be connected or error).");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Lawyer ID and Department number must be integers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error connecting lawyer: " + ex.getMessage());
        }
    }

    private void connectJudgeToDepartment() {
        try {
            String judgeIdStr = JOptionPane.showInputDialog(this, "Enter Judge ID :");
            if (judgeIdStr == null || judgeIdStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Judge ID is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int judgeId = Integer.parseInt(judgeIdStr.trim());

            Judge jg = court.getRealJudge(judgeId);
            if (jg == null) {
                JOptionPane.showMessageDialog(this, "Judge not found for ID: " + judgeId, "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String depNumStr = JOptionPane.showInputDialog(this, "Enter Department Number to connect to :");
            if (depNumStr == null || depNumStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Department number is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int depNum = Integer.parseInt(depNumStr.trim());

            Department dep = court.getRealDepartment(depNum);
            if (dep == null) {
                JOptionPane.showMessageDialog(this, "Department not found.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = court.addJudgeToDepartment(dep, jg);
            if (success) {
                JOptionPane.showMessageDialog(this, "Judge connected to department successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to connect judge (may already be connected or error).");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Judge ID and Department number must be integers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error connecting judge: " + ex.getMessage());
        }
    }

    // -----------------------------------------
    // 2) ADD/UPDATE CASES & ACCUSED (Add Only)
    // -----------------------------------------
    private void addUpdateCasesAccused() {
        String[] options = {
            "Add Case",
            "Add Accused",
            "Update Case (e.g., Assign Judge)"
        };
        int choice = JOptionPane.showOptionDialog(
                this,
                "Choose an action:",
                "Add/Update Cases & Accused",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        switch (options[choice]) {
            case "Add Case" -> addCase();
            case "Add Accused" -> addAccused();
            case "Update Case (e.g., Assign Judge)" -> updateCaseDetails();
        }
    }

    private void addCase() {
        try {
            // Select case type
            String[] caseTypes = {"Family", "Criminal", "Financial"};
            int t = JOptionPane.showOptionDialog(
                    this,
                    "Select Case Type:",
                    "Case Type",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    caseTypes,
                    caseTypes[0]
            );
            if (t == JOptionPane.CLOSED_OPTION) return;

            // Get Accused ID
            String accusedIdStr = JOptionPane.showInputDialog(this, "Enter Accused ID for this case:");
            if (accusedIdStr == null || accusedIdStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Accused ID is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int accusedId = Integer.parseInt(accusedIdStr.trim());
            Accused accused = court.getRealAccused(accusedId);
            if (accused == null) {
                JOptionPane.showMessageDialog(this, "Accused not found. Please add the Accused first.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Get Lawyer ID
            String lawyerIdStr = JOptionPane.showInputDialog(this, "Enter Lawyer ID for this case:");
            if (lawyerIdStr == null || lawyerIdStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lawyer ID is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int lawyerId = Integer.parseInt(lawyerIdStr.trim());
            Lawyer lawyer = court.getRealLawyer(lawyerId);
            if (lawyer == null) {
                JOptionPane.showMessageDialog(this, "Lawyer not found. Please connect a lawyer first.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Date openedDate = new Date();
            Status status = Status.inProcess;
            Verdict verdict = null;

            Case newCase;
            if (caseTypes[t].equals("Family")) {
                newCase = new FamilyCase(accused, openedDate, status, Specialization.family, lawyer, verdict, accused, "N/A");
            } else if (caseTypes[t].equals("Criminal")) {
                newCase = new CriminalCase(accused, openedDate, status, Specialization.criminal, lawyer, verdict, accused, "N/A", "N/A");
            } else {
                newCase = new FinancialCase(accused, openedDate, status, Specialization.damages, lawyer, verdict, 0, "N/A");
            }

            boolean success = false;
            if (newCase instanceof FamilyCase) {
                success = court.addFamilyCase((FamilyCase) newCase);
            } else if (newCase instanceof CriminalCase) {
                success = court.addCriminalCase((CriminalCase) newCase);
            } else if (newCase instanceof FinancialCase) {
                success = court.addFinancialCase((FinancialCase) newCase);
            }

            if (success) {
                JOptionPane.showMessageDialog(this, "Case added successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add case (it may already exist or an error occurred).");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Accused ID and Lawyer ID must be integers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding case: " + ex.getMessage());
        }
    }

    private void addAccused() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));

        JTextField idField = new JTextField();
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField birthDateField = new JTextField();  // e.g. dd/MM/yyyy
        JTextField addressField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField genderField = new JTextField(); // M/F
        JTextField jobField = new JTextField();

        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("First Name :"));
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name :"));
        panel.add(lastNameField);
        panel.add(new JLabel("Birth Date (dd/mm/yyyy):"));
        panel.add(birthDateField);
        panel.add(new JLabel("Address:"));
        panel.add(addressField);
        panel.add(new JLabel("Phone Number :"));
        panel.add(phoneField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Gender (M/F):"));
        panel.add(genderField);
        panel.add(new JLabel("Job :"));
        panel.add(jobField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Accused",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                if (!firstName.matches("[A-Za-z]+")) {
                    JOptionPane.showMessageDialog(this, "First name must be alphabetic.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (!lastName.matches("[A-Za-z]+")) {
                    JOptionPane.showMessageDialog(this, "Last name must be alphabetic.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String birthDateStr = birthDateField.getText().trim();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                Date birthDate = sdf.parse(birthDateStr);

                String address = addressField.getText().trim();
                String phone = phoneField.getText().trim();
                if (!phone.matches("[0-9]+") || phone.length() > 10) {
                    JOptionPane.showMessageDialog(this, "Phone number must contain only digits and be at most 10 digits.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String email = emailField.getText().trim();
                String genderInput = genderField.getText().trim().toUpperCase();
                if (!genderInput.equals("M") && !genderInput.equals("F")) {
                    JOptionPane.showMessageDialog(this, "Gender must be 'M' or 'F'.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Gender gender = Gender.valueOf(genderInput);

                String job = jobField.getText().trim();
                if (!job.matches("[A-Za-z]+")) {
                    JOptionPane.showMessageDialog(this, "Job must be alphabetic.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Accused newAccused = new Accused(id, firstName, lastName, birthDate, address, phone, email, gender, job);
                boolean success = court.addAccused(newAccused);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Accused added successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add accused (already exists or error).");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID must be an integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding accused: " + ex.getMessage());
            }
        }
    }

    private void updateCaseDetails() {
        try {
            String caseCode = JOptionPane.showInputDialog(this, "Enter Case Code to Update:");
            if (caseCode == null || caseCode.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Case code is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Case c = court.getRealCase(caseCode.trim());
            if (c == null) {
                JOptionPane.showMessageDialog(this, "Case not found.");
                return;
            }

            String judgeIdStr = JOptionPane.showInputDialog(this, "Enter Judge ID to assign :");
            if (judgeIdStr == null || judgeIdStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Judge ID is required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int judgeId = Integer.parseInt(judgeIdStr.trim());
            Judge jg = court.getRealJudge(judgeId);
            if (jg == null) {
                JOptionPane.showMessageDialog(this, "Judge not found for ID: " + judgeId);
                return;
            }

            c.setLawyer(jg);
            JOptionPane.showMessageDialog(this, "Judge assigned successfully to case " + c.getCode());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Judge ID must be an integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating case: " + ex.getMessage());
        }
    }

    // -----------------------------------------
    // 3) QUERIES
    // -----------------------------------------
    private void countCasesBefore() {
        String dateStr = JOptionPane.showInputDialog(this, "Enter a date (dd/mm/yyyy):");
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
        dispose();
        new LOGIN().setVisible(true);
    }

    // Example of saving details (unused in the UI)
    private void saveDetails() {
        try {
            Main.save();
            JOptionPane.showMessageDialog(this, "Details saved successfully!", "Save", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper method to create a "RoundedButton" with semi‐transparent black
    private RoundedButton createRoundedButton(String text, ActionListener action) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        // Make the button semi‐transparent black
        button.setBackground(new Color(0, 0, 0, 180));
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(action);
        return button;
    }

    // If you need the same style for a different color, you can replicate or adapt.

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new employeeDashboard(789).setVisible(true));
    }
}

/**
 * A custom panel that paints an image as its background.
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
            // Scale the image to fill this panel
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}

/**
 * A custom rounded-corner button for a modern look.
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
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill the rounded rectangle
        if (getModel().isArmed()) {
            g2.setColor(getBackground().darker());
        } else {
            g2.setColor(getBackground());
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        // Draw the text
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
        Dimension size = super.getPreferredSize();
        size.width = Math.max(size.width, 100);
        size.height = Math.max(size.height, 40);
        return size;
    }
}
