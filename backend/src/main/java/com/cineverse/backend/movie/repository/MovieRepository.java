
package com.cineverse.backend.movie.repository;

import com.cineverse.backend.movie.entity.Movie;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MovieRepository extends JpaRepository<Movie, UUID> {

    List<Movie> findAllByStatus(String status);

    List<Movie> findAllByTitleContainingIgnoreCase(String title);

    boolean existsByTitleIgnoreCase(String title);
}
