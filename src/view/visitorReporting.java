package view;

import control.Court;
import enums.Position;
import model.Department;
import model.Judge;
import model.Lawyer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class visitorReporting extends JFrame {

    private Court court;
    private JTextField visitorNameField;
    private JRadioButton deptRadio;
    private JRadioButton judgeRadio;
    private JComboBox<String> comboBox;  // Will hold either department names or judge names

    public visitorReporting() {
        court = Court.getInstance(); // get your singleton Court

        setTitle("Visitor Reporting");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: "Your Name" label + text field
        JLabel nameLabel = new JLabel("Your Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        mainPanel.add(nameLabel, gbc);

        visitorNameField = new JTextField(15);
        visitorNameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 0;
        mainPanel.add(visitorNameField, gbc);

        // Row 1: radio buttons for "Department" or "Judge"
        deptRadio = new JRadioButton("Department");
        deptRadio.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        judgeRadio = new JRadioButton("Judge");
        judgeRadio.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        ButtonGroup group = new ButtonGroup();
        group.add(deptRadio);
        group.add(judgeRadio);

        // By default, let's select "Department"
        deptRadio.setSelected(true);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        radioPanel.add(deptRadio);
        radioPanel.add(judgeRadio);
        radioPanel.setBackground(new Color(245, 245, 245));

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        mainPanel.add(radioPanel, gbc);

        // Row 2: combo box for either departments or judges
        comboBox = new JComboBox<>();
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        populateComboBoxDepartments(); // default
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(comboBox, gbc);

        // Add listeners so that if the user clicks the "Judge" radio, we load judges
        deptRadio.addActionListener(e -> populateComboBoxDepartments());
        judgeRadio.addActionListener(e -> populateComboBoxJudges());

        // Row 3: "Report Arrival" button
        JButton reportButton = new JButton("Report Arrival");
        reportButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        reportButton.setForeground(Color.WHITE);
        reportButton.setBackground(new Color(66, 133, 244));
        reportButton.setFocusPainted(false);
        reportButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        reportButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        reportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reportVisitor();
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(reportButton, gbc);

        add(mainPanel);
    }

    private void populateComboBoxDepartments() {
        comboBox.removeAllItems();
        // Load department names from court
        // For example:
        for (Department d : court.getAllDepartments().values()) {
            comboBox.addItem(d.getName());
        }
    }

    private void populateComboBoxJudges() {
        comboBox.removeAllItems();
        // In your Court, judges are stored in allLawyers as Judge instances
        // So we can iterate over getAllLawyers().values() and check if it's a Judge
        for (Lawyer lw : court.getAllLawyers().values()) {
            if (lw instanceof Judge) {
                // For display, let's just do "Judge <lastName>"
                String displayName = "Judge " + lw.getLastName() + " (ID " + lw.getId() + ")";
                comboBox.addItem(displayName);
            }
        }
    }

    private void reportVisitor() {
        String visitorName = visitorNameField.getText().trim();
        if (visitorName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your name.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Check if the user selected "Department" or "Judge"
        boolean isDepartment = deptRadio.isSelected();
        String selectedItem = (String) comboBox.getSelectedItem();
        if (selectedItem == null || selectedItem.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a " + (isDepartment ? "department." : "judge."), 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // In a real system, you'd store this visitor info or notify staff in your data model
        // For demonstration, we'll just show a success message
        if (isDepartment) {
            // We know they selected a department
            JOptionPane.showMessageDialog(this,
                    "Visitor '" + visitorName + "' has arrived to see the department: " + selectedItem + ".\n\n" +
                    "Staff has been notified in real-time!",
                    "Arrival Reported",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            // They selected a judge
            JOptionPane.showMessageDialog(this,
                    "Visitor '" + visitorName + "' has arrived to see " + selectedItem + ".\n\n" +
                    "Staff has been notified in real-time!",
                    "Arrival Reported",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        // Optionally, close the window or clear the fields
        // this.dispose(); // or:
        visitorNameField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new visitorReporting());
    }
}
