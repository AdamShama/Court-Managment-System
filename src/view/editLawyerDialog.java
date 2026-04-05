package view;

import control.Court;
import enums.Gender;
import enums.Specialization;
import model.Lawyer;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class editLawyerDialog extends JDialog {

    private Lawyer lawyer;
    private JTextField idField, firstNameField, lastNameField, birthDateField, addressField, phoneField, emailField;
    private JComboBox<Gender> genderCombo;
    private JComboBox<Specialization> specializationCombo;
    private JTextField licenseField, salaryField;
    private Court court;

    public editLawyerDialog(Frame parent, Lawyer lawyer) {
        super(parent, "Edit Lawyer", true);
        this.lawyer = lawyer;
        this.court = Court.getInstance();
        initComponents();
        loadLawyerData();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 10));

        idField = new JTextField();
        idField.setEditable(false); // ID is assumed immutable
        firstNameField = new JTextField();
        lastNameField = new JTextField();
        birthDateField = new JTextField();
        addressField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        genderCombo = new JComboBox<>(Gender.values());
        specializationCombo = new JComboBox<>(Specialization.values());
        licenseField = new JTextField();
        salaryField = new JTextField();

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
        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Gender:"));
        formPanel.add(genderCombo);
        formPanel.add(new JLabel("Specialization:"));
        formPanel.add(specializationCombo);
        formPanel.add(new JLabel("License Number:"));
        formPanel.add(licenseField);
        formPanel.add(new JLabel("Salary:"));
        formPanel.add(salaryField);

        add(formPanel, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> saveChanges());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadLawyerData() {
        idField.setText(String.valueOf(lawyer.getId()));
        firstNameField.setText(lawyer.getFirstName());
        lastNameField.setText(lawyer.getLastName());
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        birthDateField.setText(sdf.format(lawyer.getBirthDate()));
        addressField.setText(lawyer.getAddress());
        phoneField.setText(lawyer.getPhoneNumber());
        emailField.setText(lawyer.getEmail());
        genderCombo.setSelectedItem(lawyer.getGender());
        specializationCombo.setSelectedItem(lawyer.getSpecialization());
        licenseField.setText(String.valueOf(lawyer.getLicenseNumber()));
        salaryField.setText(String.valueOf(lawyer.getSalary()));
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
            Gender gender = (Gender) genderCombo.getSelectedItem();
            Specialization specialization = (Specialization) specializationCombo.getSelectedItem();
            int license = Integer.parseInt(licenseField.getText().trim());
            double salary = Double.parseDouble(salaryField.getText().trim());

            // Update lawyer object (assuming appropriate setters exist)
            lawyer.setFirstName(firstName);
            lawyer.setLastName(lastName);
            lawyer.setBirthDate(birthDate);
            lawyer.setAddress(address);
            lawyer.setPhoneNumber(phone);
            lawyer.setEmail(email);
            lawyer.setSpecialization(specialization);
            lawyer.setLicenseNumber(license);
            lawyer.setSalary(salary);

            JOptionPane.showMessageDialog(this, "Lawyer updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating lawyer: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
