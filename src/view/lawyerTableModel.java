package view;

import model.Lawyer;
import javax.swing.table.AbstractTableModel;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.JOptionPane;
import enums.Specialization;
import enums.Gender;

public class lawyerTableModel extends AbstractTableModel {

    private static final String[] COLUMN_NAMES = {
        "ID", "First Name", "Last Name", "Birth Date",
        "Address", "Phone", "Email",
        "Gender", "Specialization", "License #", "Salary"
    };

    private List<Lawyer> lawyers;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public lawyerTableModel(List<Lawyer> lawyers) {
        this.lawyers = lawyers;
    }

    @Override
    public int getRowCount() {
        return lawyers.size();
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
        // ID is read-only
        return (columnIndex != 0);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Lawyer l = lawyers.get(rowIndex);
        switch (columnIndex) {
            case 0: return l.getId();
            case 1: return l.getFirstName();
            case 2: return l.getLastName();
            case 3: return sdf.format(l.getBirthDate());
            case 4: return l.getAddress();
            case 5: return l.getPhoneNumber();
            case 6: return l.getEmail();
            case 7: return l.getGender();
            case 8: return l.getSpecialization();
            case 9: return l.getLicenseNumber();
            case 10: return l.getSalary();
        }
        return null;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        Lawyer l = lawyers.get(rowIndex);
        try {
            switch (columnIndex) {
                case 1:
                    l.setFirstName(aValue.toString().trim());
                    break;
                case 2:
                    l.setLastName(aValue.toString().trim());
                    break;
                case 3:
                    l.setBirthDate(sdf.parse(aValue.toString().trim()));
                    break;
                case 4:
                    l.setAddress(aValue.toString().trim());
                    break;
                case 5:
                    l.setPhoneNumber(aValue.toString().trim());
                    break;
                case 6:
                    l.setEmail(aValue.toString().trim());
                    break;
                case 7:
                    // Convert from string to enum if needed
                    l.setGender(Gender.valueOf(aValue.toString().trim()));
                    break;
                case 8:
                    l.setSpecialization(Specialization.valueOf(aValue.toString().trim()));
                    break;
                case 9:
                    l.setLicenseNumber(Integer.parseInt(aValue.toString().trim()));
                    break;
                case 10:
                    l.setSalary(Double.parseDouble(aValue.toString().trim()));
                    break;
            }
            fireTableCellUpdated(rowIndex, columnIndex);
        } catch (ParseException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null,
                "Invalid input: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
