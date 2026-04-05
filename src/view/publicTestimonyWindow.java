package view;

import control.Court;
import enums.Gender;
import model.Case;
import model.Testimony;
import model.Witness;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class publicTestimonyWindow extends JFrame {

    private Court court;

    public publicTestimonyWindow() {
        court = Court.getInstance();
        setTitle("Public Testimony Documentation");
        setSize(700, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Document a Testimony (No Login Required)");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;

        JLabel nameLabel = new JLabel("Witness First Name:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(nameField, gbc);

        JLabel lastNameLabel = new JLabel("Witness Last Name:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(lastNameLabel, gbc);

        JTextField lastNameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(lastNameField, gbc);

        JLabel birthDateLabel = new JLabel("Birth Date (dd/MM/yyyy):");
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(birthDateLabel, gbc);

        JTextField birthDateField = new JTextField("dd/MM/yyyy", 10);
        gbc.gridx = 1;
        gbc.gridy = 3;
        mainPanel.add(birthDateField, gbc);

        JLabel genderLabel = new JLabel("Gender:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(genderLabel, gbc);

        JComboBox<Gender> genderCombo = new JComboBox<>(Gender.values());
        gbc.gridx = 1;
        gbc.gridy = 4;
        mainPanel.add(genderCombo, gbc);

        JLabel caseLabel = new JLabel("Case Code:");
        gbc.gridx = 0;
        gbc.gridy = 5;
        mainPanel.add(caseLabel, gbc);

        JComboBox<String> caseCombo = new JComboBox<>();
        for (String caseCode : court.getAllCases().keySet()) {
            caseCombo.addItem(caseCode);
        }
        gbc.gridx = 1;
        gbc.gridy = 5;
        mainPanel.add(caseCombo, gbc);

        JLabel testimonyLabel = new JLabel("Testimony Content:");
        gbc.gridx = 0;
        gbc.gridy = 6;
        mainPanel.add(testimonyLabel, gbc);

        JTextArea testimonyArea = new JTextArea(5, 20);
        testimonyArea.setLineWrap(true);
        testimonyArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(testimonyArea);
        gbc.gridx = 1;
        gbc.gridy = 6;
        mainPanel.add(scrollPane, gbc);

        JButton submitButton = new JButton("Submit Testimony");
        submitButton.addActionListener(e -> {
            try {
                String firstName = nameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String dateStr = birthDateField.getText().trim();
                Gender gender = (Gender) genderCombo.getSelectedItem();
                String content = testimonyArea.getText().trim();
                String selectedCaseCode = (String) caseCombo.getSelectedItem();

                if (firstName.isEmpty() || lastName.isEmpty() || content.isEmpty() || selectedCaseCode == null) {
                    JOptionPane.showMessageDialog(this,
                            "Please fill all fields and choose a case.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                Date birthDate = sdf.parse(dateStr);

                Case selectedCase = court.getRealCase(selectedCaseCode);
                if (selectedCase == null) {
                    JOptionPane.showMessageDialog(this,
                            "Selected case was not found.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int witnessId = generateUniqueWitnessId();

                Witness w = new Witness(
                        witnessId,
                        firstName,
                        lastName,
                        birthDate,
                        "Public Address",
                        "000-000-0000",
                        "public@example.com",
                        gender
                );

                String fullContent = "[Public Testimony] " + content;
                Testimony t = new Testimony(selectedCase, fullContent, w);

                if (court.addTestimony(t)) {
                    JOptionPane.showMessageDialog(this, "Testimony submitted successfully!");
                    nameField.setText("");
                    lastNameField.setText("");
                    birthDateField.setText("dd/MM/yyyy");
                    testimonyArea.setText("");
                    genderCombo.setSelectedIndex(0);
                    if (caseCombo.getItemCount() > 0) {
                        caseCombo.setSelectedIndex(0);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to submit testimony.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        mainPanel.add(submitButton, gbc);

        add(mainPanel);
    }

    private int generateUniqueWitnessId() {
        int maxId = 100000;
        for (Integer id : court.getAllWitnesses().keySet()) {
            if (id > maxId) {
                maxId = id;
            }
        }
        return maxId + 1;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new publicTestimonyWindow().setVisible(true));
    }
}