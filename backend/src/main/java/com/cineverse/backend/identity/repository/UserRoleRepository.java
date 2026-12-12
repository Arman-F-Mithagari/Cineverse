
package com.cineverse.backend.identity.repository;

import com.cineverse.backend.identity.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
    List<UserRole> findAllByUser_UserId(UUID userId);
}
