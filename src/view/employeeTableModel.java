package view;

import model.Employee;
import javax.swing.table.AbstractTableModel;

import Exceptions.NegativeSalaryException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.JOptionPane;
import enums.Position;
import enums.Gender;

public class employeeTableModel extends AbstractTableModel {

    private static final String[] COLUMN_NAMES = {
        "ID", "First Name", "Last Name", "Birth Date",
        "Address", "Phone", "Email",
        "Gender", "Work Start Date", "Salary", "Position"
    };

    private List<Employee> employees;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public employeeTableModel(List<Employee> employees) {
        this.employees = employees;
    }

    @Override
    public int getRowCount() {
        return employees.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return (columnIndex != 0); // ID read-only
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Employee emp = employees.get(rowIndex);
        switch (columnIndex) {
            case 0: return emp.getId();
            case 1: return emp.getFirstName();
            case 2: return emp.getLastName();
            case 3: return sdf.format(emp.getBirthDate());
            case 4: return emp.getAddress();
            case 5: return emp.getPhoneNumber();
            case 6: return emp.getEmail();
            case 7: return emp.getGender();
            case 8: return sdf.format(emp.getWorkStartDate());
            case 9: return emp.getSalary();
            case 10: return emp.getPosition();
        }
        return null;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        Employee emp = employees.get(rowIndex);
        try {
            switch (columnIndex) {
                case 1:
                    emp.setFirstName(aValue.toString().trim());
                    break;
                case 2:
                    emp.setLastName(aValue.toString().trim());
                    break;
                case 3:
                    emp.setBirthDate(sdf.parse(aValue.toString().trim()));
                    break;
                case 4:
                    emp.setAddress(aValue.toString().trim());
                    break;
                case 5:
                    emp.setPhoneNumber(aValue.toString().trim());
                    break;
                case 6:
                    emp.setEmail(aValue.toString().trim());
                    break;
                case 7:
                    emp.setGender(Gender.valueOf(aValue.toString().trim()));
                    break;
                case 8:
                    emp.setWorkStartDate(sdf.parse(aValue.toString().trim()));
                    break;
                case 9:
                    emp.setSalary(Double.parseDouble(aValue.toString().trim()));
                    break;
                case 10:
                    emp.setPosition(Position.valueOf(aValue.toString().trim()));
                    break;
            }
            fireTableCellUpdated(rowIndex, columnIndex);
        } catch (ParseException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null,
                "Invalid input: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NegativeSalaryException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
}
