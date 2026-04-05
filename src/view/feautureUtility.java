package view;

import javax.swing.*;
import java.awt.*;

public class feautureUtility {
    public static void showWindow(String title) {
        JFrame frame = new JFrame(title);
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(60, 60, 60));

        JLabel label = new JLabel(title + " Window");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        label.setForeground(Color.WHITE);
        panel.add(label);

        frame.add(panel);
        frame.setVisible(true);
    }
}
