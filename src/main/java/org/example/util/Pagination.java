package org.example.util;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Pagination {

    private int currentPage = 1;
    private int totalPages = 1;

    public void next() {
        if (currentPage < totalPages) currentPage++;
        else System.out.println("Already last page");
    }

    public void prev() {
        if (currentPage > 1) currentPage--;
        else System.out.println("Already first page");
    }

    public void goToPage(int page) {
        if (page >= 1 && page <= totalPages) {
            currentPage = page;
        } else {
            System.out.println("Invalid page range");
        }
    }
}