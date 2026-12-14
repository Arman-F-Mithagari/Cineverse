
package com.cineverse.backend.identity.repository;

import com.cineverse.backend.identity.entity.UserRole;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {

    List<UserRole> findAllByUser_UserId(UUID userId);

    boolean existsByUser_UserIdAndRole_NameAndChainId(
            UUID userId,
            String roleName,
            UUID chainId);

    boolean existsByUser_UserIdAndRole_NameAndTheatreId(
            UUID userId,
            String roleName,
            UUID theatreId);

    boolean existsByUser_UserIdAndRole_Name(
            UUID userId,
            String roleName);
}
