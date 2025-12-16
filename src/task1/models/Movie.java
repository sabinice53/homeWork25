package task1.models;

public class Movie implements Comparable<Movie> {

    public static final int SORT_BY_RELEASE_YEAR = 1;
    public static final int SORT_BY_TITLE = 2;
    public static final int SORT_BY_DIRECTOR_NAME = 3;

    private static int currentSortMode = SORT_BY_RELEASE_YEAR;

    public static void setSortMode(int sortMode) {
        currentSortMode = sortMode;
    }

    private String title;
    private int releaseYear;
    private String description;
    private Director director;

    public String getTitle() {
        return title;
    }


    @Override
    public int compareTo(Movie otherMovie) {
        if (otherMovie == null) {
            return 1;
        }

        if (currentSortMode == SORT_BY_RELEASE_YEAR) {
            return compareInts(this.releaseYear, otherMovie.releaseYear);
        }

        if (currentSortMode == SORT_BY_TITLE) {
            String thisTitleLower = toLowerSafe(this.title);
            String otherTitleLower = toLowerSafe(otherMovie.title);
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

        return String.format("%s (%d) | %s | Director: %s", title, releaseYear, movieDescription, directorFullName);
    }
}
