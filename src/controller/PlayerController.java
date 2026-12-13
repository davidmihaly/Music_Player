package controller;

import audio.AudioPlayer;
import audio.PlayerListener;
import models.PlaybackQueue;
import models.Track;
import source.MusicSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;

// Defines methods which control the music player
public class PlayerController {
    private final AudioPlayer player;
    private final Executor executor; // The controllers executor
    private final List<ControllerListener> listeners = new ArrayList<>();
    private MusicSource source;
    private PlaybackQueue queue;
    private List<Track> library;

    private class ControllerPlayerListener implements PlayerListener{
        public void  onTrackStarted() {
            ;
        }

        // The stream was played to the end and stopped naturally
        public void onTrackFinished(){
            executor.execute(PlayerController.this::nextAfterEnd);
        }

        public void onError(String message){
            executor.execute(() -> onError(message));
        }
    }



    public PlayerController(AudioPlayer player, Executor executor) {
        this.executor = executor;
        this.player = player;
        player.addListener(new ControllerPlayerListener());
    }

    // Helpers

    // Notify listeners of the error
    private void onError(String message) {
        for ( ControllerListener listener : listeners){
            listener.onError(message);
        }
    }

    // Notify listeners that the library has changed succesfully
    private void onLibraryChanged(){
        for ( ControllerListener listener : listeners){
            listener.onLibraryChanged(library);
        }
    }

    private void onTrackChanged(Track track) {
        for ( ControllerListener listener : listeners){
            listener.onTrackChanged(track);
        }
    }

    private void onStateChanged(AudioPlayer.PlayerState state){
        for(ControllerListener listener : listeners){
            listener.onStateChanged(state);
        }
    }

    private void handleTrackFinished() {
        if (player.getState() != AudioPlayer.PlayerState.STOPPED) {
            return;                              // stale event, a newer track is already playing
        }
        if (queue == null) return;
        Optional<Track> track = queue.nextAfterEnd();
        if(track.isPresent()){
            playTrack(track.get(), 0);
        }
    }

    private void playTrack(Track track, long startMicros) {

        try {
            InputStream in = source.openAudio(track);
            player.play(in, startMicros);
            onTrackChanged(track);
        } catch (IOException e) {
            onError("Cannot open " + track.getTitle() + ": " + e.getMessage());
        }
    }

    // Controls:

    public void setMusicSource(MusicSource source) {
        // stop the player
        player.stop();

        this.source = source;
        // Try to set library
        try{
            library = source.loadTracks();
        } catch (IOException e) {
            onError("IO Error while loading the tracks");
        }

        onLibraryChanged();
    }

    // Called when playing a new song
    public void playTrack(int index) {
        // Update queue
        queue = new PlaybackQueue(library, index);
        Optional<Track> currentTrack = queue.current();

        // If we got back an existing track
        if(currentTrack.isPresent()) {
            playTrack(currentTrack.get(), 0);
        }
    }

    // Depending on the state of the player handle the pause button
    public void pause(){
        AudioPlayer.PlayerState state = player.getState();

        switch (state) {
            // If it's paused resume
            case PAUSED:
                player.resume();
                onStateChanged(AudioPlayer.PlayerState.PLAYING);
                break;
            case PLAYING:
                player.pause();
                onStateChanged(AudioPlayer.PlayerState.PLAYING);
                break;
            case STOPPED:
                // Play the current track from the start
                Optional<Track> currentTrack = queue.current();
                if(currentTrack.isPresent()) {
                    playTrack(currentTrack.get(), 0);
                }
                break;
        }
    }

    public void stop(){
        player.stop();
        onStateChanged(AudioPlayer.PlayerState.STOPPED);
    }

    public void nextAfterEnd(){
        Optional<Track> currentTrack = queue.nextAfterEnd();
        // If we got back an existing track
        if(currentTrack.isPresent()) {
            playTrack(currentTrack.get(), 0);
        }
    }

    public void next(){
        Optional<Track> currentTrack = queue.next();
        // If we got back an existing track
        if(currentTrack.isPresent()) {
            playTrack(currentTrack.get(), 0);
        }
    }

    public void previous(){
        Optional<Track> currentTrack = queue.previous();
        // If we got back an existing track
        if(currentTrack.isPresent()) {
            playTrack(currentTrack.get(), 0);
        }
    }

    public void seek(long microSeconds){
        Optional<Track> currentTrack = queue.current();
        if(currentTrack.isPresent()) {
            playTrack(currentTrack.get(), microSeconds);
        }
    }

    public void setVolume(double volume){
        player.setVolume(volume);
    }

    public long getPositionMicroS(){
        return player.getPositionMicroSeconds();
    }

    public Optional<Track> getCurrentTrack(){
        return queue.current();
    }

    public AudioPlayer.PlayerState getState(){
        return player.getState();
    }

    public void addListener(ControllerListener l){
        listeners.add(l);
    }

    public void removeListener(ControllerListener l){
        listeners.remove(l);
    }
}
