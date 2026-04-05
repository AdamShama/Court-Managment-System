package view;

import control.Court;
import enums.Gender;
import enums.Specialization;
import model.Judge;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class editJudgeDialog extends JDialog {

    private Judge judge;
    private JTextField idField, firstNameField, lastNameField, birthDateField, addressField, phoneField, emailField;
    private JComboBox<Gender> genderCombo;
    private JComboBox<Specialization> specializationCombo;
    private JTextField licenseField, salaryField, experienceField;
    private Court court;

    public editJudgeDialog(Frame parent, Judge judge) {
        super(parent, "Edit Judge", true);
        this.judge = judge;
        this.court = Court.getInstance();
        initComponents();
        loadJudgeData();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(11, 2, 10, 10));

        idField = new JTextField();
        idField.setEditable(false);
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
        experienceField = new JTextField();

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
        formPanel.add(new JLabel("Experience (Years):"));
        formPanel.add(experienceField);

        add(formPanel, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> saveChanges());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadJudgeData() {
        idField.setText(String.valueOf(judge.getId()));
        firstNameField.setText(judge.getFirstName());
        lastNameField.setText(judge.getLastName());
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        birthDateField.setText(sdf.format(judge.getBirthDate()));
        addressField.setText(judge.getAddress());
        phoneField.setText(judge.getPhoneNumber());
        emailField.setText(judge.getEmail());
        genderCombo.setSelectedItem(judge.getGender());
        specializationCombo.setSelectedItem(judge.getSpecialization());
        licenseField.setText(String.valueOf(judge.getLicenseNumber()));
        salaryField.setText(String.valueOf(judge.getSalary()));
        experienceField.setText(String.valueOf(judge.getExperienceYear()));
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
            int experience = Integer.parseInt(experienceField.getText().trim());

            judge.setFirstName(firstName);
            judge.setLastName(lastName);
            judge.setBirthDate(birthDate);
            judge.setAddress(address);
            judge.setPhoneNumber(phone);
            judge.setEmail(email);
            judge.setSpecialization(specialization);
            judge.setLicenseNumber(license);
            judge.setSalary(salary);
            judge.setExperienceYear(experience);

            JOptionPane.showMessageDialog(this, "Judge updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating judge: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
