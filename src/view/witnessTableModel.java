package view;

import model.Witness;
import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.List;

public class witnessTableModel extends AbstractTableModel {

    private final List<Witness> witnessList;
    private final String[] columnNames = {
        "Witness ID",
        "First Name",
        "Last Name",
        "Birth Date",
        "Address",
        "Phone Number",
        "Email",
        "Gender"
    };
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public witnessTableModel(List<Witness> witnessList) {
        this.witnessList = witnessList;
    }

    @Override
    public int getRowCount() {
        return witnessList.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Witness w = witnessList.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return w.getId();
            case 1:
                return w.getFirstName();
            case 2:
                return w.getLastName();
            case 3:
                // Format birth date
                return (w.getBirthDate() != null) ? sdf.format(w.getBirthDate()) : "N/A";
            case 4:
                return w.getAddress();
            case 5:
                return w.getPhoneNumber();
            case 6:
                return w.getEmail();
            case 7:
                return w.getGender();
            default:
                return null;
        }
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
}
