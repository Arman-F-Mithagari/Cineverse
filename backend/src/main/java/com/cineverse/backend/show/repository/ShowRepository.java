
package com.cineverse.backend.show.repository;

import com.cineverse.backend.show.entity.Show;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ShowRepository extends JpaRepository<Show, UUID> {

    List<Show> findAllByScreenId(UUID screenId);

    List<Show> findAllByMovieVersionId(UUID movieVersionId);

    List<Show> findAllByStatus(String status);

    List<Show> findAllByScreenIdAndStartAtBetween(
            UUID screenId,
            Instant start,
            Instant end);

    boolean existsByScreenIdAndStartAtLessThanAndEndAtGreaterThanAndStatusNot(
        UUID screenId,
        Instant endAt,
        Instant startAt,
        String excludedStatus);
}

