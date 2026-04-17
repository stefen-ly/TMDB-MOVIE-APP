package org.example.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Movie {
    private int id;
    private String title;
    private String overview;
    private String releaseDate;
    private double voteAverage;
}