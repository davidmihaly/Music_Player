package ui;

import controller.PlayerController;
import settings.ColorSettings;
import ui.components.ControllButton;
import ui.components.CustomIcon;
import ui.components.CustomSliderUI;

import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PlayBarPanel extends JPanel {

    private final ColorSettings cs;
    private final PlayerController controller;

    public PlayBarPanel(ColorSettings colorSettingsArg, PlayerController playerController){
        controller = playerController;
        cs = colorSettingsArg;
        setLayout(new GridBagLayout());
        setBackground(cs.getPlaybar());
        setPreferredSize(new Dimension(240,100));
        setMinimumSize(new Dimension(180,60));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1;

        JPanel infoPanel = createInfoPanel();
        gbc.gridx = 0;
        gbc.weightx = 0.2;
        add(infoPanel,gbc);

        JPanel playControls = createPlayControls();
        gbc.gridx = 1;
        gbc.weightx = 0.6;
        add(playControls, gbc);

        JPanel soundControls = createSoundControls();
        gbc.gridx = 2;
        gbc.weightx = 0.2;
        add(soundControls, gbc);

    }

    private JPanel createSoundControls() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(0,0));
        p.setOpaque(true);
        p.setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.CENTER;

        CustomIcon soundIcon = new CustomIcon(20,20,true, cs.getIconColor());
        JLabel soundIconLabel = new JLabel();
        soundIconLabel.setIcon(soundIcon);
        c.gridx = 0;
        c.insets = new Insets(0, 0, 0, 8);
        p.add(soundIconLabel, c);

        // Volume Slider
        JSlider volumeSlider = new JSlider();
        volumeSlider.setFocusable(false);
        volumeSlider.setBorder(BorderFactory.createEmptyBorder());
        volumeSlider.setUI(new CustomSliderUI(volumeSlider, cs.getSlider(), cs.getSliderFill(), cs.getSliderCircle() ));
        volumeSlider.setOpaque(false);

        // If the bar was clicked jump the slider there
        volumeSlider.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (volumeSlider.getUI() instanceof BasicSliderUI ui) {
                    volumeSlider.setValue(ui.valueForXPosition(e.getX()));
                }
            }
        });

        c.gridx = 1;
        c.insets = new Insets(0, 0, 0, 8);
        p.add(volumeSlider,c);
        p.setBackground(cs.getPlaybar());
        return p;
    }

    private JPanel createPlayControls(){
        JPanel p = new JPanel();
        p.setBackground(cs.getPlaybar());
        p.setPreferredSize(new Dimension(0,0));
        p.setOpaque(true);
        p.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weightx = 1;
        gbc.gridx = 0;

        // Create the control buttons and the corresponding panel
        JPanel controlsPanel = new JPanel();
        controlsPanel.setOpaque(false);
        controlsPanel.setLayout(new BoxLayout(controlsPanel,BoxLayout.X_AXIS));

        ControllButton prevButton = new ControllButton(new CustomIcon(35,35,true,cs.getIconColor()));
        controlsPanel.add(prevButton);
        // Add a 10px gap between the buttons
        controlsPanel.add(Box.createRigidArea(new Dimension(15,0 )));

        ControllButton pauseButton = new ControllButton(new CustomIcon(45,45,true,cs.getIconColor()));
        controlsPanel.add(pauseButton);
        controlsPanel.add(Box.createRigidArea(new Dimension(15, 0)));

        ControllButton nextButton = new ControllButton(new CustomIcon(35,35,true,cs.getIconColor()));
        controlsPanel.add(nextButton);

        gbc.gridy = 0;
        gbc.weighty = 0.5;
        gbc.insets = new Insets(10, 0, 0, 0);
        p.add(controlsPanel, gbc);

        // Create the play slider
        JSlider playSlider = new JSlider();
        playSlider.setPreferredSize(new Dimension(800,30));
        playSlider.setUI(new CustomSliderUI(playSlider, cs.getSlider(), cs.getSliderFill(), cs.getSliderCircle()));
        playSlider.setFocusable(false);
        playSlider.setBorder(BorderFactory.createEmptyBorder());

        playSlider.setOpaque(false);

        // If the bar was clicked jump the slider there
        playSlider.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (playSlider.getUI() instanceof BasicSliderUI ui) {
                    playSlider.setValue(ui.valueForXPosition(e.getX()));
                }
            }
        });

        gbc.gridy = 1;
        gbc.weighty = 0.5;
        gbc.insets = new Insets(0, 0, 10, 0);
        p.add(playSlider, gbc);

        return p;
    }
    private JPanel createInfoPanel() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(0,0));
        p.setLayout(new GridBagLayout());
        p.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weighty = 1;
        gbc.gridy = 1;

        JLabel artistLabel = new JLabel("Ciculi Jozsef");
        artistLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        artistLabel.setForeground(cs.getText());
        gbc.gridx = 0;
        gbc.insets = new Insets(0,0,0,10);
        p.add(artistLabel,gbc);

        JLabel titleLabel = new JLabel("szep cica");
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        titleLabel.setForeground(cs.getText());
        gbc.gridx = 1;
        p.add(titleLabel,gbc);

        return p;
    }

}
