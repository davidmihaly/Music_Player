package ui.components;

import javax.swing.*;
import java.awt.*;

public class CustomIcon implements Icon {

    private int height;
    private int width;
    private boolean isCircle;
    private Color color;
    public CustomIcon(int width, int height, boolean isCircle, Color color){
        this.height = height;
        this.width = width;
        this.isCircle = isCircle;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);

        // Draw a square or a rectangle
        if (isCircle) {
            g2.fillOval(x, y, width, height);
        } else {
            g2.fillRoundRect(x, y, width, height, 6, 6);
        }

        g2.dispose();
    }
    @Override
    public int getIconWidth() {
        return width;
    }

    @Override
    public int getIconHeight() {
        return height;
    }

}
