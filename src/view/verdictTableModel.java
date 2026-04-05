package view;

import model.Verdict;
import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.List;

public class verdictTableModel extends AbstractTableModel {

    private final List<Verdict> verdictList;
    private final String[] columnNames = {
        "Verdict ID",
        "Issued Date",
        "Judge ID",
        "Case Code",
        "Summary"
    };
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public verdictTableModel(List<Verdict> verdictList) {
        this.verdictList = verdictList;
    }

    @Override
    public int getRowCount() {
        return verdictList.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Verdict v = verdictList.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return v.getVerdictID();
            case 1:
                return sdf.format(v.getIssusedDate());
            case 2:
                return (v.getJudge() != null) ? v.getJudge().getId() : "N/A";
            case 3:
                return (v.getCasee() != null) ? v.getCasee().getCode() : "N/A";
            case 4:
                // If summary is long, you could show a preview
                String summary = v.getVerdictSummary();
                return (summary.length() > 50) ? summary.substring(0, 50) + "..." : summary;
            default:
                return null;
        }
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
}
