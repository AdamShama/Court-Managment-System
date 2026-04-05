package view;

import control.Court;
import enums.Gender;
import model.Testimony;
import model.Witness;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class WitnessTestimonyWindow extends JFrame {

    private Court court;

    public WitnessTestimonyWindow() {
        court = Court.getInstance();
        setTitle("Public Testimony Documentation");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Document a Testimony (No Login Required)");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0; 
        gbc.gridy = 0; 
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Reset gridwidth for next fields
        gbc.gridwidth = 1;

        // Witness Name
        JLabel nameLabel = new JLabel("Witness Name:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(nameField, gbc);

        // Gender
        JLabel genderLabel = new JLabel("Gender:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(genderLabel, gbc);

        JComboBox<Gender> genderCombo = new JComboBox<>(Gender.values());
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(genderCombo, gbc);

        // Testimony content
        JLabel testimonyLabel = new JLabel("Testimony Content:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(testimonyLabel, gbc);

        JTextArea testimonyArea = new JTextArea(5, 20);
        testimonyArea.setLineWrap(true);
        testimonyArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(testimonyArea);
        gbc.gridx = 1;
        gbc.gridy = 3;
        mainPanel.add(scrollPane, gbc);

        // Character counter label
        JLabel charCountLabel = new JLabel("0 characters");
        gbc.gridx = 1;
        gbc.gridy = 4;
        mainPanel.add(charCountLabel, gbc);

        // Add a document listener to update charCountLabel
        testimonyArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateCount();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                updateCount();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                updateCount();
            }
            private void updateCount() {
                int count = testimonyArea.getText().length();
                charCountLabel.setText(count + " characters");
            }
        });

        // Submit button
        JButton submitButton = new JButton("Submit Testimony");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        mainPanel.add(submitButton, gbc);

        // Submit action
        submitButton.addActionListener(e -> {
            try {
                // Gather witness data
                String witnessName = nameField.getText().trim();
                if (witnessName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "Please enter a witness name!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Gender gender = (Gender) genderCombo.getSelectedItem();

                // Create a minimal Witness object
                // Generate a random ID or you could ask user for ID
                int witnessId = (int)(Math.random() * 100000);

                // For demonstration, we use placeholders for lastName, address, phone, email
                Witness w = new Witness(
                        witnessId,
                        witnessName,
                        "(NoLastName)",
                        null,             // no birth date
                        "Public Address",
                        "000-000-0000",
                        "public@example.com",
                        gender
                );

                // Testimony content
                String content = testimonyArea.getText().trim();
                if (content.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "Please enter testimony content!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Create a Testimony with no specific Case (null), or adapt if you have a real Case
                Testimony t = new Testimony(null, content, w);

                // Add the witness if not in system
                if (court.getRealWitness(witnessId) == null) {
                    if (!court.addWitness(w)) {
                        JOptionPane.showMessageDialog(this, 
                            "Failed to add new witness. Possibly ID already exists.", 
                            "Add Witness Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                // Now call court.addTestimony(t)
                if (court.addTestimony(t)) {
                    JOptionPane.showMessageDialog(this, 
                        "Testimony submitted successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to submit testimony.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Submission Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(mainPanel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WitnessTestimonyWindow().setVisible(true));
    }
}
