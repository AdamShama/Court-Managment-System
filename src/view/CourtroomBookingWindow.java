package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CourtroomBookingWindow extends JFrame {

    private JComboBox<String> courtroomComboBox;
    private JSpinner dateSpinner;

    public CourtroomBookingWindow() {
        setTitle("Courtroom Booking");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel courtroomLabel = new JLabel("Select Courtroom:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(courtroomLabel, gbc);

        String[] courtroomOptions = {"Courtroom 1", "Courtroom 2", "Courtroom 3"};
        courtroomComboBox = new JComboBox<>(courtroomOptions);
        gbc.gridx = 1;
        panel.add(courtroomComboBox, gbc);

        JLabel dateLabel = new JLabel("Select Date:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(dateLabel, gbc);

        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm:ss");
        dateSpinner.setEditor(dateEditor);
        gbc.gridx = 1;
        panel.add(dateSpinner, gbc);

        JButton bookButton = new JButton("Book Courtroom");
        bookButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String courtroom = (String) courtroomComboBox.getSelectedItem();
                String date = dateSpinner.getValue().toString();
                // In future, you may call a control method here in try/catch
                JOptionPane.showMessageDialog(CourtroomBookingWindow.this, "Courtroom " + courtroom + " booked for " + date, "Booking Successful", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(bookButton, gbc);

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CourtroomBookingWindow().setVisible(true));
    }
}
