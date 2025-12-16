package task2;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        MovieApp app = new MovieApp();
        Path path = Path.of("src/task2/data/movies.json");

        app.run(path);
    }
}
