package view;

import control.Court;
import enums.Status;
import model.Case;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class smartCaseManagmentWindow extends JFrame {

    private Court court;

    // Filters
    private JComboBox<Status> statusCombo;
    private JTextField defendantNameField;
    private JTextField offenseTypeField; // or specialization
    private JTextField dateField; // e.g., dd/MM/yyyy

    private JTextArea resultsArea;

    public smartCaseManagmentWindow() {
        court = Court.getInstance();
        setTitle("Smart Case Management");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Top panel with filters
        JPanel filterPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filters"));

        filterPanel.add(new JLabel("Status:"));
        statusCombo = new JComboBox<>(Status.values());
        filterPanel.add(statusCombo);

        filterPanel.add(new JLabel("Defendant Name:"));
        defendantNameField = new JTextField();
        filterPanel.add(defendantNameField);

        filterPanel.add(new JLabel("Offense Type (specialization):"));
        offenseTypeField = new JTextField();
        filterPanel.add(offenseTypeField);

        filterPanel.add(new JLabel("Date Opened (dd/MM/yyyy):"));
        dateField = new JTextField();
        filterPanel.add(dateField);

        mainPanel.add(filterPanel, BorderLayout.NORTH);

        // Center area for results
        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        mainPanel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel();
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> performSearch());
        buttonPanel.add(searchButton);

        JButton showAllButton = new JButton("Show All");
        showAllButton.addActionListener(e -> showAllCases());
        buttonPanel.add(showAllButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void performSearch() {
        resultsArea.setText("");
        // Gather filter inputs
        Status selectedStatus = (Status) statusCombo.getSelectedItem();
        String defendantName = defendantNameField.getText().trim().toLowerCase();
        String offenseType = offenseTypeField.getText().trim().toLowerCase();
        String dateStr = dateField.getText().trim();

        // Filter court.getAllCases() accordingly
        // This is a simple example
        for (Case c : court.getAllCases().values()) {
            // Check status
            if (c.getCaseStatus() != selectedStatus) continue;
            // Check defendant name (if c.getAccused() name matches)
            String accName = (c.getAccused().getFirstName() + " " + c.getAccused().getLastName()).toLowerCase();
            if (!accName.contains(defendantName) && !defendantName.isEmpty()) continue;
            // Check offense type if c.getCaseType().toString() matches offenseType
            if (!offenseType.isEmpty() && !c.getCaseType().toString().toLowerCase().contains(offenseType)) continue;
            // Check date if needed

            // If it passes all filters, show it
            resultsArea.append("Case Code: " + c.getCode() + ", Status: " + c.getCaseStatus() + 
                    ", Defendant: " + accName + "\n");
        }
    }

    private void showAllCases() {
        resultsArea.setText("");
        for (Case c : court.getAllCases().values()) {
            resultsArea.append("Case Code: " + c.getCode() + ", Status: " + c.getCaseStatus() + 
                    ", Defendant: " + c.getAccused().getFirstName() + " " + c.getAccused().getLastName() + "\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new smartCaseManagmentWindow().setVisible(true));
    }
}
