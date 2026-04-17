package org.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.client.TmdbClient;
import org.example.config.ApiConfig;
import org.example.dto.MovieDto;
import org.example.dto.MovieResponseDto;
import org.example.dto.VideoResponseDto;
import org.example.mapper.MovieMapper;
import org.example.model.Movie;
import org.example.model.MovieResponse;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MovieService {

    private final TmdbClient client = new TmdbClient();

    private final ObjectMapper mapper = new ObjectMapper()
            .findAndRegisterModules();

    private String buildUrl(String path) {
        return ApiConfig.BASE_URL + path + "?api_key=" + ApiConfig.API_KEY;
    }

    public MovieResponse getPopular(int page) {
        try {
            String url = buildUrl("/movie/popular") + "&page=" + page;

            String json = client.get(url);

            MovieResponseDto dto =
                    mapper.readValue(json, MovieResponseDto.class);

            return MovieMapper.toModel(dto);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load popular movies", e);
        }
    }

    public MovieResponse search(String query, int page) {
        try {
            String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);

            String url = buildUrl("/search/movie")
                    + "&query=" + encoded
                    + "&page=" + page;

            String json = client.get(url);

            MovieResponseDto dto =
                    mapper.readValue(json, MovieResponseDto.class);

            return MovieMapper.toModel(dto);

        } catch (Exception e) {
            throw new RuntimeException("Failed to search movies", e);
        }
    }

    public Movie getDetails(int id) {
        try {
            String url = buildUrl("/movie/" + id);

            String json = client.get(url);

            MovieDto dto =
                    mapper.readValue(json, MovieDto.class);

            return MovieMapper.toModel(dto);

        } catch (Exception e) {
            throw new RuntimeException("Failed to get movie details", e);
        }
    }

    public Movie getLatestMovie() {
        try {
            String url = ApiConfig.BASE_URL +
                    "/movie/latest?api_key=" +
                    ApiConfig.API_KEY;

            MovieDto dto = mapper.readValue(client.get(url), MovieDto.class);

            return MovieMapper.toModel(dto);

        } catch (Exception e) {
            throw new RuntimeException("Failed to get latest movie", e);
        }
    }

    public MovieResponse getRecommendations(int movieId, int page) {
        try {
            String url = ApiConfig.BASE_URL +
                    "/movie/" + movieId +
                    "/recommendations?api_key=" + ApiConfig.API_KEY +
                    "&page=" + page;

            MovieResponseDto dto =
                    mapper.readValue(client.get(url), MovieResponseDto.class);

            return MovieMapper.toModel(dto);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load recommendations", e);
        }
    }

    public String getTrailer(int movieId) {
        try {
            String url = ApiConfig.BASE_URL +
                    "/movie/" + movieId +
                    "/videos?api_key=" + ApiConfig.API_KEY;

            VideoResponseDto dto =
                    mapper.readValue(client.get(url), VideoResponseDto.class);

            if (dto == null || dto.getResults() == null || dto.getResults().isEmpty()) {
                return "No trailer available";
            }

            return dto.getResults()
                    .stream()
                    .filter(v -> v.getType().equalsIgnoreCase("Trailer"))
                    .map(v -> "https://www.youtube.com/watch?v=" + v.getKey())
                    .findFirst()
                    .orElse("No trailer available");

        } catch (Exception e) {
            return "Trailer not found";
        }
    }



    public MovieResponse getSimilar(int movieId, int page) {

        try {
            String url = ApiConfig.BASE_URL +
                    "/movie/" + movieId +
                    "/similar?api_key=" + ApiConfig.API_KEY +
                    "&page=" + page;

            String json = client.get(url);

            MovieResponseDto dto =
                    mapper.readValue(json, MovieResponseDto.class);

            return MovieMapper.toModel(dto);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load similar movies", e);
        }
    }

    public MovieResponse getTopRated(int page) {
        try {
            String url = ApiConfig.BASE_URL +
                    "/movie/top_rated?api_key=" +
                    ApiConfig.API_KEY +
                    "&page=" + page;

            MovieResponseDto dto =
                    mapper.readValue(client.get(url), MovieResponseDto.class);

            return MovieMapper.toModel(dto);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load top rated movies", e);
        }
    }
}