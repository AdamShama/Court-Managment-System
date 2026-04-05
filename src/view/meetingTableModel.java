package view;

import model.Meeting;
import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.List;

public class meetingTableModel extends AbstractTableModel {

    private final List<Meeting> meetingList;
    private final String[] columnNames = {
        "Meeting ID",
        "Meeting Date",
        "Meeting Time",
        "Courtroom",
        "Case Code"
    };
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public meetingTableModel(List<Meeting> meetingList) {
        this.meetingList = meetingList;
    }

    @Override
    public int getRowCount() {
        return meetingList.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Meeting m = meetingList.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return m.getMeetingID();             // or any unique ID
            case 1:
                return sdf.format(m.getMeetingDate());  // date
            case 2:
                return m.getHour();                     // time (Time object)
            case 3:
                return m.getCourtroom() != null ? m.getCourtroom().getCourtroomNumber() : "N/A";
            case 4:
                return m.getCasee() != null ? m.getCasee().getCode() : "N/A";
            default:
                return null;
        }
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
}
