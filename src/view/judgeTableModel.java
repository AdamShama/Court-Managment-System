package view;

import model.Judge;
import javax.swing.table.AbstractTableModel;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Table model for displaying/editing a list of Judge objects in a JTable.
 */
public class judgeTableModel extends AbstractTableModel {

    private static final String[] COLUMN_NAMES = {
        "ID", "First Name", "Last Name", "Birth Date", 
        "Address", "Phone", "Email", 
        "License #", "Salary", "Experience"
        // You can add Gender or Specialization columns if you wish
    };

    private List<Judge> judges;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public judgeTableModel(List<Judge> judges) {
        this.judges = judges;
    }

    @Override
    public int getRowCount() {
        return judges.size();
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
        // We can make all columns except ID editable. 
        // Or if you want ID to be editable, remove the check.
        if (columnIndex == 0) { 
            // ID is read-only
            return false;
        }
        return true;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Judge judge = judges.get(rowIndex);
        switch (columnIndex) {
            case 0: return judge.getId();
            case 1: return judge.getFirstName();
            case 2: return judge.getLastName();
            case 3: return sdf.format(judge.getBirthDate());
            case 4: return judge.getAddress();
            case 5: return judge.getPhoneNumber();
            case 6: return judge.getEmail();
            case 7: return judge.getLicenseNumber();
            case 8: return judge.getSalary();
            case 9: return judge.getExperienceYear();
            default: return null;
        }
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        Judge judge = judges.get(rowIndex);
        try {
            switch (columnIndex) {
                case 1: // first name
                    judge.setFirstName(aValue.toString().trim());
                    break;
                case 2: // last name
                    judge.setLastName(aValue.toString().trim());
                    break;
                case 3: // birth date
                    judge.setBirthDate(sdf.parse(aValue.toString().trim()));
                    break;
                case 4: // address
                    judge.setAddress(aValue.toString().trim());
                    break;
                case 5: // phone
                    judge.setPhoneNumber(aValue.toString().trim());
                    break;
                case 6: // email
                    judge.setEmail(aValue.toString().trim());
                    break;
                case 7: // license number
                    judge.setLicenseNumber(Integer.parseInt(aValue.toString().trim()));
                    break;
                case 8: // salary
                    judge.setSalary(Double.parseDouble(aValue.toString().trim()));
                    break;
                case 9: // experience
                    judge.setExperienceYear(Integer.parseInt(aValue.toString().trim()));
                    break;
            }
            // Notify table that the data changed at this cell
            fireTableCellUpdated(rowIndex, columnIndex);
        } catch (ParseException | NumberFormatException e) {
            // If there's an error parsing input, revert or show a message
            // For simplicity, just show an error dialog
            // and do not change the underlying field
            javax.swing.JOptionPane.showMessageDialog(null,
                "Invalid input: " + e.getMessage(), 
                "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
}
