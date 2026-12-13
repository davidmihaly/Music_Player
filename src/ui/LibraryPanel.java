package ui;

import audio.AudioPlayer;
import controller.ControllerListener;
import controller.PlayerController;
import models.Folder;
import models.Track;
import settings.ColorSettings;
import source.MusicSource;
import ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LibraryPanel extends JPanel implements TrackClickListener, ControllerListener {

    private int currentActive = -1;
    private List <Track> tracks = new ArrayList<>();
    private List<TrackPanel> trackPanels = new ArrayList<>();
    private MusicSource source;
    private PlayerController controller;

    private JLabel folderPathLabel;
    private JPanel currentFolderPanel;
    private JPanel tracksContainer;
    private JScrollPane scrollPane;
    private final ColorSettings cs;
    public LibraryPanel(ColorSettings colorSettings, MusicSource musicSource, PlayerController playerController){
        cs = colorSettings;
        source = musicSource;
        controller = playerController;

        controller.addListener(this);

        setBackground(cs.getBackground());
        setLayout(new BorderLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        currentFolderPanel = createCurrentFolderPanel();
        add(currentFolderPanel, BorderLayout.NORTH);

        scrollPane = createSongListPanel();
        add(scrollPane, BorderLayout.CENTER);

        addFolder();
        addTracks();
    }

    // Create the current folder panel
    private JPanel createCurrentFolderPanel(){
        JPanel p = new JPanel();
        p.setLayout(new GridBagLayout());
        p.setOpaque(true);
        p.setPreferredSize(new Dimension(0, 70));
        p.setBackground(cs.getPlaybar());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 0;
        gbc.weighty = 1;

        ControllButton backButton = new ControllButton(new CustomIcon(30,30,false,cs.getIconColor()));
        gbc.gridx = 0;
        gbc.insets = new Insets(0,20,0,10);
        p.add(backButton, gbc);

        ControllButton folderButton = new ControllButton(new CustomIcon(30,30,false,cs.getIconColor()));
        gbc.gridx = 1;
        gbc.insets = new Insets(0,0,0,20);
        p.add(folderButton, gbc);

        folderPathLabel = new JLabel(source.getPath());
        folderPathLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        folderPathLabel.setForeground(cs.getText());
        gbc.gridx = 2;
        p.add(folderPathLabel, gbc);

        gbc.gridx = 3;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        p.add(Box.createHorizontalGlue(), gbc);

        return p;
    }

    private JScrollPane createSongListPanel(){
        // TracksContainer holds the tracks
        tracksContainer = new JPanel();
        tracksContainer.setLayout(new BoxLayout(tracksContainer, BoxLayout.Y_AXIS));
        tracksContainer.setBackground(cs.getBackground());
        tracksContainer.setOpaque(true);

        // Pins tracks container to north
        JPanel viewportWrapper = new JPanel(new BorderLayout());
        viewportWrapper.setBackground(cs.getBackground());
        viewportWrapper.add(tracksContainer, BorderLayout.NORTH);

        scrollPane = new JScrollPane(viewportWrapper);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Removes default white border
        scrollPane.getViewport().setBackground(cs.getBackground());
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Increate speed
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }


    // Gets the folder from the source and adds them
    private void addFolder(){
        List <Folder> folders = new ArrayList<>();
        try{
            folders = source.getFolders();
        }catch(IOException e){
            // TO DO Error Message
            return;
        }

        for(Folder f : folders){
            FolderPanel fp = new FolderPanel(f.getName(),cs);
            tracksContainer.add(fp);
        }
    }

    // Loads the trackContainer with tracks in source
    private void addTracks(){
        try{
            tracks = source.loadTracks();
        }catch(IOException e){
            // TO DO Error Message
            return;
        }
        for(Track t : tracks){
            TrackPanel tp = new TrackPanel(t.getArtist(),t.getTitle(),t.getTime(),cs, tracks.indexOf(t));
            tp.addListener(this);
            trackPanels.add(tp);
            tracksContainer.add(tp);
        }
    }

    private void playTrack(int index){
        controller.playTrack(index);
        setActiveRow(index);
    }

    private void setActiveRow(int index) {
        if (currentActive != -1) {
            trackPanels.get(currentActive).setPlaying(false);
        }
        currentActive = index;
        if (index != -1) {
            trackPanels.get(index).setPlaying(true);
        }
    }

    // If a track gets clicked start playing it and set it to active
    @Override
    public void trackClicked(int index) {
        playTrack(index);
    }

    public void onLibraryChanged(List<Track> tracks){
        //
    }
    public void onTrackChanged(Track track){
        System.out.println("track changed");
        setActiveRow(tracks.indexOf(track));

    }
    public void onStateChanged(AudioPlayer.PlayerState state){

    }
    public void onError(String message){

    }
}
