package view;

import javax.swing.*;
import java.awt.*;

public class roundButton extends JButton {

    private int radius = 30;             // Controls how round the corners are
    private int horizontalPadding = 20;  // Extra horizontal space around text
    private int verticalPadding = 10;    // Extra vertical space around text

    public roundButton(String text) {
        super(text);
        setOpaque(false);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorder(BorderFactory.createEmptyBorder());
    }

    // Setter for corner radius
    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    // Setter for horizontal padding
    public void setHorizontalPadding(int hp) {
        this.horizontalPadding = hp;
        revalidate();
        repaint();
    }

    // Setter for vertical padding
    public void setVerticalPadding(int vp) {
        this.verticalPadding = vp;
        revalidate();
        repaint();
    }

    // Override getInsets() to ensure our padding is used by layout managers
    @Override
    public Insets getInsets() {
        return new Insets(verticalPadding, horizontalPadding, verticalPadding, horizontalPadding);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        size.width += horizontalPadding * 2;
        size.height += verticalPadding * 2;
        // Ensure the button is at least large enough for the round corners
        size.width = Math.max(size.width, radius + horizontalPadding * 2);
        size.height = Math.max(size.height, radius + verticalPadding * 2);
        return size;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        // Enable anti-aliasing for smooth edges
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw the rounded background
        if (getModel().isArmed()) {
            g2.setColor(getBackground().darker());
        } else {
            g2.setColor(getBackground());
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        // Draw the button text centered
        FontMetrics fm = g2.getFontMetrics();
        String text = getText();
        Rectangle textRect = fm.getStringBounds(text, g2).getBounds();
        int textX = (getWidth() - textRect.width) / 2;
        int textY = (getHeight() - textRect.height) / 2 + fm.getAscent();
        g2.setColor(getForeground());
        g2.drawString(text, textX, textY);

        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        // No border
    }
}
