package view;

import model.Department;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class departmentTableModel extends AbstractTableModel {
    private final List<Department> departmentList;
    private final String[] columnNames = {"Number", "Name", "Manager", "Building", "Specialization"};

    public departmentTableModel(List<Department> departmentList) {
        this.departmentList = departmentList;
    }

    @Override
    public int getRowCount() {
        return departmentList.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Department dep = departmentList.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return dep.getNumber();
            case 1:
                return dep.getName();
            case 2:
                return dep.getManager(); // Assumes Manager's toString() returns readable info
            case 3:
                return dep.getBuilding();
            case 4:
                return dep.getSpecialization();
            default:
                return null;
        }
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
}
