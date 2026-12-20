
package com.cineverse.backend.movie.repository;

import com.cineverse.backend.movie.entity.MovieVersion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MovieVersionRepository
        extends JpaRepository<MovieVersion, UUID> {

    List<MovieVersion> findAllByMovieId(UUID movieId);

    Optional<MovieVersion> findByMovieVersionIdAndMovieId(
            UUID movieVersionId,
            UUID movieId);

    boolean existsByMovieIdAndLanguageAndFormatAndSubtitleLanguage(
            UUID movieId,
            String language,
            String format,
            String subtitleLanguage);
}
