package services;

import exceptions.MovieDataException;
import models.ActorRole;
import models.Movie;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleMenu {
    private Scanner scanner;
    private MovieFileReader fileReader;
    private MovieCatalogService catalogService;

    public ConsoleMenu() {
        this.scanner = new Scanner(System.in);
        this.fileReader = new MovieFileReader();
    }

    public void start() {
        loadCatalog();
        while (true) {
            printMainMenu();
            String choice = scanner.nextLine().strip();
            switch (choice) {
                case "1":
                    printMovies(catalogService.getAllMovies());
                    break;
                case "2":
                    handleSearchByName();
                    break;
                case "3":
                    handleSort(catalogService.getAllMovies());
                    break;
                case "4":
                    handleSearchByActor();
                    break;
                case "5":
                    handleSearchByDirector();
                    break;
                case "6":
                    handleSearchByYear();
                    break;
                case "7":
                    handleActorRoles();
                    break;
                case "8":
                    handleUniqueActors();
                    break;
                case "9":
                    loadCatalog();
                    break;
                case "0":
                    System.out.println("работа программы завершена");
                    scanner.close();
                    return;
                default:
                    System.out.println("неизвестная команда, выберите пункт из меню");
                    break;
            }
        }
    }

    private void loadCatalog() {
        while (true) {
            System.out.print("введите путь к файлу с фильмами (нажмите enter для movies.json): ");
            String path = scanner.nextLine().strip();
            if (path.isEmpty()) {
                path = "movies.json";
            }
            try {
                List<Movie> loaded = fileReader.readMovies(path);
                catalogService = new MovieCatalogService(loaded);
                System.out.println("загружено фильмов: " + loaded.size());
                return;
            } catch (MovieDataException ex) {
                System.out.println("ошибка загрузки: " + ex.getMessage());
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("--- каталог фильмов ---");
        System.out.println("1. вывести все фильмы");
        System.out.println("2. поиск фильма по названию");
        System.out.println("3. сортировать основную коллекцию фильмов");
        System.out.println("4. поиск фильмов по имени актера");
        System.out.println("5. поиск фильмов по имени режиссера");
        System.out.println("6. поиск фильмов по году выпуска");
        System.out.println("7. поиск фильмов и ролей актера");
        System.out.println("8. список всех уникальных актеров и их ролей");
        System.out.println("9. загрузить другой json файл");
        System.out.println("0. выход");
        System.out.print("выберите действие: ");
    }

    private void handleSearchByName() {
        String query = askNonEmptyString("введите название или часть названия фильма: ");
        List<Movie> found = catalogService.searchByName(query);
        printMovies(found);
        askToSortSelection(found);
    }

    private void handleSearchByActor() {
        String query = askNonEmptyString("введите имя актера: ");
        List<Movie> found = catalogService.searchByActor(query);
        printMovies(found);
        askToSortSelection(found);
    }

    private void handleSearchByDirector() {
        String query = askNonEmptyString("введите имя режиссера: ");
        List<Movie> found = catalogService.searchByDirector(query);
        printMovies(found);
        askToSortSelection(found);
    }

    private void handleSearchByYear() {
        int year = askValidYear();
        List<Movie> found = catalogService.searchByYear(year);
        printMovies(found);
        askToSortSelection(found);
    }

    private void handleActorRoles() {
        String query = askNonEmptyString("введите имя актера: ");
        Map<Movie, String> rolesMap = catalogService.findMoviesAndRolesByActor(query);
        if (rolesMap.isEmpty()) {
            System.out.println("совпадений не найдено");
            return;
        }
        for (Map.Entry<Movie, String> entry : rolesMap.entrySet()) {
            Movie movie = entry.getKey();
            System.out.println(String.format("фильм: %s (%d) | роль: %s",
                    movie.getName(), movie.getYear(), entry.getValue()));
        }
    }

    private void handleUniqueActors() {
        List<ActorRole> actors = catalogService.getUniqueSortedActors();
        if (actors.isEmpty()) {
            System.out.println("список актеров пуст");
            return;
        }
        for (ActorRole actorRole : actors) {
            System.out.println(actorRole);
        }
    }

    private void askToSortSelection(List<Movie> selection) {
        if (selection.size() <= 1) {
            return;
        }
        System.out.print("отсортировать полученную выборку? (yes/no): ");
        String answer = scanner.nextLine().strip();
        if (answer.equalsIgnoreCase("yes")) {
            handleSort(selection);
        }
    }

    private void handleSort(List<Movie> targetList) {
        if (targetList.isEmpty()) {
            System.out.println("список пуст, сортировка невозможна");
            return;
        }
        System.out.println("выберите поле сортировки:");
        System.out.println("1. по году выпуска");
        System.out.println("2. по названию");
        System.out.println("3. по режиссеру");
        System.out.print("ваш выбор: ");
        String fieldChoice = scanner.nextLine().strip();

        if (!fieldChoice.equals("1") && !fieldChoice.equals("2") && !fieldChoice.equals("3")) {
            System.out.println("неверный выбор поля сортировки");
            return;
        }

        System.out.println("выберите порядок:");
        System.out.println("1. по возрастанию");
        System.out.println("2. по убыванию");
        System.out.print("ваш выбор: ");
        String orderChoice = scanner.nextLine().strip();

        if (!orderChoice.equals("1") && !orderChoice.equals("2")) {
            System.out.println("неверный выбор порядка сортировки");
            return;
        }

        boolean ascending = orderChoice.equals("1");
        List<Movie> sorted;
        switch (fieldChoice) {
            case "1":
                sorted = catalogService.sortByYear(targetList, ascending);
                break;
            case "2":
                sorted = catalogService.sortByName(targetList, ascending);
                break;
            default:
                sorted = catalogService.sortByDirector(targetList, ascending);
                break;
        }
        printMovies(sorted);
    }

    private void printMovies(List<Movie> list) {
        if (list.isEmpty()) {
            System.out.println("фильмы не найдены");
            return;
        }
        for (int i = 0; i < list.size(); ++i) {
            System.out.println(String.format("%d. %s", i + 1, list.get(i)));
        }
    }

    private String askNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().strip();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("ошибка ввода: поле не должно быть пустым");
        }
    }

    private int askValidYear() {
        while (true) {
            System.out.print("введите год выпуска фильма: ");
            String input = scanner.nextLine().strip();
            try {
                int year = Integer.parseInt(input);
                if (year > 0) {
                    return year;
                }
                System.out.println("ошибка ввода: год должен быть положительным числом");
            } catch (NumberFormatException ex) {
                System.out.println("ошибка ввода: введите корректное целое число");
            }
        }
    }
}

