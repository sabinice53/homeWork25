package task2;

import task2.models.Movie;
import task2.models.MovieLibrary;
import task2.utils.FileUtil;

import java.nio.file.Path;
import java.util.*;

public class MovieApp {

    private Scanner consoleScanner = new Scanner(System.in);

    private Map<String, List<Movie>> actorToMovies = new HashMap<String, List<Movie>>();
    private Map<String, List<Movie>> directorToMovies = new HashMap<String, List<Movie>>();
    private Map<Integer, List<Movie>> yearToMovies = new HashMap<Integer, List<Movie>>();

    private Map<String, Map<String, String>> actorToMovieToRole = new HashMap<String, Map<String, String>>();
    private Map<String, Set<String>> actorsToRolesSortedCache;

    public void print(String message) {
        System.out.println(message);
    }

    public void run(Path jsonFilePath) {
        FileUtil fileUtil = new FileUtil(jsonFilePath);
        MovieLibrary movieLibrary = fileUtil.readFile();

        if (movieLibrary == null || movieLibrary.getMovies() == null) {
            print("Коллекция не загрузилась.");
            return;
        }

        List<Movie> movieList = movieLibrary.getMovies();
        print("Фильмов загружено: " + movieList.size());

        buildIndexes(movieList);

        while (true) {
            printMainMenu();
            int userCommand = readIntFromConsole();

            switch (userCommand) {
                case 0:
                    print("Выход.");
                    return;
                case 1:
                    printMovieCollection(movieList);
                    break;
                case 2:
                    searchMoviesByTitle(movieList);
                    break;
                case 3:
                    showSortMenu(movieList);
                    break;
                case 4:
                    searchMoviesByActor();
                    break;
                case 5:
                    searchMoviesByDirector();
                    break;
                case 6:
                    searchMoviesByYear();
                    break;
                case 7:
                    printMoviesAndRolesByActor();
                    break;
                case 8:
                    printAllActorsWithRoles();
                    break;
                default:
                    print("Неизвестная команда. Повторите.");
                    break;
            }
        }
    }

    private void printMainMenu() {
        print("\n=== Меню ===\n" +
                "1 - Показать все фильмы\n" +
                "2 - Поиск по названию (полное/частичное)\n" +
                "3 - Сортировка\n" +
                "4 - Найти фильмы по актёру\n" +
                "5 - Найти фильмы по режиссёру\n" +
                "6 - Найти фильмы по году выпуска\n" +
                "7 - Показать фильмы и роли актёра\n" +
                "8 - Показать всех актёров и их роли\n" +
                "0 - Выход\n" +
                "Введите команду: ");
    }

    private void showSortMenu(List<Movie> movieList) {
        print("\n=== Сортировка ===\n" +
                "1 - По году (возр.)\n" +
                "2 - По году (убыв.)\n" +
                "3 - По названию (возр.)\n" +
                "4 - По названию (убыв.)\n" +
                "5 - По режиссеру (возр.)\n" +
                "6 - По режиссеру (убыв.)\n" +
                "0 - Назад\n" +
                "Введите команду: ");

        int sortCommand = readIntFromConsole();
        if (sortCommand == 0) return;

        List<Movie> moviesForSorting = new ArrayList<Movie>(movieList);

        switch (sortCommand) {
            case 1:
                Movie.setSortMode(Movie.SORT_BY_RELEASE_YEAR);
                Collections.sort(moviesForSorting);
                break;

            case 2:
                Movie.setSortMode(Movie.SORT_BY_RELEASE_YEAR);
                Collections.sort(moviesForSorting);
                Collections.reverse(moviesForSorting);
                break;

            case 3:
                Movie.setSortMode(Movie.SORT_BY_TITLE);
                Collections.sort(moviesForSorting);
                break;

            case 4:
                Movie.setSortMode(Movie.SORT_BY_TITLE);
                Collections.sort(moviesForSorting);
                Collections.reverse(moviesForSorting);
                break;

            case 5:
                Movie.setSortMode(Movie.SORT_BY_DIRECTOR_NAME);
                Collections.sort(moviesForSorting);
                break;

            case 6:
                Movie.setSortMode(Movie.SORT_BY_DIRECTOR_NAME);
                Collections.sort(moviesForSorting);
                Collections.reverse(moviesForSorting);
                break;

            default:
                print("Неизвестная команда сортировки.");
                return;
        }

        printMovieCollection(moviesForSorting);
    }

    private void printMovieCollection(List<Movie> moviesToPrint) {
        print("\n=== Коллекция фильмов ===");

        if (moviesToPrint.isEmpty()) {
            print("Список пуст.");
            return;
        }

        for (int index = 0; index < moviesToPrint.size(); index++) {
            print((index + 1) + ") " + moviesToPrint.get(index));
        }
    }

    private void searchMoviesByTitle(List<Movie> movieList) {
        print("Введите строку для поиска по названию: ");
        String userInput = consoleScanner.nextLine();

        if (userInput == null) {
            print("Пустой ввод.");
            return;
        }

        String searchText = userInput.strip();
        if (searchText.length() == 0) {
            print("Пустой ввод.");
            return;
        }

        String searchTextLower = searchText.toLowerCase();
        List<Movie> foundMovies = new ArrayList<Movie>();

        for (int index = 0; index < movieList.size(); index++) {
            Movie currentMovie = movieList.get(index);

            String movieTitle = currentMovie.getTitle();
            if (movieTitle == null) continue;

            String movieTitleLower = movieTitle.toLowerCase();
            if (movieTitleLower.equals(searchTextLower) || movieTitleLower.contains(searchTextLower)) {
                foundMovies.add(currentMovie);
            }
        }

        if (foundMovies.isEmpty()) {
            print("Ничего не найдено по запросу: " + searchText);
        } else {
            print("Найдено: " + foundMovies.size());
            printMovieCollection(foundMovies);
        }
    }

    private int readIntFromConsole() {
        while (true) {
            String value = consoleScanner.nextLine();
            if (value == null) {
                print("Введите число.");
                continue;
            }

            String trimmed = value.strip();
            if (trimmed.length() == 0) {
                print("Введите число.");
                continue;
            }

            try {
                return Integer.parseInt(trimmed);
            } catch (NumberFormatException e) {
                print("Нужно ввести целое число. Повторите:");
            }
        }
    }

    private void buildIndexes(List<Movie> movieList) {
        clearIndexes();

        for (int i = 0; i < movieList.size(); i++) {
            Movie movie = movieList.get(i);

            indexMovieByYear(movie);
            indexMovieByDirector(movie);
            indexMovieByCast(movie);
        }

        actorsToRolesSortedCache = null;
    }

    private void clearIndexes() {
        actorToMovies.clear();
        directorToMovies.clear();
        yearToMovies.clear();
        actorToMovieToRole.clear();
    }

    private void indexMovieByYear(Movie movie) {
        int yearKey = movie.getReleaseYear();

        if (!yearToMovies.containsKey(yearKey)) {
            yearToMovies.put(yearKey, new ArrayList<Movie>());
        }

        yearToMovies.get(yearKey).add(movie);
    }

    private void indexMovieByDirector(Movie movie) {
        if (movie.getDirector() == null) return;
        if (movie.getDirector().getFullName() == null) return;

        String directorKey = movie.getDirector().getFullName().strip().toLowerCase();
        if (directorKey.length() == 0) return;

        if (!directorToMovies.containsKey(directorKey)) {
            directorToMovies.put(directorKey, new ArrayList<Movie>());
        }

        directorToMovies.get(directorKey).add(movie);
    }

    private void indexMovieByCast(Movie movie) {
        List<task2.models.CastMember> castMembers = movie.getCast();
        if (castMembers == null) return;

        for (int i = 0; i < castMembers.size(); i++) {
            task2.models.CastMember castMember = castMembers.get(i);
            indexActorAndRole(movie, castMember);
        }
    }

    private void indexActorAndRole(Movie movie, task2.models.CastMember castMember) {
        if (castMember.getFullName() == null) return;

        String actorKey = castMember.getFullName().strip().toLowerCase();
        if (actorKey.length() == 0) return;

        if (!actorToMovies.containsKey(actorKey)) {
            actorToMovies.put(actorKey, new ArrayList<Movie>());
        }
        actorToMovies.get(actorKey).add(movie);

        String roleValue = "-";
        if (castMember.getRole() != null && castMember.getRole().strip().length() > 0) {
            roleValue = castMember.getRole().strip();
        }

        if (!actorToMovieToRole.containsKey(actorKey)) {
            actorToMovieToRole.put(actorKey, new HashMap<String, String>());
        }

        actorToMovieToRole.get(actorKey).put(movie.getTitle(), roleValue);
    }

    private void searchMoviesByActor() {
        print("Введите имя актёра: ");
        String input = consoleScanner.nextLine();
        if (input == null) return;

        String actorKey = input.strip().toLowerCase();
        if (actorKey.length() == 0) return;

        List<Movie> foundMovies = actorToMovies.get(actorKey);
        if (foundMovies == null || foundMovies.isEmpty()) {
            print("Ничего не найдено по актёру: " + input.strip());
            return;
        }

        print("Найдено: " + foundMovies.size());
        printMovieCollection(foundMovies);
    }

    private void searchMoviesByDirector() {
        print("Введите имя режиссёра: ");
        String input = consoleScanner.nextLine();
        if (input == null) return;

        String directorKey = input.strip().toLowerCase();
        if (directorKey.length() == 0) return;

        List<Movie> foundMovies = directorToMovies.get(directorKey);
        if (foundMovies == null || foundMovies.isEmpty()) {
            print("Ничего не найдено по режиссёру: " + input.strip());
            return;
        }

        print("Найдено: " + foundMovies.size());
        printMovieCollection(foundMovies);
    }

    private void searchMoviesByYear() {
        print("Введите год выпуска фильма: ");
        int yearKey = readIntFromConsole();

        List<Movie> foundMovies = yearToMovies.get(yearKey);
        if (foundMovies == null || foundMovies.isEmpty()) {
            print("Ничего не найдено за год: " + yearKey);
            return;
        }

        print("Найдено: " + foundMovies.size());
        printMovieCollection(foundMovies);
    }

    private void printMoviesAndRolesByActor() {
        print("Введите имя актёра: ");
        String input = consoleScanner.nextLine();
        if (input == null) return;

        String actorKey = input.strip().toLowerCase();
        if (actorKey.length() == 0) return;

        Map<String, String> movieToRole = actorToMovieToRole.get(actorKey);
        if (movieToRole == null || movieToRole.isEmpty()) {
            print("Ничего не найдено по актёру: " + input.strip());
            return;
        }

        List<String> movieTitles = new ArrayList<String>(movieToRole.keySet());
        Collections.sort(movieTitles);

        print("=== Фильмы и роли ===");
        for (int i = 0; i < movieTitles.size(); i++) {
            String movieTitle = movieTitles.get(i);
            String role = movieToRole.get(movieTitle);
            print((i + 1) + ") " + movieTitle + " | " + role);
        }
    }

    private void printAllActorsWithRoles() {
        if (actorsToRolesSortedCache == null) {
            actorsToRolesSortedCache = new TreeMap<String, Set<String>>();

            for (Map.Entry<String, Map<String, String>> entry : actorToMovieToRole.entrySet()) {
                String actorKey = entry.getKey();
                Map<String, String> movieToRole = entry.getValue();

                if (!actorsToRolesSortedCache.containsKey(actorKey)) {
                    actorsToRolesSortedCache.put(actorKey, new HashSet<String>());
                }

                Set<String> rolesSet = actorsToRolesSortedCache.get(actorKey);
                for (String role : movieToRole.values()) {
                    if (role != null && role.length() > 0) {
                        rolesSet.add(role);
                    }
                }
            }
        }

        if (actorsToRolesSortedCache.isEmpty()) {
            print("Список актёров пуст.");
            return;
        }

        print("=== Все актёры и их роли ===");

        int index = 1;
        for (Map.Entry<String, Set<String>> entry : actorsToRolesSortedCache.entrySet()) {
            String actorKey = entry.getKey();
            Set<String> rolesSet = entry.getValue();

            List<String> roles = new ArrayList<String>(rolesSet);
            Collections.sort(roles);

            print(index + ") " + actorKey);

            for (int r = 0; r < roles.size(); r++) {
                print("   - " + roles.get(r));
            }

            index++;
        }
    }
}
