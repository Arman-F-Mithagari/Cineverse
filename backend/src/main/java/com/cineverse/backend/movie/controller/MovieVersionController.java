
package com.cineverse.backend.movie.controller;

import com.cineverse.backend.movie.dto.CreateMovieVersionRequest;
import com.cineverse.backend.movie.dto.MovieVersionResponse;
import com.cineverse.backend.movie.entity.MovieVersion;
import com.cineverse.backend.movie.service.MovieVersionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/movies/{movieId}/versions")
public class MovieVersionController {

    private final MovieVersionService movieVersionService;

    public MovieVersionController(
            MovieVersionService movieVersionService) {

        this.movieVersionService = movieVersionService;
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<MovieVersionResponse> createMovieVersion(
            @PathVariable UUID movieId,
            @Valid @RequestBody CreateMovieVersionRequest request) {

        MovieVersion movieVersion =
                movieVersionService.createMovieVersion(movieId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MovieVersionResponse(movieVersion));
    }

    @GetMapping
    public ResponseEntity<List<MovieVersionResponse>> getVersionsByMovie(
            @PathVariable UUID movieId) {

        List<MovieVersionResponse> versions =
                movieVersionService.getVersionsByMovie(movieId)
                        .stream()
                        .map(MovieVersionResponse::new)
                        .toList();

        return ResponseEntity.ok(versions);
    }
}

