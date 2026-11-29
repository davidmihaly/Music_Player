import audio.AudioPlayer;
import java.util.List;

public interface ControllerListener {
    void onLibraryChanged(List<Track> tracks);
    void onTrackChanged(Track track);
    void onStateChanged(AudioPlayer.PlayerState state);
    void onError(String message);
}