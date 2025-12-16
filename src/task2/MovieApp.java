package task2;

import task1.models.Movie;
import task1.models.MovieLibrary;
import task1.utils.FileUtil;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class MovieApp {

    private Scanner scanner = new Scanner(System.in);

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

                default:
                    print("Неизвестная команда. Повторите.");
                    break;
            }
        }
    }

    private void printMainMenu() {
        print("\n=== Меню ===");
        print("1 - Показать все фильмы");
        print("2 - Поиск по названию (полное/частичное)");
        print("3 - Сортировка");
        print("0 - Выход");
        print("Введите команду: ");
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
        print("");
        print("=== Коллекция фильмов ===");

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
        String userInput = scanner.nextLine();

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
            String value = scanner.nextLine();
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
}
