package settings;

import java.awt.*;

public class ColorSettings {

    private Color accent;
    private Color playbar;
    private Color background;
    private Color menuBar;
    private Color border;
    private Color text;
    private Color secondaryText;
    private Color mutedText;
    private Color iconColor;
    private Color sliderFill;
    private Color slider;
    private Color sliderCircle;
    private Color itemHover;
    private Color itemActive;
    public ColorSettings(){
        // Background
        accent = Color.decode("#FF7F50");
        playbar = new Color(28, 32, 41);
        background = new Color(15, 17, 21);
        menuBar = new Color(22, 25, 32);
        border = new Color(46, 52, 66);

        // Items colors (ex. tracks)
        itemHover = new Color(125, 211, 252);
        itemActive = new Color(30, 58, 76);

        // Text and icons
        text = new Color(226, 232, 240);
        secondaryText = new Color(148, 163, 184);
        mutedText = new Color(100, 116, 139);
        iconColor = new Color(203, 213, 225);

        // Sliders
        slider = new Color(46, 52, 66);
        sliderFill = new Color(56, 189, 248);
        sliderCircle = new Color(248, 250, 252);
    }

    public Color getAccent() {
        return accent;
    }
    public Color getBackground() {
        return background;
    }
    public Color getMenuBar() {
        return menuBar;
    }
    public Color getPlaybar() {
        return playbar;
    }
    public Color getSecondaryText() {
        return secondaryText;
    }
    public Color getText() {
        return text;
    }
    public Color getSlider() {
        return slider;
    }

    public Color getSliderFill() {
        return sliderFill;
    }

    public Color getSliderCircle() {
        return sliderCircle;
    }

    public Color getIconColor() {
        return iconColor;
    }

    public Color getMutedText() {
        return mutedText;
    }

    public Color getBorder() {
        return border;
    }

    public Color getItemHover() {
        return itemHover;
    }

    public Color getItemActive() {
        return itemActive;
    }
}

