
package com.cineverse.backend.theatre.repository;

import com.cineverse.backend.theatre.entity.Theatre;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TheatreRepository extends JpaRepository<Theatre, UUID> {

    Optional<Theatre> findByTheatreIdAndChainId(
            UUID theatreId,
            UUID chainId
    );
}

