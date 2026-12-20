
package com.cineverse.backend.movie.service;

import com.cineverse.backend.movie.dto.CreateMovieRequest;
import com.cineverse.backend.movie.entity.Movie;
import com.cineverse.backend.movie.repository.MovieRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Transactional
    public Movie createMovie(CreateMovieRequest request) {

        if (movieRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new IllegalArgumentException(
                    "A movie with this title already exists");
        }

        Movie movie = new Movie(
                request.getTitle().trim(),
                request.getDescription(),
                request.getDurationMinutes(),
                request.getReleaseDate(),
                request.getCertification(),
                request.getPosterUrl(),
                request.getBackdropUrl());

        return movieRepository.save(movie);
    }

    @Transactional(readOnly = true)
    public Movie getMovieById(UUID movieId) {

        return movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Movie not found"));
    }

    @Transactional(readOnly = true)
    public List<Movie> getActiveMovies() {

        return movieRepository.findAllByStatus("ACTIVE");
    }

    @Transactional(readOnly = true)
    public List<Movie> searchMovies(String title) {

        if (title == null || title.isBlank()) {
            return getActiveMovies();
        }

        return movieRepository
                .findAllByTitleContainingIgnoreCase(title.trim())
                .stream()
                .filter(movie -> "ACTIVE".equals(movie.getStatus()))
                .toList();
    }
}

