package audio;

public interface PlayerListener {
    // The line has been opened and audio is now playing
    void onTrackStarted();

    // The stream was played to the end and stopped naturally
    void onTrackFinished();

    void onError(String message);
}
