package org.example.ui;

import org.example.model.Movie;
import org.example.model.MovieResponse;
import org.example.service.MovieService;
import org.example.util.Pagination;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private final MovieService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(MovieService service) {
        this.service = service;
    }

    private static void loading(){
        System.out.println("DATA LOADING...");
    }

    private static final String MENU = """
                    ╔══════════════════════════════════════╗
                    ║            TMDB MOVIE APP            ║
                    ╠══════════════════════════════════════╣
                    ║  1. Popular Movies                   ║
                    ║  2. Latest Movie                     ║
                    ║  3. Search Movie                     ║
                    ║  4. Recommendations                  ║
                    ║  5. Top Rated Movies                 ║
                    ║  0. Exit                             ║
                    ╚══════════════════════════════════════╝
                    """;

    public void start() {

        while (true) {

            System.out.print(MENU);
            System.out.print("Choose option: ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1" -> {
                    loading();
                    showPopular();
                }
                case "2" -> {
                    loading();
                    showLatest();
                }
                case "3" -> searchMovie();
                case "4" -> {
                    loading();
                    askRecommendation();
                }
                case "5" -> {
                    loading();
                    showTopRated();
                }
                case "0" -> {
                    System.out.println("Bye!");
                    return;
                }
                default -> System.out.println("Invalid option");
            }
        }
    }


    private void showPopular() {

        Pagination p = new Pagination();

        while (true) {

            MovieResponse res = service.getPopular(p.getCurrentPage());
            p.setTotalPages(res.getTotalPages());

            renderTable(res.getResults());

            if (!paginationMenu(p)) return;
        }
    }


    private void searchMovie() {

        System.out.print("Enter keyword: ");
        String keyword = scanner.nextLine();
        loading();

        Pagination p = new Pagination();

        while (true) {

            MovieResponse res = service.search(keyword, p.getCurrentPage());
            p.setTotalPages(res.getTotalPages());

            renderTable(res.getResults());

            if (!paginationMenu(p)) return;
        }
    }

    private void showTopRated() {

        Pagination p = new Pagination();

        while (true) {

            MovieResponse res = service.getTopRated(p.getCurrentPage());
            p.setTotalPages(res.getTotalPages());

            renderTable(res.getResults());

            if (!paginationMenu(p)) return;
        }
    }

    private void showLatest() {

        Movie m = service.getLatestMovie();

        Table table = new Table(4, BorderStyle.UNICODE_ROUND_BOX_WIDE);

        table.addCell("ID");
        table.addCell("TITLE");
        table.addCell("RATING");
        table.addCell("RELEASE");

        table.addCell(String.valueOf(m.getId()));
        table.addCell(m.getTitle());
        table.addCell(String.valueOf(m.getVoteAverage()));
        table.addCell(empty(m.getReleaseDate()));

        String latest = """
            ╭────────────────────────────╮
            │        LATEST MOVIE        │
            ╰────────────────────────────╯
            """;

        System.out.print(latest);
        System.out.println(table.render());
    }


    private void askRecommendation() {

        System.out.print("Enter Movie ID: ");
        int id = Integer.parseInt(scanner.nextLine());

        showRecommendations(id);
    }

    private void showRecommendations(int movieId) {

        Pagination p = new Pagination();

        while (true) {

            MovieResponse res = service.getRecommendations(movieId, p.getCurrentPage());
            p.setTotalPages(res.getTotalPages());
            String recommend = """
            ╭────────────────────────────╮
            │     RECOMMENDED MOVIES     │
            ╰────────────────────────────╯
            """;
            System.out.print(recommend);

            renderTable(res.getResults());

            if (!paginationMenu(p)) return;
        }
    }

    private void renderTable(List<Movie> movies) {

        Table table = new Table(6, BorderStyle.UNICODE_ROUND_BOX_WIDE);

        table.setColumnWidth(0, 8, 10);     // ID (FULL)
        table.setColumnWidth(1, 25, 30);    // TITLE
        table.setColumnWidth(2, 12, 12);    // RELEASE
        table.setColumnWidth(3, 8, 8);      // RATING
        table.setColumnWidth(4, 40, 50);    // OVERVIEW
        table.setColumnWidth(5, 40, 60);    // TRAILER

        table.addCell("ID");
        table.addCell("TITLE");
        table.addCell("RELEASE");
        table.addCell("RATE");
        table.addCell("OVERVIEW");
        table.addCell("TRAILER");

        for (Movie m : movies) {

            String trailer = safe(service.getTrailer(m.getId()));

            table.addCell(String.valueOf(m.getId())); // FULL ID
            table.addCell(truncate(m.getTitle(), 25));
            table.addCell(empty(m.getReleaseDate()));
            table.addCell(String.valueOf(m.getVoteAverage()));
            table.addCell(truncate(m.getOverview(), 40));
            table.addCell(truncate(trailer, 60));
        }

        System.out.println(table.render());
    }

    private void showDetailsById() {

        System.out.print("Enter Movie ID: ");

        String input = scanner.nextLine().trim();

        int id;

        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format");
            return;
        }

        try {
            Movie m = service.getDetails(id);

            if (m == null || m.getId() == 0) {
                System.out.println("Movie not found");
                return;
            }

            String trailer = service.getTrailer(id);

            Table table = new Table(2, BorderStyle.UNICODE_ROUND_BOX_WIDE);

            table.addCell("FIELD");
            table.addCell("VALUE");

            table.addCell("ID");
            table.addCell(String.valueOf(m.getId()));

            table.addCell("TITLE");
            table.addCell(m.getTitle());

            table.addCell("RELEASE");
            table.addCell(empty(m.getReleaseDate()));

            table.addCell("RATING");
            table.addCell(String.valueOf(m.getVoteAverage()));

            table.addCell("TRAILER");
            table.addCell(trailer);

            table.addCell("OVERVIEW");
            table.addCell(empty(m.getOverview()));

            String detail = """
            ╭────────────────────────────╮
            │           DETAILS          │
            ╰────────────────────────────╯
            """;

            System.out.print(detail);
            System.out.println(table.render());

            System.out.print("\nShow similar movies? (y/n): ");
            if (scanner.nextLine().equalsIgnoreCase("y")) {
                showSimilar(id);
            }

        } catch (Exception e) {
            System.out.println("Movie not found or API error");
        }
    }

    private boolean paginationMenu(Pagination p) {

        System.out.println("\nPage " + p.getCurrentPage() + " / " + p.getTotalPages());
        System.out.println("[n] Next | [p] Prev | [j] Jump | [d] Detail | [b] Back");
        System.out.print("Choose: ");

        String input = scanner.nextLine().trim().toLowerCase();

        switch (input) {

            case "n" -> p.next();
            case "p" -> p.prev();

            case "j" -> {
                try {
                    int page = Integer.parseInt(scanner.nextLine());
                    p.goToPage(page);
                } catch (Exception e) {
                    System.out.println("Invalid page number");
                }
            }

            case "d" -> showDetailsById();

            case "b" -> {
                return false;
            }

            default -> System.out.println("Invalid option");
        }

        return true;
    }

    private void showSimilar(int movieId) {

        Pagination p = new Pagination();

        while (true) {

            MovieResponse res = service.getSimilar(movieId, p.getCurrentPage());

            if (res == null || res.getResults() == null || res.getResults().isEmpty()) {
                System.out.println("⚠ No similar movies found.");
                return;
            }
            String similar = """
            ╭────────────────────────────╮
            │       SIMILAR MOVIES       │
            ╰────────────────────────────╯
            """;

            System.out.print(similar);

            renderTable(res.getResults());

            if (!paginationMenu(p)) return;
        }
    }

    private String truncate(String text, int max) {
        if (text == null || text.isEmpty()) return "-";
        return text.length() > max ? text.substring(0, max) + "..." : text;
    }

    private String empty(String text) {
        return (text == null || text.isEmpty()) ? "-" : text;
    }

    private String safe(String text) {
        return (text == null) ? "No trailer available" : text;
    }
}