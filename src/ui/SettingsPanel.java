package ui;

import settings.ColorSettings;

import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {
    private final ColorSettings cs;
    public SettingsPanel(ColorSettings colorSettings){
        cs = colorSettings;
        setBackground(cs.getPlaybar());
    }
}
