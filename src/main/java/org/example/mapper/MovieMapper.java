package org.example.mapper;

import org.example.dto.MovieDto;
import org.example.dto.MovieResponseDto;
import org.example.model.Movie;
import org.example.model.MovieResponse;

import java.util.List;

public class MovieMapper {

    public static Movie toModel(MovieDto dto) {
        Movie movie = new Movie();

        movie.setId(dto.getId());
        movie.setTitle(dto.getDisplayTitle());
        movie.setOverview(dto.getOverview());
        movie.setReleaseDate(dto.getReleaseDate());
        movie.setVoteAverage(dto.getVoteAverage());

        return movie;
    }

    public static MovieResponse toModel(MovieResponseDto dto) {

        MovieResponse res = new MovieResponse();

        if (dto == null) {
            res.setResults(List.of());
            return res;
        }

        res.setPage(dto.getPage());
        res.setTotalPages(dto.getTotalPages());

        List<Movie> movies = (dto.getResults() == null)
                ? List.of()
                : dto.getResults()
                  .stream()
                  .map(MovieMapper::toModel)
                  .toList();

        res.setResults(movies);

        return res;
    }
}