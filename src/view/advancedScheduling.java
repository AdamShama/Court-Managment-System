package view;

import control.Court;
import model.Meeting;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class advancedScheduling extends JFrame {

    private Court court;
    private JTextArea scheduleArea;
    private JSpinner dateSpinner;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public advancedScheduling() {
        setTitle("Advanced Scheduling - Upcoming Hearings");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        court = Court.getInstance();

        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));

        // Title Label
        JLabel titleLabel = new JLabel("Advanced Scheduling - Upcoming Hearings", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Create a panel for filter controls at the bottom
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.setBackground(new Color(245, 245, 245));
        filterPanel.add(new JLabel("Select Date:"));

        // Create a JSpinner for date selection with a date model
        SpinnerDateModel spinnerModel = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(spinnerModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        filterPanel.add(dateSpinner);

        // Button to filter meetings by selected date
        JButton filterButton = new JButton("Filter");
        filterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadMeetingsForDate((Date) dateSpinner.getValue());
            }
        });
        filterPanel.add(filterButton);

        // Button to show all meetings
        JButton showAllButton = new JButton("Show All");
        showAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadAllMeetings();
            }
        });
        filterPanel.add(showAllButton);

        mainPanel.add(filterPanel, BorderLayout.SOUTH);

        // Create a text area to display the meeting schedule
        scheduleArea = new JTextArea();
        scheduleArea.setEditable(false);
        scheduleArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(scheduleArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        // Initially load all meetings
        loadAllMeetings();
        setVisible(true);
    }

    // Loads and displays all meetings, sorted by meeting date and time
    private void loadAllMeetings() {
        scheduleArea.setText("");
        List<Meeting> meetingList = new ArrayList<>(court.getAllMeetings().values());
        meetingList.sort((m1, m2) -> {
            int dateCompare = m1.getMeetingDate().compareTo(m2.getMeetingDate());
            if (dateCompare != 0) return dateCompare;
            return m1.getHour().compareTo(m2.getHour());
        });
        for (Meeting m : meetingList) {
            scheduleArea.append(formatMeeting(m) + "\n");
        }
    }

    // Loads and displays meetings for the selected date
    private void loadMeetingsForDate(Date selectedDate) {
        scheduleArea.setText("");
        List<Meeting> meetingList = new ArrayList<>(court.getAllMeetings().values());
        meetingList.sort((m1, m2) -> {
            int dateCompare = m1.getMeetingDate().compareTo(m2.getMeetingDate());
            if (dateCompare != 0) return dateCompare;
            return m1.getHour().compareTo(m2.getHour());
        });
        boolean found = false;
        for (Meeting m : meetingList) {
            if (isSameDay(m.getMeetingDate(), selectedDate)) {
                scheduleArea.append(formatMeeting(m) + "\n");
                found = true;
            }
        }
        if (!found) {
            scheduleArea.setText("No meetings scheduled for " + sdf.format(selectedDate));
        }
    }

    // Utility to compare only the date parts of two Date objects
    private boolean isSameDay(Date d1, Date d2) {
        String s1 = sdf.format(d1);
        String s2 = sdf.format(d2);
        return s1.equals(s2);
    }

    // Formats a Meeting's details into a string
    private String formatMeeting(Meeting m) {
        StringBuilder sb = new StringBuilder();
        sb.append("Case: ").append(m.getCasee().getCode());
        sb.append(", Date: ").append(sdf.format(m.getMeetingDate()));
        sb.append(", Time: ").append(m.getHour());
        sb.append(", Courtroom: ").append(m.getCourtroom().getCourtroomNumber());
        return sb.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new advancedScheduling().setVisible(true));
    }
}
