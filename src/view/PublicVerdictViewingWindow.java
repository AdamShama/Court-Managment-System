package view;

import control.Court;
import model.Verdict;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PublicVerdictViewingWindow extends JFrame {

    private Court court;
    private JTextField searchField;
    private DefaultListModel<Verdict> listModel;
    private JList<Verdict> verdictList;
    private JButton downloadButton;

    public PublicVerdictViewingWindow() {
        setTitle("Public Verdict Viewing");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        court = Court.getInstance();

        // Create top panel with search field.
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        JLabel searchLabel = new JLabel("Search Verdict by Keyword:");
        searchField = new JTextField(20);
        topPanel.add(searchLabel, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        // Create the list model and JList to display verdicts.
        listModel = new DefaultListModel<>();
        verdictList = new JList<>(listModel);
        verdictList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        verdictList.setCellRenderer(new VerdictCellRenderer());

        JScrollPane listScrollPane = new JScrollPane(verdictList,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Create the download button.
        downloadButton = new JButton("Download Selected Verdict");
        downloadButton.addActionListener(this::downloadSelectedVerdict);

        // Layout panels
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(listScrollPane, BorderLayout.CENTER);
        mainPanel.add(downloadButton, BorderLayout.SOUTH);

        add(mainPanel);

        // Load all verdicts into the list.
        loadAllVerdicts();

        // Attach a document listener to the search field to perform live search.
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterVerdicts();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                filterVerdicts();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                filterVerdicts();
            }
        });
    }

    private void loadAllVerdicts() {
        listModel.clear();
        // Assuming all verdicts in Court are public (or add a public-check if needed).
        for (Map.Entry<Integer, Verdict> entry : court.getAllVerdicts().entrySet()) {
            listModel.addElement(entry.getValue());
        }
    }

    private void filterVerdicts() {
        String keyword = searchField.getText().trim().toLowerCase();
        listModel.clear();
        for (Verdict v : court.getAllVerdicts().values()) {
            if (v.getVerdictSummary().toLowerCase().contains(keyword)) {
                listModel.addElement(v);
            }
        }
    }

    // Downloads the selected verdict as a Word document (.doc)
    private void downloadSelectedVerdict(ActionEvent e) {
        Verdict selectedVerdict = verdictList.getSelectedValue();
        if (selectedVerdict == null) {
            JOptionPane.showMessageDialog(this, "Please select a verdict to download.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Use JFileChooser to let the user select a file path.
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Verdict as Word Document");
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            // Ensure the file has a .doc extension
            if (!fileToSave.getName().toLowerCase().endsWith(".doc")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".doc");
            }
            try (FileWriter writer = new FileWriter(fileToSave)) {
                // Write the verdict details into the file
                writer.write(formatVerdict(selectedVerdict));
                JOptionPane.showMessageDialog(this, "Verdict downloaded successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Formats the verdict details as a string.
    private String formatVerdict(Verdict v) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        StringBuilder sb = new StringBuilder();
        sb.append("Verdict ID: ").append(v.getVerdictID()).append("\n");
        sb.append("Summary: ").append(v.getVerdictSummary()).append("\n");
        sb.append("Issued Date: ").append(sdf.format(v.getIssusedDate())).append("\n");
        sb.append("Judge: ");
        if (v.getJudge() != null) {
            sb.append(v.getJudge().getFirstName()).append(" ").append(v.getJudge().getLastName());
        } else {
            sb.append("Unknown");
        }
        sb.append("\n");
        // Add additional details if needed.
        return sb.toString();
    }

    // Custom renderer for Verdict objects in the JList.
    private class VerdictCellRenderer extends JLabel implements ListCellRenderer<Verdict> {

        public VerdictCellRenderer() {
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Verdict> list, Verdict value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            setText("<html><b>Verdict ID:</b> " + value.getVerdictID() +
                    "<br><b>Summary:</b> " + value.getVerdictSummary() +
                    "<br><b>Issued Date:</b> " + sdf.format(value.getIssusedDate()) + "</html>");
            if (isSelected) {
                setBackground(new Color(200, 200, 255));
            } else {
                setBackground(Color.WHITE);
            }
            return this;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PublicVerdictViewingWindow().setVisible(true));
    }
}
