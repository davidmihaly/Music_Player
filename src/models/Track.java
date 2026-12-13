package models;

import java.util.Objects;

public class Track implements  ViewElement{
    private final String id;
    private final String title;
    private final String artist;

    public static final long UNKNOWN_DURATION = -1;

    // Stores the song duration in microseconds
    private final long duration;
    private final String time;

    public Track(String id, String title, String artist, long duration){
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        time = formatTime(duration);
    }

    public String getId(){
        return id;
    }

    public String getTitle(){
        return title;
    }

    public String getArtist(){
        return artist;
    }

    public long getDuration() {
        return duration;
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((Track) o).id);
    }

    @Override
    public int hashCode(){
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return artist + " - " + title + " (" + Long.toString(duration) + ")";
    }

    private String formatTime(long micros) {
        if (micros < 0) {
            return "--:--:--";
        }
        long totalSeconds = micros / 1_000_000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }

    public String getTime() {
        return time;
    }
}
