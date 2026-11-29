import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public class PlaybackQueue {
    public enum RepeatMode {OFF, ALL, ONE}

    private final List<Track> trackList;
    private int currentTrackIndex;
    private RepeatMode repeatMode = RepeatMode.OFF;

    // Initialize the queue with the track list and the index of the current track
    public PlaybackQueue(List<Track> tracks,int startIndex) throws IllegalArgumentException {
        if ( startIndex >= tracks.size()) {
            throw  new IllegalArgumentException("The startIndex is not in the list");
        }
        // Copy the tracks so the queue doesn't change when searching the library
        trackList = List.copyOf(tracks);
        currentTrackIndex = startIndex;
    }

    // Optional since the queue can be empty and that is still valid
    public Optional<Track> current() {
        return Optional.ofNullable(trackList.get(currentTrackIndex));
    }

    // Returns the next track (when the next button was pressed)
    public Optional<Track> next() {
        // If the current index is the last track in the list
        if(currentTrackIndex == trackList.size() - 1) {
            // If the repeat mode is all go back to the first track
            if(repeatMode == RepeatMode.ALL) {
                currentTrackIndex = 0;
            } else {
                // return empty if anything else
                return Optional.empty();
            }
        } else{
            // if the track has more songs return the next
            currentTrackIndex++;
        }

        return Optional.ofNullable(trackList.get(currentTrackIndex));
    }

    // Returns the previous track if exists
    public Optional<Track> previous() {
        // If the current track is the first return null
        if(currentTrackIndex == 0) {
            return Optional.empty();
        }
        currentTrackIndex--;
        return Optional.ofNullable(trackList.get(currentTrackIndex));
    }


    // Returns the next track when the previous ended on its own
    public Optional<Track> nextAfterEnd() {

        // If repeatmode is one replay the current track
        if(repeatMode == RepeatMode.ONE) {
            return Optional.ofNullable(trackList.get(currentTrackIndex));
        }

        // If the current index is the last track in the list
        if(currentTrackIndex == trackList.size() - 1) {
            // If the repeat mode is all go back to the first track
            if(repeatMode == RepeatMode.ALL) {
                currentTrackIndex = 0;
            } else {
                // return empty if anything else
                return Optional.empty();
            }
        } else{
            // if the track has more songs return the next
            currentTrackIndex++;
        }

        return Optional.ofNullable(trackList.get(currentTrackIndex));
    }

    public boolean hasNext() {
        return currentTrackIndex < trackList.size() - 1;
    }


    public int size() {
        return trackList.size();
    }
    public List<Track> getTracks() {
        return trackList;
    }

    public void setRepeatMode(RepeatMode mode) {
        repeatMode = mode;
    }
}
