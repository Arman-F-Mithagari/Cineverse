
package com.cineverse.backend.movie.service;

import com.cineverse.backend.movie.dto.CreateMovieVersionRequest;
import com.cineverse.backend.movie.entity.Movie;
import com.cineverse.backend.movie.entity.MovieVersion;
import com.cineverse.backend.movie.repository.MovieRepository;
import com.cineverse.backend.movie.repository.MovieVersionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MovieVersionService {

    private final MovieRepository movieRepository;
    private final MovieVersionRepository movieVersionRepository;

    public MovieVersionService(
            MovieRepository movieRepository,
            MovieVersionRepository movieVersionRepository) {

        this.movieRepository = movieRepository;
        this.movieVersionRepository = movieVersionRepository;
    }

    @Transactional
    public MovieVersion createMovieVersion(
            UUID movieId,
            CreateMovieVersionRequest request) {

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Movie not found"));

        if (!"ACTIVE".equals(movie.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot create a version for an inactive movie");
        }

        String language = request.getLanguage().trim();

        String format = request.getFormat() == null
                || request.getFormat().isBlank()
                ? "2D"
                : request.getFormat().trim().toUpperCase();

        String subtitleLanguage = request.getSubtitleLanguage();

        if (subtitleLanguage != null) {
            subtitleLanguage = subtitleLanguage.trim();

            if (subtitleLanguage.isEmpty()) {
                subtitleLanguage = null;
            }
        }

        if (movieVersionRepository
                .existsByMovieIdAndLanguageAndFormatAndSubtitleLanguage(
                        movieId,
                        language,
                        format,
                        subtitleLanguage)) {

            throw new IllegalArgumentException(
                    "This movie version already exists");
        }

        MovieVersion movieVersion = new MovieVersion(
                movieId,
                language,
                format,
                subtitleLanguage);

        return movieVersionRepository.save(movieVersion);
    }

    @Transactional(readOnly = true)
    public List<MovieVersion> getVersionsByMovie(UUID movieId) {

        if (!movieRepository.existsById(movieId)) {
            throw new IllegalArgumentException("Movie not found");
        }

        return movieVersionRepository.findAllByMovieId(movieId);
    }
}

