package view;

import control.Court;
import enums.Gender;
import enums.Position;
import model.Employee;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class editEmployeeDialog extends JDialog {

    private Employee employee;
    private JTextField idField, firstNameField, lastNameField, birthDateField, workStartDateField, addressField, phoneField, emailField, salaryField;
    private JComboBox<Gender> genderCombo;
    private JComboBox<Position> positionCombo;
    private Court court;

    public editEmployeeDialog(Frame parent, Employee employee) {
        super(parent, "Edit Employee", true);
        this.employee = employee;
        this.court = Court.getInstance();
        initComponents();
        loadEmployeeData();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(9, 2, 10, 10));

        idField = new JTextField();
        idField.setEditable(false);
        firstNameField = new JTextField();
        lastNameField = new JTextField();
        birthDateField = new JTextField();
        workStartDateField = new JTextField();
        addressField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        salaryField = new JTextField();
        genderCombo = new JComboBox<>(Gender.values());
        positionCombo = new JComboBox<>(Position.values());

        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("Birth Date (dd/MM/yyyy):"));
        formPanel.add(birthDateField);
        formPanel.add(new JLabel("Work Start Date (dd/MM/yyyy):"));
        formPanel.add(workStartDateField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Salary:"));
        formPanel.add(salaryField);
        formPanel.add(new JLabel("Gender:"));
        formPanel.add(genderCombo);
        formPanel.add(new JLabel("Position:"));
        formPanel.add(positionCombo);

        add(formPanel, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> saveChanges());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadEmployeeData() {
        idField.setText(String.valueOf(employee.getId()));
        firstNameField.setText(employee.getFirstName());
        lastNameField.setText(employee.getLastName());
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        birthDateField.setText(sdf.format(employee.getBirthDate()));
        workStartDateField.setText(sdf.format(employee.getWorkStartDate()));
        addressField.setText(employee.getAddress());
        phoneField.setText(employee.getPhoneNumber());
        emailField.setText(employee.getEmail());
        salaryField.setText(String.valueOf(employee.getSalary()));
        genderCombo.setSelectedItem(employee.getGender());
        positionCombo.setSelectedItem(employee.getPosition());
    }

    private void saveChanges() {
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            java.util.Date birthDate = sdf.parse(birthDateField.getText().trim());
            java.util.Date workStartDate = sdf.parse(workStartDateField.getText().trim());
            String address = addressField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText().trim());
            Gender gender = (Gender) genderCombo.getSelectedItem();
            Position position = (Position) positionCombo.getSelectedItem();

            employee.setFirstName(firstName);
            employee.setLastName(lastName);
            employee.setBirthDate(birthDate);
            employee.setWorkStartDate(workStartDate);
            employee.setAddress(address);
            employee.setPhoneNumber(phone);
            employee.setEmail(email);
            employee.setSalary(salary);
            employee.setPosition(position);

            JOptionPane.showMessageDialog(this, "Employee updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating employee: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
