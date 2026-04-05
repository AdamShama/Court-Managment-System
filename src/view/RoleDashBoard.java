package view;

import javax.swing.*;
import java.awt.*;

public class RoleDashBoard extends DashBoard {

    public RoleDashBoard(String role) {
        super();  // Call the constructor of DashBoard

        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Arial", Font.PLAIN, 18));

        switch (role) {
            case "Admin":
                infoArea.setText("Admin Functions:\n - Manage Users\n - Assign Roles\n - View Reports");
                break;
            case "Judge":
                infoArea.setText("Judge Functions:\n - Review Cases\n - Issue Verdicts\n - Schedule Hearings");
                break;
            case "Lawyer":
                infoArea.setText("Lawyer Functions:\n - Manage Case Files\n - Submit Appeals\n - Track Cases");
                break;
            case "Court Employee":
                infoArea.setText("Court Employee Functions:\n - Schedule Courtrooms\n - Assign Cases\n - Manage Documents");
                break;
            default:
                infoArea.setText("Unknown Role");
                break;
        }

        JPanel panel = (JPanel) getContentPane();
        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.add(new JScrollPane(infoArea), BorderLayout.CENTER);

        setVisible(true); // Ensure the dashboard is visible
    }
}
