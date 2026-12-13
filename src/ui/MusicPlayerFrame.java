package ui;

import audio.AudioPlayer;
import controller.PlayerController;
import settings.ColorSettings;
import source.LocalMusicSource;
import source.MusicSource;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MusicPlayerFrame extends JFrame {

    private MusicSource source;
    private PlayerController controller;
    private  ColorSettings cs;

    public enum Views { LIBRARY, SOURCES, SETTINGS }
    private final CardLayout cardLayout = new CardLayout();
    private JPanel contentPanel = new JPanel(cardLayout);
    public MusicPlayerFrame(ColorSettings colorSettings, MusicSource musicSource, PlayerController playerController){
        source = musicSource;
        controller = playerController;
        cs = colorSettings;
        setTitle("Ciculi Jozsef's Music Player");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024,768);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());
        getContentPane().setBackground(cs.getBackground());
        getRootPane().setBackground(cs.getBackground());
        getRootPane().setBorder(BorderFactory.createEmptyBorder());


        // Add components
        PlayBarPanel playBar = new PlayBarPanel(cs, controller);
        add(playBar,BorderLayout.SOUTH);
        MenuBarPanel menuBarPanel = new MenuBarPanel(cs, this);
        add(menuBarPanel, BorderLayout.WEST);

        contentPanel.add(new LibraryPanel(cs, source, controller), Views.LIBRARY.toString());
        contentPanel.add(new SourcesPanel(cs), Views.SOURCES.toString());
        contentPanel.add(new SettingsPanel(cs), Views.SETTINGS.toString());

        add(contentPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    public void showView(Views view) {
        cardLayout.show(contentPanel, view.toString());
    }


    static ExecutorService executorService;
    static AudioPlayer player;
    public static void main(){
        ColorSettings colorSettings = new ColorSettings();

        // Fixes white line at the edge of the frame
        System.setProperty("sun.java2d.uiScale", "1.0");

       MusicSource s = new LocalMusicSource(Path.of("test"));
        executorService = Executors.newSingleThreadExecutor();
        player = new AudioPlayer();

        PlayerController contr = new PlayerController(player,executorService);
        contr.setMusicSource(s);


        SwingUtilities.invokeLater(() -> new MusicPlayerFrame(new ColorSettings(),s, contr));
    }

}
