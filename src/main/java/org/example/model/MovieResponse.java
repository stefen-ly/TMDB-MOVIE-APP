package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MovieResponse {
    private int page;
    @JsonProperty("results")
    private List<Movie> results;
    private int totalPages;
}