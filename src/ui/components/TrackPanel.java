package ui.components;

import settings.ColorSettings;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedList;

public class TrackPanel extends JPanel{


    private LinkedList<TrackClickListener> listeners = new LinkedList<>();
    private int trackIndex;
    private  boolean hovered = false;
    private boolean playing = false;
    private ColorSettings cs;
    private JLabel infoLabel;
    public TrackPanel(String artist, String title, String duration, ColorSettings csArg, int index){
        trackIndex = index;
        this.cs = csArg;

        setPreferredSize(new Dimension(0,60));
        setBackground(cs.getBackground());
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 32));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Info label: holds the song icon the artist name and song title
        infoLabel = new JLabel(artist + "-" + title);
        infoLabel.setIcon(new CustomIcon(30,30,false,cs.getIconColor()));
        infoLabel.setIconTextGap(20);
        infoLabel.setForeground(cs.getSecondaryText());
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        add(infoLabel, BorderLayout.WEST);

        // Duration
        JLabel durationLabel = new JLabel(duration);
        add(durationLabel, BorderLayout.EAST);
        durationLabel.setForeground(cs.getSecondaryText());

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(cs.getItemHover());
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if(playing){
                    setBackground(cs.getItemActive());
                }else {
                    setBackground(cs.getBackground());

                }
                hovered = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e){
                for(TrackClickListener l : listeners){
                    l.trackClicked(trackIndex);
                }
            }

        });
    }



    public void setPlaying(boolean playing) {
        this.playing = playing;
        if(playing){
            infoLabel.setIcon(new CustomIcon(30,30,false, cs.getAccent()));
            infoLabel.setForeground(cs.getAccent());
            setBackground(cs.getItemActive());
        }else{
            infoLabel.setIcon(new CustomIcon(30,30,false,cs.getIconColor()));
            infoLabel.setForeground(cs.getSecondaryText());
            setBackground(cs.getBackground());
        }
    }

    public void addListener(TrackClickListener l){
        listeners.add(l);
    }

}
