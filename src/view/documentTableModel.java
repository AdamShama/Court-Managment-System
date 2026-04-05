package view;

import model.Document;
import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.List;

public class documentTableModel extends AbstractTableModel {

    private final List<Document> documentList;
    private final String[] columnNames = {
        "Document Code",
        "Title",
        "Issued Date",
        "Case Code",
        "Content (Preview)"
    };
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public documentTableModel(List<Document> documentList) {
        this.documentList = documentList;
    }

    @Override
    public int getRowCount() {
        return documentList.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Document d = documentList.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return d.getCode();                     // e.g. doc code
            case 1:
                return d.getTitle();
            case 2:
                return sdf.format(d.getIssusedDate());
            case 3:
                return d.getCasee() != null ? d.getCasee().getCode() : "N/A";
            case 4:
                // For content, you might show just a preview or substring
                String content = d.getContent();
                return (content.length() > 30) ? content.substring(0, 30) + "..." : content;
            default:
                return null;
        }
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
}
