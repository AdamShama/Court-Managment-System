package view;

import control.Court;
import enums.Gender;
import model.Witness;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class editWitnessDialog extends JDialog {

    private Witness witness;
    private JTextField idField, firstNameField, lastNameField, birthDateField, addressField, phoneField, emailField;
    private JComboBox<Gender> genderCombo;
    private Court court;

    public editWitnessDialog(Frame parent, Witness witness) {
        super(parent, "Edit Witness", true);
        this.witness = witness;
        this.court = Court.getInstance();
        initComponents();
        loadWitnessData();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));

        idField = new JTextField();
        idField.setEditable(false);
        firstNameField = new JTextField();
        lastNameField = new JTextField();
        birthDateField = new JTextField();
        addressField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        genderCombo = new JComboBox<>(enums.Gender.values());

        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("Birth Date (dd/MM/yyyy):"));
        formPanel.add(birthDateField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Gender:"));
        formPanel.add(genderCombo);

        add(formPanel, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> saveChanges());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadWitnessData() {
        idField.setText(String.valueOf(witness.getId()));
        firstNameField.setText(witness.getFirstName());
        lastNameField.setText(witness.getLastName());
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        birthDateField.setText(sdf.format(witness.getBirthDate()));
        addressField.setText(witness.getAddress());
        phoneField.setText(witness.getPhoneNumber());
        emailField.setText(witness.getEmail());
        genderCombo.setSelectedItem(witness.getGender());
    }

    private void saveChanges() {
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            java.util.Date birthDate = sdf.parse(birthDateField.getText().trim());
            String address = addressField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            enums.Gender gender = (enums.Gender) genderCombo.getSelectedItem();

            witness.setFirstName(firstName);
            witness.setLastName(lastName);
            witness.setBirthDate(birthDate);
            witness.setAddress(address);
            witness.setPhoneNumber(phone);
            witness.setEmail(email);

            JOptionPane.showMessageDialog(this, "Witness updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating witness: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
