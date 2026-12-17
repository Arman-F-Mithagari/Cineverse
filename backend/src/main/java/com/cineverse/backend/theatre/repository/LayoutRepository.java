
package com.cineverse.backend.theatre.repository;

import com.cineverse.backend.theatre.entity.Layout;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LayoutRepository extends JpaRepository<Layout, UUID> {

    List<Layout> findAllByScreenIdOrderByVersionDesc(UUID screenId);

    Optional<Layout> findByLayoutIdAndScreenId(UUID layoutId, UUID screenId);

    Optional<Layout> findByScreenIdAndIsActiveTrue(UUID screenId);

    Optional<Layout> findTopByScreenIdOrderByVersionDesc(UUID screenId);

    boolean existsByScreenIdAndVersion(UUID screenId, Integer version);
}
