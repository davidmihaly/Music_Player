package controller;

import audio.AudioPlayer;
import models.Track;
import source.LocalMusicSource;
import source.MusicSource;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static java.lang.Thread.sleep;

public class ControllerTest {

    private static void play(int index) throws InterruptedException {
        controller.playTrack(index);
        Optional<Track> track = controller.getCurrentTrack();
        System.out.println("Playing song with index " + Integer.toString(index) + ": " + track.toString());

    }

    private static void pause() throws InterruptedException {
        controller.pause();
        System.out.println("Pause");
    }

    private static void next() throws InterruptedException {
        controller.next();
        Optional<Track> track = controller.getCurrentTrack();
        System.out.println("Playing song: " + track.toString());
        sleep(5000);
    }

    private static void prev() throws InterruptedException{
        controller.previous();
        Optional<Track> track = controller.getCurrentTrack();
        System.out.println("Playing song: " + track.toString());
        sleep(5000);
    }

    private static void seek(long ms) throws InterruptedException {
        controller.seek(ms);
        Optional<Track> track = controller.getCurrentTrack();
        System.out.println("Seeking to "+ Long.toString(ms) + "In : "+ track.toString());

    }

    private static MusicSource source;
    static ExecutorService executorService;
    static AudioPlayer player;
    static PlayerController controller;
    public static void main() throws InterruptedException, IOException {
         source = new LocalMusicSource(Path.of("test"));
         executorService = Executors.newSingleThreadExecutor();
         player = new AudioPlayer();

         controller = new PlayerController(player,executorService);
         controller.setMusicSource(source);

        play(0);
        sleep(10000);
        next();
        sleep(2000000);

    }


}
