package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DashBoard extends JFrame {

    public DashBoard() {
        setTitle("Main Dashboard");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(new Color(255, 255, 255));

        // Use a flexible layout (GridBagLayout)
        GridBagLayout layout = new GridBagLayout();
        JPanel panel = new JPanel(layout);
        panel.setBackground(new Color(245, 245, 245)); // Light gray background

        // Add the title label with modern styling
        JLabel titleLabel = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setForeground(new Color(0, 51, 102));
        titleLabel.setPreferredSize(new Dimension(800, 50));
        panel.add(titleLabel, getConstraints(0, 0, 2, 1));

        // Add feature buttons with modern design
        addFeatureButton(panel, "Witness Testimony", WitnessTestimonyWindow.class, 0, 1);
        addFeatureButton(panel, "Case Management", CaseManagementWindow.class, 1, 1);
        addFeatureButton(panel, "Courtroom Booking", CourtroomBookingWindow.class, 0, 2);
        addFeatureButton(panel, "Visitor Reporting", VisitorReportingWindow.class, 1, 2);
        addFeatureButton(panel, "Advanced Scheduling", advancedScheduling.class, 0, 3);
        addFeatureButton(panel, "Public Verdict Viewing", PublicVerdictViewingWindow.class, 1, 3);

        // Add the panel to the frame
        add(panel);
    }

    // Helper method to create GridBagConstraints for layout
    private GridBagConstraints getConstraints(int gridx, int gridy, int gridwidth, int gridheight) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;
        constraints.gridheight = gridheight;
        constraints.insets = new Insets(10, 10, 10, 10); // Space between buttons
        constraints.anchor = GridBagConstraints.CENTER;
        return constraints;
    }

    // Helper method to add buttons dynamically with modern design
    protected void addFeatureButton(JPanel panel, String buttonText, Class<?> windowClass, int gridx, int gridy) {
        JButton button = new JButton(buttonText);
        button.setFont(new Font("Arial", Font.PLAIN, 18));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 123, 255)); // Blue background
        button.setPreferredSize(new Dimension(250, 60));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 102, 204));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 123, 255));
            }
        });

        // Action to open window
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    JFrame window = (JFrame) windowClass.getDeclaredConstructor().newInstance();
                    window.setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DashBoard.this, "Error opening the window: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        panel.add(button, getConstraints(gridx, gridy, 1, 1));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new DashBoard().setVisible(true);
        });
    }
}
