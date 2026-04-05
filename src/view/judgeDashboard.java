package view;

import control.Court;
import enums.Gender;
import enums.Status;
import model.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class judgeDashboard extends JFrame {

    private final int judgeId;  // Logged-in judge's ID
    private final Court court;

    public judgeDashboard(int judgeId) {
        this.judgeId = judgeId;
        this.court = Court.getInstance();

        setTitle("Judge Dashboard (Modern UI)");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Use a custom panel that paints a background image.
        BackgroundImagePanel mainPanel = new BackgroundImagePanel("/Themes/judgedashboard.png");
        mainPanel.setLayout(new BorderLayout());
        setContentPane(mainPanel);

        // -- Title Panel with a semi‐transparent background for the label --
        JPanel titlePanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Paint a semi‐transparent black rectangle behind the label
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 100));  // semi‐transparent black
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        titlePanel.setPreferredSize(new Dimension(getWidth(), 80));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Judge Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 36));
        titleLabel.setForeground(Color.WHITE);  // White text to contrast on black
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // Button panel: 3 rows x 4 columns = 12 cells
        JPanel buttonPanel = new JPanel(new GridLayout(3, 4, 20, 20));
        buttonPanel.setOpaque(false); // make transparent so background shows through
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Row 1
        buttonPanel.add(createRoundedButton("Manage & View My Cases", e -> manageMyCases()));
        buttonPanel.add(createRoundedButton("Schedule Meetings", e -> scheduleMeeting()));
        buttonPanel.add(createRoundedButton("Add Verdict", e -> addVerdict()));
        buttonPanel.add(createRoundedButton("Decide Appeal", e -> decideAppeal()));

        // Row 2
        buttonPanel.add(createRoundedButton("View Case Statuses", e -> viewCaseStatusByType()));
        buttonPanel.add(createRoundedButton("Smart Search Cases", e -> smartSearchCases()));
        buttonPanel.add(createRoundedButton("Upcoming Notifications", e -> viewUpcomingNotifications()));
        buttonPanel.add(createRoundedButton("Advanced Scheduling", e -> openAdvancedScheduling()));

        // Row 3
        buttonPanel.add(createRoundedButton("≥3 Same Gender Testimonies", e -> sameGenderTestimonies()));
        buttonPanel.add(createRoundedButton("Unique Crime Tools", e -> uniqueCrimeTools()));
        buttonPanel.add(createRoundedButton("Family Cases (Both Sides)", e -> familyCasesBothSides()));
        buttonPanel.add(new JLabel(""));  // filler cell

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // South panel for a small logout button at bottom right
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.setOpaque(false);
        RoundedButton logoutButton = createRoundedButton("Logout", e -> logout());
        logoutButton.setPreferredSize(new Dimension(90, 35));
        southPanel.add(logoutButton);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Helper method for creating custom rounded buttons with semi‐transparent black background
    private RoundedButton createRoundedButton(String text, ActionListener action) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        // Make the background semi‐transparent black
        button.setBackground(new Color(0, 0, 0, 180));
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(action);
        return button;
    }

    // 1) Manage & View My Cases
    private void manageMyCases() {
        List<Case> myCases = new ArrayList<>();
        for (Case c : court.getAllCases().values()) {
            if (c.getVerdict() != null && c.getVerdict().getJudge() != null &&
                c.getVerdict().getJudge().getId() == judgeId) {
                myCases.add(c);
            }
        }
        StringBuilder sb = new StringBuilder("Your Cases:\n");
        if (myCases.isEmpty()) {
            sb.append("None");
        } else {
            for (Case c : myCases) {
                sb.append(" - ").append(c.getCode())
                  .append(" (Status: ").append(c.getCaseStatus()).append(")\n");
            }
        }
        JOptionPane.showMessageDialog(this, sb.toString(), 
                "Manage & View My Cases", 
                JOptionPane.INFORMATION_MESSAGE);
    }

    // 2) Schedule Meetings
    private void scheduleMeeting() {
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
                "Schedule Meeting", 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String caseCode = caseCodeField.getText().trim();
            if (caseCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                        "Case code cannot be empty.", 
                        "Input Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            Date meetingDate = sdf.parse(dateField.getText().trim());

            String timeStr = timeField.getText().trim();
            if (!timeStr.matches("^(?:[01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$")) {
                JOptionPane.showMessageDialog(this, 
                        "Meeting time must be in the format HH:mm:ss.", 
                        "Input Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Time meetingTime = Time.valueOf(timeStr);
            int roomNum = Integer.parseInt(courtroomField.getText().trim());

            Case c = court.getRealCase(caseCode);
            if (c == null) {
                JOptionPane.showMessageDialog(this, 
                        "Case not found.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (c.getCaseStatus() != Status.inProcess) {
                JOptionPane.showMessageDialog(this, 
                        "Case is not open (inProcess). Cannot schedule a meeting.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Courtroom cr = court.getRealCourtroom(roomNum);
            if (cr == null) {
                JOptionPane.showMessageDialog(this, 
                        "Courtroom not found.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Meeting meeting = new Meeting(meetingDate, meetingTime, cr, c);
            boolean added = court.addMeeting(meeting);
            if (added) {
                JOptionPane.showMessageDialog(this, 
                        "Meeting scheduled successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                        "Failed to schedule meeting (maybe time conflict?).", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (ParseException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // 3) Add Verdict
    private void addVerdict() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        JTextField caseCodeField = new JTextField();
        JTextField verdictDateField = new JTextField("dd/MM/yyyy");
        JTextArea summaryArea = new JTextArea(4, 30);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(summaryArea);

        panel.add(new JLabel("Case Code:"));
        panel.add(caseCodeField);
        panel.add(new JLabel("Verdict Date (dd/MM/yyyy):"));
        panel.add(verdictDateField);
        panel.add(new JLabel("Verdict Summary:"));
        panel.add(scrollPane);

        int result = JOptionPane.showConfirmDialog(this, panel, 
                "Add Verdict", 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String caseCode = caseCodeField.getText().trim();
            if (caseCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                        "Case code cannot be empty.", 
                        "Input Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            Date verdictDate = sdf.parse(verdictDateField.getText().trim());
            String summary = summaryArea.getText().trim();
            if (summary.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                        "Verdict summary cannot be empty.", 
                        "Input Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Case c = court.getRealCase(caseCode);
            if (c == null) {
                JOptionPane.showMessageDialog(this, 
                        "Case not found.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Judge judge = court.getRealJudge(judgeId);
            if (judge == null) {
                JOptionPane.showMessageDialog(this, 
                        "Judge not found for ID=" + judgeId, 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Verdict verdict = new Verdict(summary, verdictDate, judge, c, null);
            if (court.addVerdict(verdict)) {
                JOptionPane.showMessageDialog(this, 
                        "Verdict added successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                        "Failed to add verdict.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, 
                    "Invalid date format. Use dd/MM/yyyy.", 
                    "Input Error", 
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // 4) Decide Appeal
    private void decideAppeal() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        JTextField appealIdField = new JTextField();
        JTextField decisionField = new JTextField();
        JTextField decisionDateField = new JTextField("dd/MM/yyyy");
        JTextField commentsField = new JTextField();

        panel.add(new JLabel("Appeal ID:"));
        panel.add(appealIdField);
        panel.add(new JLabel("Decision (Accept/Reject):"));
        panel.add(decisionField);
        panel.add(new JLabel("Decision Date (dd/MM/yyyy):"));
        panel.add(decisionDateField);
        panel.add(new JLabel("Comments:"));
        panel.add(commentsField);

        int result = JOptionPane.showConfirmDialog(this, panel, 
                "Decide Appeal", 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            int appealId = Integer.parseInt(appealIdField.getText().trim());
            String decision = decisionField.getText().trim().toLowerCase();
            if (!decision.equals("accept") && !decision.equals("reject")) {
                JOptionPane.showMessageDialog(this, 
                        "Decision must be 'Accept' or 'Reject'.", 
                        "Input Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            Date decisionDate = sdf.parse(decisionDateField.getText().trim());
            String comments = commentsField.getText().trim();

            Appeal existingAppeal = court.getRealAppeal(appealId);
            if (existingAppeal == null) {
                JOptionPane.showMessageDialog(this, 
                        "Appeal not found.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Judge judge = court.getRealJudge(judgeId);
            if (judge == null) {
                JOptionPane.showMessageDialog(this, 
                        "Judge not found for ID=" + judgeId, 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            String currentSummary = existingAppeal.getCurrentVerdict().getVerdictSummary();
            String newSummary = currentSummary + " | Appeal Decision: " + decision.toUpperCase() + " (" + comments + ")";
            Verdict newVerdict = new Verdict(newSummary, decisionDate, judge, existingAppeal.getCurrentVerdict().getCasee(), null);
            Appeal updatedAppeal = new Appeal(
                    existingAppeal.getAppealSummary(),
                    existingAppeal.getAppealDate(),
                    existingAppeal.getCurrentVerdict(),
                    newVerdict
            );
            if (court.addAppeal(updatedAppeal)) {
                JOptionPane.showMessageDialog(this, 
                        "Appeal decision recorded successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                        "Failed to record appeal decision.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException | ParseException ex) {
            JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // 5) View Case Statuses by Type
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
        JOptionPane.showMessageDialog(this, sb.toString(), 
                "Case Statuses by Type", 
                JOptionPane.INFORMATION_MESSAGE);
    }

    // 6) Smart Search Cases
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
                "Smart Search Cases", 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String accusedName = accusedNameField.getText().trim().toLowerCase();
        String cTypeInput = caseTypeField.getText().trim().toLowerCase();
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
                        "Invalid date format. Date filter ignored.", 
                        "Search Warning", 
                        JOptionPane.WARNING_MESSAGE);
                searchDate = null;
            }
        }

        for (Case c : court.getAllCases().values()) {
            boolean match = true;
            // Accused name check
            if (!accusedName.isEmpty()) {
                String fullName = (c.getAccused().getFirstName() + " " + c.getAccused().getLastName()).toLowerCase();
                if (!fullName.contains(accusedName)) {
                    match = false;
                }
            }
            // Case type check
            if (!cTypeInput.isEmpty()) {
                String realType = c.getCaseType().toString().toLowerCase();
                if (!realType.contains(cTypeInput)) {
                    match = false;
                }
            }
            // Date check
            if (searchDate != null) {
                String cDateStr = sdf.format(c.getOpenedDate());
                String searchDateStr = sdf.format(searchDate);
                if (!cDateStr.equals(searchDateStr)) {
                    match = false;
                }
            }
            if (match) {
                matched.add(c);
            }
        }

        if (matched.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "No cases found matching the criteria.", 
                    "Smart Search", 
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sb = new StringBuilder("Matching Cases:\n");
            for (Case c : matched) {
                sb.append(" - ").append(c.getCode())
                  .append(" | Accused: ").append(c.getAccused().getFirstName()).append(" ").append(c.getAccused().getLastName())
                  .append(" | Opened: ").append(sdf.format(c.getOpenedDate()))
                  .append(" | Type: ").append(c.getCaseType())
                  .append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), 
                    "Smart Search Results", 
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // 7) Upcoming Notifications (Meetings in next 14 days)
    private void viewUpcomingNotifications() {
        Judge me = court.getRealJudge(judgeId);
        if (me == null) {
            JOptionPane.showMessageDialog(this, 
                    "Judge not found. ID = " + judgeId, 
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
                if (c.getVerdict() != null && c.getVerdict().getJudge() != null &&
                    c.getVerdict().getJudge().getId() == judgeId) {
                    upcoming.add(m);
                }
            }
        }
        if (upcoming.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "No upcoming meetings in the next 14 days.", 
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
            JOptionPane.showMessageDialog(this, sb.toString(), 
                    "Upcoming Notifications", 
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // 8) Advanced Scheduling
    private void openAdvancedScheduling() {
        new advancedScheduling().setVisible(true);
    }

    // 9) ≥3 Same Gender Testimonies
    private void sameGenderTestimonies() {
        String[] genders = {"M", "F"};
        String choice = (String) JOptionPane.showInputDialog(
                this, "Select Gender:", 
                "≥3 Same Gender Testimonies",
                JOptionPane.PLAIN_MESSAGE, null, genders, genders[0]);
        if (choice == null) return;
        try {
            Gender g = Gender.valueOf(choice);
            List<Case> result = court.findCasesWithMoreThanThreeTestimoniesFromSameGender(g);
            if (result.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                        "No cases found with ≥3 testimonies from " + choice + " witnesses.",
                        "Same Gender Testimonies",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                StringBuilder sb = new StringBuilder("Cases with ≥3 testimonies from " + choice + ":\n");
                for (Case c : result) {
                    sb.append(" - ").append(c.getCode()).append("\n");
                }
                JOptionPane.showMessageDialog(this, sb.toString(),
                        "Same Gender Testimonies",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(),
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // 10) Unique Crime Tools
    private void uniqueCrimeTools() {
        String crimeScene = JOptionPane.showInputDialog(this, 
                "Enter Crime Scene:", 
                "Unique Crime Tools", 
                JOptionPane.PLAIN_MESSAGE);
        if (crimeScene == null || crimeScene.trim().isEmpty()) return;
        Set<String> tools = court.findUniqueCrimeToolsByCrimeScene(crimeScene.trim());
        if (tools.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "No unique crime tools found for scene '" + crimeScene + "'.", 
                    "Unique Crime Tools", 
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sb = new StringBuilder("Unique Crime Tools for scene '" + crimeScene + "':\n");
            for (String tool : tools) {
                sb.append(" - ").append(tool).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(),
                    "Unique Crime Tools", 
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // 11) Family Cases with Witnesses from Both Sides
    private void familyCasesBothSides() {
        List<FamilyCase> result = court.findFamilyCasesWithWitnessesFromBothSides();
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "No family cases with witnesses from both sides found.", 
                    "Family Cases", 
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sb = new StringBuilder("Family Cases with witnesses from both sides:\n");
            for (FamilyCase fc : result) {
                sb.append(" - ").append(fc.getCode()).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(),
                    "Family Cases (Both Sides)",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // 12) Logout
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

    // Example main for testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new judgeDashboard(1001).setVisible(true));
    }
}

/**
 * BackgroundImagePanel loads and paints an image as the background.
 */
class BackgroundImagePanel extends JPanel {
    private Image backgroundImage;

    public BackgroundImagePanel(String imagePath) {
        // Load the image from the classpath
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
            // Draw the image scaled to fit the panel
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}

/**
 * RoundedButton is a custom button with rounded corners.
 */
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
        // Enable anti-aliasing for smooth edges
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw the rounded rectangle background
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
