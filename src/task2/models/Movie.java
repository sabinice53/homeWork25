package task2.models;

import java.util.List;

public class Movie implements Comparable<Movie> {

    public static final int SORT_BY_RELEASE_YEAR = 1;
    public static final int SORT_BY_TITLE = 2;
    public static final int SORT_BY_DIRECTOR_NAME = 3;

    private static int currentSortMode = SORT_BY_RELEASE_YEAR;

    public static void setSortMode(int sortMode) {
        currentSortMode = sortMode;
    }

    private String name;
    private int year;

    private String description;
    private Director director;
    private List<CastMember> cast;

    public String getTitle() {
        return name;
    }

    public int getReleaseYear() {
        return year;
    }

    public String getDescription() {
        return description;
    }

    public Director getDirector() {
        return director;
    }

    public List<CastMember> getCast() {
        return cast;
    }

    @Override
    public int compareTo(Movie otherMovie) {
        if (otherMovie == null) {
            return 1;
        }

        if (currentSortMode == SORT_BY_RELEASE_YEAR) {
            return compareInts(this.year, otherMovie.year);
        }

        if (currentSortMode == SORT_BY_TITLE) {
            String thisTitleLower = toLowerSafe(this.name);
            String otherTitleLower = toLowerSafe(otherMovie.name);
            return thisTitleLower.compareTo(otherTitleLower);
        }

        String thisDirectorLower = toLowerSafe(extractDirectorFullName(this));
        String otherDirectorLower = toLowerSafe(extractDirectorFullName(otherMovie));
        return thisDirectorLower.compareTo(otherDirectorLower);
    }

    private static int compareInts(int firstValue, int secondValue) {
        if (firstValue == secondValue) return 0;
        if (firstValue < secondValue) return -1;
        return 1;
    }

    private static String extractDirectorFullName(Movie movie) {
        if (movie == null) return "";
        if (movie.director == null) return "";
        if (movie.director.getFullName() == null) return "";
        return movie.director.getFullName();
    }

    private static String toLowerSafe(String text) {
        if (text == null) return "";
        return text.toLowerCase();
    }

    @Override
    public String toString() {
        String directorFullName = "-";
        if (director != null) {
            if (director.getFullName() != null) {
                directorFullName = director.getFullName();
            }
        }

        String movieDescription = "-";
        if (description != null) {
            movieDescription = description;
        }

        return String.format("%s (%d) | %s | Director: %s",
                name, year, movieDescription, directorFullName);
    }
}
