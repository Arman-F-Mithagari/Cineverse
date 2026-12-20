
package com.cineverse.backend.movie.controller;

import com.cineverse.backend.movie.dto.CreateMovieRequest;
import com.cineverse.backend.movie.dto.MovieResponse;
import com.cineverse.backend.movie.entity.Movie;
import com.cineverse.backend.movie.service.MovieService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<MovieResponse> createMovie(
            @Valid @RequestBody CreateMovieRequest request) {

        Movie movie = movieService.createMovie(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MovieResponse(movie));
    }

    @GetMapping
    public ResponseEntity<List<MovieResponse>> getActiveMovies() {

        List<MovieResponse> movies = movieService.getActiveMovies()
                .stream()
                .map(MovieResponse::new)
                .toList();

        return ResponseEntity.ok(movies);
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<MovieResponse> getMovieById(
            @PathVariable UUID movieId) {

        return ResponseEntity.ok(
                new MovieResponse(movieService.getMovieById(movieId)));
    }

    @GetMapping("/search")
    public ResponseEntity<List<MovieResponse>> searchMovies(
            @RequestParam String title) {

        List<MovieResponse> movies = movieService.searchMovies(title)
                .stream()
                .map(MovieResponse::new)
                .toList();

        return ResponseEntity.ok(movies);
    }
}

