package view;

import model.Accused;
import javax.swing.table.AbstractTableModel;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.JOptionPane;
import enums.Gender;

public class accusedTableModel extends AbstractTableModel {

    private static final String[] COLUMN_NAMES = {
        "ID", "First Name", "Last Name", "Birth Date",
        "Address", "Phone", "Email", "Gender", "Job"
    };

    private List<Accused> accusedList;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public accusedTableModel(List<Accused> accusedList) {
        this.accusedList = accusedList;
    }

    @Override
    public int getRowCount() {
        return accusedList.size();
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
        Accused a = accusedList.get(rowIndex);
        switch (columnIndex) {
            case 0: return a.getId();
            case 1: return a.getFirstName();
            case 2: return a.getLastName();
            case 3: return sdf.format(a.getBirthDate());
            case 4: return a.getAddress();
            case 5: return a.getPhoneNumber();
            case 6: return a.getEmail();
            case 7: return a.getGender();
            case 8: return a.getJob();
        }
        return null;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        Accused a = accusedList.get(rowIndex);
        try {
            switch (columnIndex) {
                case 1:
                    a.setFirstName(aValue.toString().trim());
                    break;
                case 2:
                    a.setLastName(aValue.toString().trim());
                    break;
                case 3:
                    a.setBirthDate(sdf.parse(aValue.toString().trim()));
                    break;
                case 4:
                    a.setAddress(aValue.toString().trim());
                    break;
                case 5:
                    a.setPhoneNumber(aValue.toString().trim());
                    break;
                case 6:
                    a.setEmail(aValue.toString().trim());
                    break;
                case 7:
                    a.setGender(Gender.valueOf(aValue.toString().trim()));
                    break;
                case 8:
                    a.setJob(aValue.toString().trim());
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
