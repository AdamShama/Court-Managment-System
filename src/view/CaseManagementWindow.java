package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CaseManagementWindow extends JFrame {

    private JTextField caseIDField;
    private JTextArea caseDetailsArea;

    public CaseManagementWindow() {
        setTitle("Case Management");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel caseIDLabel = new JLabel("Enter Case ID:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(caseIDLabel, gbc);

        caseIDField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(caseIDField, gbc);

        JLabel caseDetailsLabel = new JLabel("Case Details:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(caseDetailsLabel, gbc);

        caseDetailsArea = new JTextArea(10, 30);
        caseDetailsArea.setLineWrap(true);
        caseDetailsArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(caseDetailsArea);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(scrollPane, gbc);

        JButton fetchCaseButton = new JButton("Fetch Case");
        fetchCaseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String caseID = caseIDField.getText().trim();
                if (caseID.isEmpty()) {
                    JOptionPane.showMessageDialog(CaseManagementWindow.this, "Please enter a Case ID!", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    try {
                        // Future integration: call control method to fetch case details
                        // Example:
                        // Case c = Court.getInstance().getRealCase(caseID);
                        // caseDetailsArea.setText(c.toString());
                        caseDetailsArea.setText("Fetching details for Case ID: " + caseID);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(CaseManagementWindow.this, "Error fetching case: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(fetchCaseButton, gbc);

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CaseManagementWindow().setVisible(true));
    }
}
