package view;

import model.Case;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class caseTableModel extends AbstractTableModel {
    private final List<Case> caseList;
    private final String[] columnNames = {"Code", "Accused", "Opened Date", "Status", "Case Type", "Lawyer"};
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public caseTableModel(List<Case> caseList) {
        this.caseList = caseList;
    }

    @Override
    public int getRowCount() {
        return caseList.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Case c = caseList.get(rowIndex);
        switch(columnIndex) {
            case 0:
                return c.getCode();
            case 1:
                return c.getAccused(); // Assumes toString() is overridden for Accused
            case 2:
                return sdf.format(c.getOpenedDate());
            case 3:
                return c.getCaseStatus();
            case 4:
                return c.getCaseType();
            case 5:
                return c.getLawyer();
            default:
                return null;
        }
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
}
