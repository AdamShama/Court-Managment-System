package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VisitorReportingWindow extends JFrame {

    private JTextField visitorNameField;
    private JTextField visitorIDField;
    private JTextArea reportArea;

    public VisitorReportingWindow() {
        setTitle("Visitor Reporting");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel nameLabel = new JLabel("Visitor Name:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(nameLabel, gbc);

        visitorNameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(visitorNameField, gbc);

        JLabel idLabel = new JLabel("Visitor ID:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(idLabel, gbc);

        visitorIDField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(visitorIDField, gbc);

        JLabel reportLabel = new JLabel("Incident Report:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(reportLabel, gbc);

        reportArea = new JTextArea(10, 30);
        JScrollPane scrollPane = new JScrollPane(reportArea);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(scrollPane, gbc);

        JButton submitButton = new JButton("Submit Report");
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = visitorNameField.getText().trim();
                String id = visitorIDField.getText().trim();
                String report = reportArea.getText().trim();
                if (name.isEmpty() || id.isEmpty() || report.isEmpty()) {
                    JOptionPane.showMessageDialog(VisitorReportingWindow.this, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    // In a future integration, wrap control call in try/catch
                    JOptionPane.showMessageDialog(VisitorReportingWindow.this, "Report Submitted!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(submitButton, gbc);

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VisitorReportingWindow().setVisible(true));
    }
}
