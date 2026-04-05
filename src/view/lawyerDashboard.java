package view;

import control.Court;
import enums.Status;
import enums.Gender;
import model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

@SuppressWarnings("serial")
public class lawyerDashboard extends JFrame {

    private final int lawyerId; // Logged-in lawyer's ID
    private final Court court;

    public lawyerDashboard(int lawyerId) {
        this.lawyerId = lawyerId;
        this.court = Court.getInstance();

        setTitle("Lawyer Dashboard (Modern UI)");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Background panel that draws the image
        BackgroundImagePanel mainPanel = new BackgroundImagePanel("/Themes/lawyerdashboard.png");
        mainPanel.setLayout(new BorderLayout());
        setContentPane(mainPanel);

        
        // Title panel with semi‐transparent overlay
        JPanel titlePanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 100)); // semi‐transparent black
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        titlePanel.setPreferredSize(new Dimension(getWidth(), 80));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Lawyer Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 3 rows x 4 columns = 12 cells
        JPanel buttonPanel = new JPanel(new GridLayout(3, 4, 20, 20));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Row 1
        buttonPanel.add(createRoundedButton("Add Document", e -> addDocument()));
        buttonPanel.add(createRoundedButton("Add Meeting", e -> addMeeting()));
        buttonPanel.add(createRoundedButton("View My Cases", e -> viewMyCases()));
        buttonPanel.add(createRoundedButton("Upload Appeal", e -> uploadAppeal()));

        // Row 2
        buttonPanel.add(createRoundedButton("View My Schedule", e -> viewMySchedule()));
        buttonPanel.add(createRoundedButton("Case Time Difference", e -> caseTimeDifference()));
        buttonPanel.add(createRoundedButton("View Case Statuses", e -> viewCaseStatusByType()));
        buttonPanel.add(createRoundedButton("Smart Search Cases", e -> smartSearchCases()));

        // Row 3
        buttonPanel.add(createRoundedButton("Upcoming Notifications", e -> viewUpcomingNotifications()));
        buttonPanel.add(createRoundedButton("Family Cases Both Sides", e -> viewFamilyCasesBothSides()));
        buttonPanel.add(new JLabel(""));
        buttonPanel.add(new JLabel(""));

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // South panel for small logout button
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.setOpaque(false);

        RoundedButton logoutButton = createRoundedButton("Logout", e -> logout());
        // Make logout button smaller
        logoutButton.setPreferredSize(new Dimension(90, 35));
        southPanel.add(logoutButton);

        mainPanel.add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Create a semi‐transparent black RoundedButton
    private RoundedButton createRoundedButton(String text, ActionListener action) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        // Semi‐transparent black background
        button.setBackground(new Color(0, 0, 0, 180));
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(action);
        return button;
    }

    // -----------------------------------------
    // 1) Add Document
    // -----------------------------------------
    private void addDocument() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        JTextField caseCodeField = new JTextField();
        JTextField titleField = new JTextField();
        JTextArea contentArea = new JTextArea(5, 30);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        JTextField issuedDateField = new JTextField("dd/MM/yyyy");

        panel.add(new JLabel("Case Code:"));
        panel.add(caseCodeField);
        panel.add(new JLabel("Document Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Document Content:"));
        panel.add(contentScroll);
        panel.add(new JLabel("Issued Date (dd/MM/yyyy):"));
        panel.add(issuedDateField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Add Document", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String caseCode = caseCodeField.getText().trim();
            if (caseCode.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Case code cannot be empty.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String title = titleField.getText().trim();
            String content = contentArea.getText().trim();
            if (title.isEmpty() || content.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Title and content cannot be empty.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            Date issuedDate = sdf.parse(issuedDateField.getText().trim());

            Case c = court.getRealCase(caseCode);
            if (c == null) {
                JOptionPane.showMessageDialog(this,
                        "Case not found.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Document doc = new Document(title, content, issuedDate, c);
            if (court.addDocument(doc)) {
                JOptionPane.showMessageDialog(this,
                        "Document added successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to add document.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid issued date format.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------
    // 2) Add Meeting
    // -----------------------------------------
    private void addMeeting() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        JTextField caseCodeField = new JTextField();
        JTextField dateField = new JTextField("dd/MM/yyyy");
        JTextField timeField = new JTextField("HH:mm:ss");
        JTextField courtroomField = new JTextField();

        panel.add(new JLabel("Case Code:"));
        panel.add(caseCodeField);
        panel.add(new JLabel("Meeting Date (dd/MM/yyyy):"));
        panel.add(dateField);
        panel.add(new JLabel("Meeting Time (HH:mm:ss):"));
        panel.add(timeField);
        panel.add(new JLabel("Courtroom Number:"));
        panel.add(courtroomField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Add Meeting", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String caseCode = caseCodeField.getText().trim();
            if (caseCode.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Case code cannot be empty.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            Date meetingDate = sdf.parse(dateField.getText().trim());

            String timeStr = timeField.getText().trim();
            if (!timeStr.matches("^(?:[01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$")) {
                JOptionPane.showMessageDialog(this,
                        "Meeting time must be in the format HH:mm:ss.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Time meetingTime = Time.valueOf(timeStr);
            int roomNum = Integer.parseInt(courtroomField.getText().trim());

            Case c = court.getRealCase(caseCode);
            if (c == null) {
                JOptionPane.showMessageDialog(this,
                        "Case not found.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (c.getCaseStatus() != Status.inProcess) {
                JOptionPane.showMessageDialog(this,
                        "Case is not open for scheduling meetings.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (court.getRealCourtroom(roomNum) == null) {
                JOptionPane.showMessageDialog(this,
                        "Courtroom not found.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Meeting meeting = new Meeting(meetingDate, meetingTime, court.getRealCourtroom(roomNum), c);
            if (court.addMeeting(meeting)) {
                JOptionPane.showMessageDialog(this,
                        "Meeting scheduled successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to schedule meeting.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (ParseException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------
    // 3) View My Cases
    // -----------------------------------------
    private void viewMyCases() {
        List<Case> myCases = new ArrayList<>();
        for (Case c : court.getAllCases().values()) {
            if (c.getLawyer() != null && c.getLawyer().getId() == lawyerId) {
                myCases.add(c);
            }
        }
        if (myCases.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No cases assigned to you.",
                    "View My Cases",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Your Cases:\n");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        for (Case c : myCases) {
            sb.append(" - ").append(c.getCode())
              .append(" | Opened: ").append(sdf.format(c.getOpenedDate()))
              .append(" | Status: ").append(c.getCaseStatus())
              .append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(),
                "View My Cases",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // -----------------------------------------
    // 4) Upload Appeal
    // -----------------------------------------
    private void uploadAppeal() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Case Code
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Case Code:"), gbc);
        JTextField caseCodeField = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(caseCodeField, gbc);

        // Appeal Summary with character counter
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Appeal Summary:"), gbc);
        JTextArea appealSummaryArea = new JTextArea(6, 30);
        appealSummaryArea.setLineWrap(true);
        appealSummaryArea.setWrapStyleWord(true);
        JScrollPane summaryScrollPane = new JScrollPane(
                appealSummaryArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(summaryScrollPane, gbc);

        JLabel charCounterLabel = new JLabel("0 characters");
        charCounterLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(charCounterLabel, gbc);

        appealSummaryArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateCount(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateCount(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateCount(); }
            private void updateCount() {
                int count = appealSummaryArea.getText().length();
                charCounterLabel.setText(count + " characters");
            }
        });

        // Appeal Date
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Appeal Date (dd/MM/yyyy):"), gbc);
        JTextField appealDateField = new JTextField("dd/MM/yyyy", 15);
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(appealDateField, gbc);

        // Additional Info
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Additional Info:"), gbc);
        JTextField additionalInfoField = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 4;
        panel.add(additionalInfoField, gbc);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Upload Appeal", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String caseCode = caseCodeField.getText().trim();
            if (caseCode.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Case code cannot be empty.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            String summary = appealSummaryArea.getText().trim();
            if (summary.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Appeal summary cannot be empty.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            Date appealDate = sdf.parse(appealDateField.getText().trim());
            String additional = additionalInfoField.getText().trim();

            Case c = court.getRealCase(caseCode);
            if (c == null) {
                JOptionPane.showMessageDialog(this,
                        "Case not found.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (c.getVerdict() == null) {
                JOptionPane.showMessageDialog(this,
                        "Case has no verdict to appeal.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Build a new verdict summary
            String newVerdictSummary = c.getVerdict().getVerdictSummary() + 
                " | Appeal Requested: " + summary + " (" + additional + ")";
            // For demonstration, use the existing judge from the case's verdict
            Judge judge = c.getVerdict().getJudge();
            if (judge == null) {
                JOptionPane.showMessageDialog(this,
                        "No judge associated with the case verdict.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Verdict newVerdict = new Verdict(newVerdictSummary, appealDate, judge, c, null);
            Appeal appeal = new Appeal(summary, appealDate, c.getVerdict(), newVerdict);
            if (court.addAppeal(appeal)) {
                JOptionPane.showMessageDialog(this,
                        "Appeal uploaded successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to upload appeal.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format (dd/MM/yyyy).",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------
    // 5) View My Schedule
    // -----------------------------------------
    private void viewMySchedule() {
        List<Meeting> myMeetings = new ArrayList<>();
        for (Case c : court.getAllCases().values()) {
            if (c.getLawyer() != null && c.getLawyer().getId() == lawyerId) {
                myMeetings.addAll(c.getMeetingsList());
            }
        }
        if (myMeetings.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "You have no scheduled meetings.",
                    "My Schedule",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        myMeetings.sort((m1, m2) -> {
            int cmp = m1.getMeetingDate().compareTo(m2.getMeetingDate());
            if (cmp != 0) return cmp;
            return m1.getHour().compareTo(m2.getHour());
        });
        StringBuilder sb = new StringBuilder("Your Upcoming Meetings:\n");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        for (Meeting m : myMeetings) {
            sb.append(" - Case: ").append(m.getCasee().getCode())
              .append(" | Date: ").append(sdf.format(m.getMeetingDate()))
              .append(" | Time: ").append(m.getHour())
              .append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(),
                "My Schedule",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // -----------------------------------------
    // 6) Case Time Difference
    // -----------------------------------------
    private void caseTimeDifference() {
        Lawyer lawyer = court.getRealLawyer(lawyerId);
        if (lawyer == null || lawyer.getCasesHandled() == null || lawyer.getCasesHandled().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No cases available for time difference calculation.",
                    "Case Time Difference",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Integer longest = Integer.MIN_VALUE;
        Integer shortest = Integer.MAX_VALUE;
        for (Case c : lawyer.getCasesHandled()) {
            if (c.getMeetingsList() != null && !c.getMeetingsList().isEmpty()) {
                Date first = c.getMeetingsList().iterator().next().getMeetingDate();
                Date last = first;
                for (Meeting m : c.getMeetingsList()) {
                    if (m.getMeetingDate().before(first)) {
                        first = m.getMeetingDate();
                    }
                    if (m.getMeetingDate().after(last)) {
                        last = m.getMeetingDate();
                    }
                }
                int duration = (int) ((last.getTime() - first.getTime()) / (1000 * 60 * 60 * 24));
                if (duration > longest) longest = duration;
                if (duration < shortest) shortest = duration;
            }
        }
        int diff = (longest == Integer.MIN_VALUE || shortest == Integer.MAX_VALUE) ? 0 : longest - shortest;
        JOptionPane.showMessageDialog(this,
                "Difference in days between longest and shortest case durations: " + diff,
                "Case Time Difference",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // (A) View Case Statuses by Type
    private void viewCaseStatusByType() {
        Collection<Case> allCases = court.getAllCases().values();
        List<Case> openCases = new ArrayList<>();
        List<Case> closedCases = new ArrayList<>();

        for (Case c : allCases) {
            if (c.getCaseStatus() == Status.inProcess) {
                openCases.add(c);
            } else {
                closedCases.add(c);
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Open (inProcess) Cases:\n");
        if (openCases.isEmpty()) {
            sb.append("  None\n");
        } else {
            for (Case c : openCases) {
                sb.append("  - ").append(c.getCode())
                  .append(" (").append(c.getCaseStatus()).append(")\n");
            }
        }
        sb.append("\nClosed (finished/canceled) Cases:\n");
        if (closedCases.isEmpty()) {
            sb.append("  None\n");
        } else {
            for (Case c : closedCases) {
                sb.append("  - ").append(c.getCode())
                  .append(" (").append(c.getCaseStatus()).append(")\n");
            }
        }
        JOptionPane.showMessageDialog(this,
                sb.toString(),
                "Case Statuses by Type",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // (B) Smart Search Cases
    private void smartSearchCases() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        JTextField accusedNameField = new JTextField();
        JTextField caseTypeField = new JTextField();
        JTextField openedDateField = new JTextField("dd/MM/yyyy");

        panel.add(new JLabel("Accused Name (optional):"));
        panel.add(accusedNameField);
        panel.add(new JLabel("Case Type (optional):"));
        panel.add(caseTypeField);
        panel.add(new JLabel("Opened Date (optional):"));
        panel.add(openedDateField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Smart Search Cases", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String accusedName = accusedNameField.getText().trim().toLowerCase();
        String caseType = caseTypeField.getText().trim().toLowerCase();
        String dateStr = openedDateField.getText().trim();

        List<Case> matched = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        Date searchDate = null;
        if (!dateStr.isEmpty() && !dateStr.equals("dd/MM/yyyy")) {
            try {
                searchDate = sdf.parse(dateStr);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid date format. Date filter will be ignored.",
                        "Search Warning",
                        JOptionPane.WARNING_MESSAGE);
                searchDate = null;
            }
        }

        for (Case c : court.getAllCases().values()) {
            boolean nameMatch = true;
            if (!accusedName.isEmpty()) {
                String fullName = (c.getAccused().getFirstName() + " " + c.getAccused().getLastName()).toLowerCase();
                if (!fullName.contains(accusedName)) {
                    nameMatch = false;
                }
            }
            boolean typeMatch = true;
            if (!caseType.isEmpty()) {
                String cType = c.getCaseType().toString().toLowerCase();
                if (!cType.contains(caseType)) {
                    typeMatch = false;
                }
            }
            boolean dateMatch = true;
            if (searchDate != null) {
                String cDateStr = sdf.format(c.getOpenedDate());
                String searchDateStr = sdf.format(searchDate);
                if (!cDateStr.equals(searchDateStr)) {
                    dateMatch = false;
                }
            }
            if (nameMatch && typeMatch && dateMatch) {
                matched.add(c);
            }
        }

        if (matched.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No cases found matching the criteria.",
                    "Smart Search",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sbResult = new StringBuilder("Matching Cases:\n");
            for (Case c : matched) {
                sbResult.append(" - ").append(c.getCode())
                        .append(" | Accused: ").append(c.getAccused().getFirstName()).append(" ").append(c.getAccused().getLastName())
                        .append(" | Opened: ").append(sdf.format(c.getOpenedDate()))
                        .append(" | Type: ").append(c.getCaseType())
                        .append("\n");
            }
            JOptionPane.showMessageDialog(this,
                    sbResult.toString(),
                    "Smart Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // (C) Upcoming Notifications
    private void viewUpcomingNotifications() {
        Lawyer me = court.getRealLawyer(lawyerId);
        if (me == null) {
            JOptionPane.showMessageDialog(this,
                    "Lawyer not found. ID = " + lawyerId,
                    "Notifications Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        Calendar cal = Calendar.getInstance();
        Date today = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, 14);
        Date limit = cal.getTime();

        List<Meeting> upcoming = new ArrayList<>();
        for (Meeting m : court.getAllMeetings().values()) {
            Date md = m.getMeetingDate();
            if (md.after(today) && md.before(limit)) {
                Case c = m.getCasee();
                if (c.getLawyer() != null && c.getLawyer().getId() == lawyerId) {
                    upcoming.add(m);
                }
            }
        }
        if (upcoming.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No upcoming notifications (meetings) in the next 14 days.",
                    "Upcoming Notifications",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sb = new StringBuilder("Upcoming Meetings (next 14 days):\n");
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            for (Meeting m : upcoming) {
                sb.append(" - Case: ").append(m.getCasee().getCode())
                        .append(" | Date: ").append(sdf.format(m.getMeetingDate()))
                        .append(" | Time: ").append(m.getHour())
                        .append("\n");
            }
            JOptionPane.showMessageDialog(this,
                    sb.toString(),
                    "Upcoming Notifications",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Family Cases with Witnesses from Both Sides
    private void viewFamilyCasesBothSides() {
        List<FamilyCase> cases = court.findFamilyCasesWithWitnessesFromBothSides();
        if (cases == null || cases.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No family cases with witnesses from both sides found.",
                    "Family Cases",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sb = new StringBuilder("Family Cases with witnesses from both sides:\n");
            for (FamilyCase fc : cases) {
                sb.append(" - ").append(fc.getCode()).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(),
                    "Family Cases",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Logout
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LOGIN().setVisible(true);
            dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new lawyerDashboard(456).setVisible(true));
    }
}

/**
 * A custom panel that paints an image as its background.
 */
@SuppressWarnings("serial")
class BackgroundImagePanel extends JPanel {
    private Image backgroundImage;

    public BackgroundImagePanel(String imagePath) {
        try {
            backgroundImage = new ImageIcon(getClass().getResource(imagePath)).getImage();
        } catch (Exception e) {
            System.err.println("Background image not found: " + imagePath);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}

/**
 * A custom rounded-corner button for a modern look.
 */
@SuppressWarnings("serial")
class RoundedButton extends JButton {
    private int cornerRadius = 20;

    public RoundedButton(String text) {
        super(text);
        setOpaque(false);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill the rounded rectangle
        if (getModel().isArmed()) {
            g2.setColor(getBackground().darker());
        } else {
            g2.setColor(getBackground());
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        // Draw the text
        FontMetrics fm = g2.getFontMetrics();
        Rectangle stringBounds = fm.getStringBounds(getText(), g2).getBounds();
        int textX = (getWidth() - stringBounds.width) / 2;
        int textY = (getHeight() - stringBounds.height) / 2 + fm.getAscent();
        g2.setColor(getForeground());
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        size.width = Math.max(size.width, 100);
        size.height = Math.max(size.height, 40);
        return size;
    }
}
