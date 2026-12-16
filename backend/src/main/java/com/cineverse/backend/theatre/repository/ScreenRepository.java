
package com.cineverse.backend.theatre.repository;

import com.cineverse.backend.theatre.entity.Screen;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, UUID> {

    List<Screen> findAllByTheatreId(UUID theatreId);

    List<Screen> findAllByTheatreIdAndStatus(
            UUID theatreId,
            String status);

    Optional<Screen> findByScreenIdAndTheatreId(
            UUID screenId,
            UUID theatreId);

    boolean existsByTheatreIdAndName(
            UUID theatreId,
            String name);

    boolean existsByTheatreIdAndNameAndScreenIdNot(
            UUID theatreId,
            String name,
            UUID screenId);
}
