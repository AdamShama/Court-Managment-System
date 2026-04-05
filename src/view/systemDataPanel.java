package view;

import control.Court;
import model.Accused;
import model.Case;
import model.Department;
import model.Document;
import model.Employee;
import model.Judge;
import model.Lawyer;
import model.Meeting;
import model.Verdict;
import model.Witness;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class systemDataPanel extends JFrame {

    private Court court;
    private JComboBox<String> categoryCombo;
    private JTable table;
    private JScrollPane scrollPane;

    public systemDataPanel() {
        setTitle("System Data");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        court = Court.getInstance();
        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("Select Category:"));

        // Categories matching the screenshot fields
        String[] categories = {
            "Employees",
            "Lawyers",
            "Judges",
            "Accused",
            "Witnesses",
            "Departments",
            "Cases",
            "Meetings",
            "Documents",
            "Verdicts"
        };
        categoryCombo = new JComboBox<>(categories);
        categoryCombo.addActionListener(e -> loadData());
        topPanel.add(categoryCombo);

        add(topPanel, BorderLayout.NORTH);

        table = new JTable();
        scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadData(); // load default category
    }

    private void loadData() {
        String category = (String) categoryCombo.getSelectedItem();
        if (category == null) return;

        switch (category) {
            case "Employees": {
                List<Employee> list = new ArrayList<>(court.getAllEmployees().values());
                table.setModel(new employeeTableModel(list));
                break;
            }
            case "Lawyers": {
                List<Lawyer> list = new ArrayList<>();
                // Only lawyers who are not judges
                for (Lawyer l : court.getAllLawyers().values()) {
                    if (!(l instanceof Judge)) {
                        list.add(l);
                    }
                }
                table.setModel(new lawyerTableModel(list));
                break;
            }
            case "Judges": {
                List<Judge> list = new ArrayList<>();
                for (Lawyer l : court.getAllLawyers().values()) {
                    if (l instanceof Judge) {
                        list.add((Judge) l);
                    }
                }
                table.setModel(new judgeTableModel(list));
                break;
            }
            case "Accused": {
                List<Accused> list = new ArrayList<>(court.getAllAccuseds().values());
                table.setModel(new accusedTableModel(list));
                break;
            }
            case "Witnesses": {
                List<Witness> list = new ArrayList<>(court.getAllWitnesses().values());
                table.setModel(new witnessTableModel(list));
                break;
            }
            case "Departments": {
                List<Department> list = new ArrayList<>(court.getAllDepartments().values());
                table.setModel(new departmentTableModel(list));
                break;
            }
            case "Cases": {
                List<Case> list = new ArrayList<>(court.getAllCases().values());
                table.setModel(new caseTableModel(list));
                break;
            }
            case "Meetings": {
                List<Meeting> list = new ArrayList<>(court.getAllMeetings().values());
                table.setModel(new meetingTableModel(list));
                break;
            }
            case "Documents": {
                List<Document> list = new ArrayList<>(court.getAllDocuments().values());
                table.setModel(new documentTableModel(list));
                break;
            }
            case "Verdicts": {
                List<Verdict> list = new ArrayList<>(court.getAllVerdicts().values());
                table.setModel(new verdictTableModel(list));
                break;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new systemDataPanel().setVisible(true));
    }
}
