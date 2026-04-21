package com.elearning.repository;

import com.elearning.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * RoleRepository - Spring Data JPA repository for Role entity.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // Find a role by its name (e.g., "ROLE_STUDENT")
    Optional<Role> findByName(String name);
}
