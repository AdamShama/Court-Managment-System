package view;

import control.Court;
import enums.Gender;
import model.Accused;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class editAccusedDialog extends JDialog {

    private Accused accused;
    private JTextField idField, firstNameField, lastNameField, birthDateField, addressField, phoneField, emailField, jobField;
    private JComboBox<Gender> genderCombo;
    private Court court;

    public editAccusedDialog(Frame parent, Accused accused) {
        super(parent, "Edit Accused", true);
        this.accused = accused;
        this.court = Court.getInstance();
        initComponents();
        loadAccusedData();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 10));

        idField = new JTextField();
        idField.setEditable(false);
        firstNameField = new JTextField();
        lastNameField = new JTextField();
        birthDateField = new JTextField();
        addressField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        jobField = new JTextField();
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
        formPanel.add(new JLabel("Job:"));
        formPanel.add(jobField);
        formPanel.add(new JLabel("Gender:"));
        formPanel.add(genderCombo);

        add(formPanel, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> saveChanges());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadAccusedData() {
        idField.setText(String.valueOf(accused.getId()));
        firstNameField.setText(accused.getFirstName());
        lastNameField.setText(accused.getLastName());
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        birthDateField.setText(sdf.format(accused.getBirthDate()));
        addressField.setText(accused.getAddress());
        phoneField.setText(accused.getPhoneNumber());
        emailField.setText(accused.getEmail());
        jobField.setText(accused.getJob());
        genderCombo.setSelectedItem(accused.getGender());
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
            String job = jobField.getText().trim();
            enums.Gender gender = (enums.Gender) genderCombo.getSelectedItem();

            accused.setFirstName(firstName);
            accused.setLastName(lastName);
            accused.setBirthDate(birthDate);
            accused.setAddress(address);
            accused.setPhoneNumber(phone);
            accused.setEmail(email);
            accused.setJob(job);

            JOptionPane.showMessageDialog(this, "Accused updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating accused: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
