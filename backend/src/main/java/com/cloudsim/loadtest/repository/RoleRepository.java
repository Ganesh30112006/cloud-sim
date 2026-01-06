package com.cloudsim.loadtest.repository;

import com.cloudsim.loadtest.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Role Repository - Data access layer for Role entity
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    Optional<Role> findByName(Role.RoleName name);
    
    Boolean existsByName(Role.RoleName name);
}
