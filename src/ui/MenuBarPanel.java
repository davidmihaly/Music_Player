package ui;

import settings.ColorSettings;

import javax.swing.*;
import java.awt.*;

public class MenuBarPanel extends JPanel {

    private class MenuButton extends JButton{

        private boolean active;
        private boolean hovered;
        public MenuButton(String text){
            super(text);
            setForeground(colorSettings.getText());
            setFont(new Font("Arial", Font.PLAIN, 24));
            setPreferredSize(new Dimension(250,50));
            // Take up all of the width of the parent element
            setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));

            // Avoids visual glitches from the jButton
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setHorizontalAlignment(SwingConstants.LEFT);

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            if(active){
                setForeground(colorSettings.getAccent());
            }else{
                setForeground(colorSettings.getText());
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {

                g2.setColor(colorSettings.getAccent());
                g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            } else if (hovered) {
                g2.setColor(new Color(255, 255, 255, 18)); // Softer hover tint
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private final MusicPlayerFrame musicPlayerFrame;
    private final ColorSettings colorSettings;
    public MenuBarPanel(ColorSettings colorSettingsArg, MusicPlayerFrame musicPlayerFrameArg){
        colorSettings =colorSettingsArg;
        musicPlayerFrame = musicPlayerFrameArg;
        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));
        setBackground(colorSettings.getMenuBar());
        setPreferredSize(new Dimension(250,600));
        setMinimumSize(new Dimension(180,400));
        setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        MenuButton libraryButton = new MenuButton("Library");
        add(libraryButton);
        libraryButton.setActive(true);
        MenuButton sourcesButton = new MenuButton("Sources");
        add(sourcesButton);
        MenuButton settingButton = new MenuButton("Settings");
        add(settingButton);

        libraryButton.addActionListener(e -> {
            libraryButton.setActive(true);
            sourcesButton.setActive(false);
            settingButton.setActive(false);
            musicPlayerFrame.showView(MusicPlayerFrame.Views.LIBRARY);
        });

        sourcesButton.addActionListener(e -> {
            libraryButton.setActive(false);
            sourcesButton.setActive(true);
            settingButton.setActive(false);
            musicPlayerFrame.showView(MusicPlayerFrame.Views.SOURCES);
        });

        settingButton.addActionListener(e -> {
            libraryButton.setActive(false);
            sourcesButton.setActive(false);
            settingButton.setActive(true);
            musicPlayerFrame.showView(MusicPlayerFrame.Views.SETTINGS);
        });
    }
}
