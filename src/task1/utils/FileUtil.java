package task1.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import task1.models.MovieLibrary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileUtil {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path path;

    public FileUtil(Path path) {
        this.path = path;
    }

    public MovieLibrary readFile() {
        try {
            String str = Files.readString(path);
            return GSON.fromJson(str, MovieLibrary.class);
        } catch (IOException e) {
            throw new RuntimeException("Неизвестный тип файла: " + path, e);
        }
    }
}
