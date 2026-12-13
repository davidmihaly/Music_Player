package ui.components;

import javax.swing.*;
import java.awt.*;

public class ControllButton extends JButton {
    public ControllButton(Icon icon){
        super(icon);
        setPreferredSize(new Dimension(icon.getIconWidth(), icon.getIconHeight()));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
    }
}
