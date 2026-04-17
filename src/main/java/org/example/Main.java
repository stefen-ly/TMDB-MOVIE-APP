package org.example;

import org.example.service.MovieService;
import org.example.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {

        MovieService service = new MovieService();

        ConsoleUI ui = new ConsoleUI(service);
        ui.start();
    }
}