package controller;

import audio.AudioPlayer;
import models.Track;

import java.util.List;

public interface ControllerListener {
    void onLibraryChanged(List<Track> tracks);
    void onTrackChanged(Track track);
    void onStateChanged(AudioPlayer.PlayerState state);
    void onError(String message);
}