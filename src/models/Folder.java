package models;

import java.nio.file.Path;

public class Folder implements ViewElement{



    private final String name;
    private final Path path;
    public Folder(Path path){
        this.path = path;

        // Get folder name
        String pathString = path.toString();
        name =  pathString.substring(pathString.lastIndexOf('\\') + 1,pathString.length());
    }

    public Path getPath() {
        return path;
    }

    public String getName() {
        return name;
    }
}
