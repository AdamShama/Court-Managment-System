package view;

import control.Court;
import model.Courtroom;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class courrtBookingWindow extends JFrame {

    private Court court;
    private JComboBox<Integer> courtroomComboBox;
    private JTextField dateField;

    public courrtBookingWindow() {
        setTitle("Courtroom Booking");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        court = Court.getInstance();

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);

        JLabel label = new JLabel("Select Courtroom:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(label, gbc);

        // Build a list of courtroom numbers from court
        ArrayList<Integer> courtroomNumbers = new ArrayList<>(court.getAllCourtrooms().keySet());
        courtroomComboBox = new JComboBox<>(courtroomNumbers.toArray(new Integer[0]));
        gbc.gridx = 1;
        panel.add(courtroomComboBox, gbc);

        JLabel dateLabel = new JLabel("Enter Date (dd/MM/yyyy):");
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(dateLabel, gbc);

        dateField = new JTextField(10);
        gbc.gridx = 1;
        panel.add(dateField, gbc);

        JButton bookButton = new JButton("Book Courtroom");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(bookButton, gbc);

        bookButton.addActionListener(e -> {
            // Placeholder logic for booking
            try {
                int roomNum = (int) courtroomComboBox.getSelectedItem();
                String dateStr = dateField.getText().trim();
                // You might parse the date, check if free, etc.
                JOptionPane.showMessageDialog(this, 
                        "Courtroom " + roomNum + " booked for " + dateStr, 
                        "Booking Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, 
                        "Error booking courtroom: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new courrtBookingWindow().setVisible(true));
    }
}
