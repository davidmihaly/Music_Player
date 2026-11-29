package audio;

import javax.sound.sampled.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class AudioPlayer {

    public enum PlayerState {STOPPED, PLAYING, PAUSED};

    // Volume must be between 0 and 1.0
    private volatile double volume = 1.0;
    private PlaybackTask currentTask;
    private final List<PlayerListener> listeners = new CopyOnWriteArrayList<>();

    // Flags are kept in an inner class to avoid threading issues
    // It is created when a playback starts and gets deleted when another playback starts
    private final class PlaybackTask implements Runnable {
        private final InputStream source;
        private final long startMicroSeconds;
        private volatile boolean cancelled;
        private volatile boolean paused;
        private volatile boolean finished;
        private volatile SourceDataLine line;
        private Thread thread;

        // Returns the player state based on the flags
        public PlayerState getState(){
            if(cancelled || finished) {
                return PlayerState.STOPPED;
            }
            if(paused) {
                return PlayerState.PAUSED;
            }
            return PlayerState.PLAYING;
        }

        public PlaybackTask(InputStream source, long startMicroSeconds){
            this.source = source;
            this.startMicroSeconds = startMicroSeconds;
        }

        // Only write out errors if the task is not cancelled
        private  void reportError(String message){
            if(!cancelled){
                notifyError(message);
            }
        }

        @Override
        public void run() {
            boolean trackFinished = false;
            try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(source)) {
                // Get the audioFormat of the stream
                AudioFormat baseFormat = audioStream.getFormat();

                // Create an audioFormat encoded in 16 bit little endian pcm
                // this format is what the soundcard will accept
                AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, baseFormat.getSampleRate(), 16,
                        baseFormat.getChannels(), baseFormat.getChannels() * 2, baseFormat.getSampleRate(), false);

                try (AudioInputStream decoded = AudioSystem.getAudioInputStream(pcm, audioStream);
                     SourceDataLine dataLine = AudioSystem.getSourceDataLine(pcm)) {

                    // If the startMicroSeconds is not 0 skip in the song
                    skipTo(decoded, pcm, startMicroSeconds);



                    // Calculate the bytes for the buffer (approximately 0.2 s of song length)
                    int bufferBytes = (int) (pcm.getFrameRate() * 0.2) * pcm.getFrameSize();
                    dataLine.open(pcm, bufferBytes);

                    // !!
                    synchronized (this) {
                        if (cancelled) {
                            return;
                        }
                        // Publish line
                        line = dataLine;
                        applyVolume(dataLine);
                        if (!paused) {
                            dataLine.start();
                        }
                    }
                    notifyStarted();

                    // set buffer to get 1024 frames of audio
                    byte[] buffer = new byte[pcm.getFrameSize() * 1024];
                    int read;
                    //Check if the task was cancelled if not fill the buffer, read gets the number of
                    // valid bytes
                    while (!cancelled && (read = decoded.read(buffer, 0, buffer.length)) != -1) {
                        int offset = 0;
                        while (offset < read && !cancelled) {
                            waitWhilePaused();                                   // blocks here while paused
                            offset += dataLine.write(buffer, offset, read - offset);
                        }
                    }
                    waitWhilePaused();
                    if (!cancelled) {
                        // Wait until the buffered audio runs out
                        dataLine.drain();
                        trackFinished = true;
                    }
                }
            } catch (UnsupportedAudioFileException e) {
                reportError("Unsupported audio format");
            } catch (LineUnavailableException e) {
                reportError("Audio device unavailable");
            } catch (IOException e) {
                reportError("Could not read the file");
            } catch (IllegalArgumentException e) {
                reportError("Format not supported by this device");
            } catch (InterruptedException e) {
                // Interrupted exception means that the thread was intrerupted
                Thread.currentThread().interrupt();
            } finally {

                try {
                    source.close();
                } catch (IOException e) {
                    // exception
                }
                finished = true;
                if (trackFinished && !cancelled) {
                    notifyFinished();
                }
            }
        }
        private synchronized void waitWhilePaused() throws InterruptedException {
            while (paused && !cancelled) {
                wait();
            }
        }

        synchronized void updateVolume(){
            if (line != null){
                applyVolume(line);
            }
        }

        synchronized void pause() {
            paused = true;
            if(line != null){
                line.stop();
            }
        }

        synchronized  void resume(){
            paused = false;
            if( line!= null){
                line.start();
            }
            // Wakes up the thread if it's waiting
            notifyAll();
        }

        // Handles task cancellation
        void cancel(){
            cancelled = true;
            // Close the line
            synchronized (this){
                // Wakes up the thread if it's waiting
                notifyAll();
                SourceDataLine l = line;
                if(l != null){
                    l.flush();
                    l.close();
                }
            }
        }

    }

    // Skips to the given miliseconds in the stream
    private void skipTo(AudioInputStream decodedStream, AudioFormat pcm, long startMicroSeconds) throws IOException{
        // Check if start pos is valid
        if(startMicroSeconds <= 0) {
            return;
        }

        // get the number of frames that needs to be skipped
        long frames = (long)(startMicroSeconds / 1_000_000.0 * pcm.getFrameRate());
        // Get the corresponding byte nr
        long bytesToSkip = frames *pcm.getFrameSize();

        // Check if the correct amount of bytes was skipped, might need to be redone
        long skipped = decodedStream.skip(bytesToSkip);
        if(skipped != bytesToSkip){
            System.err.println("Didn't skip enough");
        }
    }

    private void applyVolume(SourceDataLine dataLine) {
        if(!dataLine.isOpen())
            return;
        FloatControl gain = (FloatControl) dataLine.getControl(FloatControl.Type.MASTER_GAIN);

        double db;
        // If the volume is almost 0 (due to how floats are stored) set it to the min value
        if (volume <= 0.0001) {
            db = gain.getMinimum();
        } else {
            // Since decibels rise logarithmically we need to calculate it like this
             db = 20.0 * Math.log10(volume);
        }
        gain.setValue((float) Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
    }

    // Notifies the listener that the line has been opened
    private void notifyStarted(){
        for(PlayerListener listener : listeners) {
            listener.onTrackStarted();
        }
    }

    // Notifies the listener that the stream ended
    private void notifyFinished(){
        for(PlayerListener listener : listeners) {
            listener.onTrackFinished();
        }
    }

    private void notifyError(String error){
        for(PlayerListener  listener : listeners) {
            listener.onError(error);
        }
    }

    // Public methods
    public synchronized void play(InputStream source, long startMicroSeconds){
        // If there is a task running currently cancel it
        if(currentTask != null){
            currentTask.cancel();
        }
        // Create a new task using a new thread
        PlaybackTask task = new PlaybackTask(source,startMicroSeconds);
        Thread thread = new Thread(task, "playback");
        thread.setDaemon(true);
        task.thread = thread;
        currentTask = task;
        thread.start();
    }

    public void pause() {
        if(currentTask != null){
            currentTask.pause();
        }
    }
    public void resume() {
        if(currentTask != null){
            currentTask.resume();
        }
    }

    public void stop() {
        if(currentTask != null){
            currentTask.cancel();
        }
    }

    public void setVolume(double newVolume) {
        volume = Math.clamp(newVolume, 0.0, 1.0);
        if(currentTask != null){
            currentTask.updateVolume();
        }
    }

    public long getPositionMicroSeconds() {

        if (currentTask == null) {
            return 0;
        }
        SourceDataLine l = currentTask.line;
        if (l == null || currentTask.finished || currentTask.cancelled) {
            return 0;
        }
        // The position is the start plush the elapsed microseconds
        return currentTask.startMicroSeconds + l.getMicrosecondPosition();
    }

    public PlayerState getState() {
        if(currentTask != null){
            return  currentTask.getState();
        }
        return null;
    }

    public void addListener(PlayerListener l){
        listeners.add(l);
    }
}
