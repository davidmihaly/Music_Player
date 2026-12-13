package ui.components;

import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;

public class CustomSliderUI extends BasicSliderUI {

    private final Color lineColor;
    private final Color fillColor;
    private final Color circleColor;
    public CustomSliderUI(JSlider slider, Color lineColor, Color fillColor, Color circleColor) {
        super(slider);
        this.lineColor = lineColor;
        this.fillColor = fillColor;
        this.circleColor = circleColor;
    }

    @Override
    protected Dimension getThumbSize() {
        return new Dimension(12, 12);
    }

    @Override
    public void paintTrack(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int lineHeight = 4;
        int y = trackRect.y + (trackRect.height - lineHeight) / 2;

        // Adjust background line stuff
        g2.setColor(lineColor);
        g2.fillRoundRect(trackRect.x, y, trackRect.width, lineHeight, lineHeight, lineHeight);

        // filled part of the line
        int fillWidth = thumbRect.x + (thumbRect.width / 2) - trackRect.x;
        g2.setColor(fillColor);
        g2.fillRoundRect(trackRect.x, y, Math.max(0, fillWidth), lineHeight, lineHeight, lineHeight);

        g2.dispose();
    }

    @Override
    public void paintThumb(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(circleColor);
        g2.fillOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);

        g2.dispose();
    }




}