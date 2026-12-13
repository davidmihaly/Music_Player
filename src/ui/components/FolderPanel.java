package ui.components;

import settings.ColorSettings;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


public class FolderPanel extends JPanel{


    private final String name;
    private  boolean hovered = false;
    private ColorSettings cs;
    private JLabel infoLabel;
    public FolderPanel(String name, ColorSettings csArg){

        this.name = name;
        this.cs = csArg;

        setPreferredSize(new Dimension(0,60));
        setBackground(cs.getBackground());
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 32));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Info label: holds the song icon the artist name and song title
        infoLabel = new JLabel(name);
        infoLabel.setIcon(new CustomIcon(30,30,false,cs.getIconColor()));
        infoLabel.setIconTextGap(20);
        infoLabel.setForeground(cs.getSecondaryText());
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        add(infoLabel, BorderLayout.WEST);



        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(cs.getItemHover());
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(cs.getBackground());
                hovered = false;
                repaint();
            }
        });
    }
}

