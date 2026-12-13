package source;

import models.Folder;
import models.Track;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface MusicSource {
    String getName();
    String getPath();
    List<Track> loadTracks() throws IOException;
    InputStream openAudio(Track track) throws IOException;
    List<Folder> getFolders() throws  IOException;
}
