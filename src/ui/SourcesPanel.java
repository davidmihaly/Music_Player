package ui;

import settings.ColorSettings;

import javax.swing.*;
import java.awt.*;

public class SourcesPanel extends JPanel {
    private final ColorSettings cs;
    public SourcesPanel(ColorSettings colorSettings){
        cs = colorSettings;
        setBackground(cs.getMenuBar());
    }
}
