package com.example.demo.repository;

import com.example.demo.model.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    @Override
    @EntityGraph(attributePaths = "permissions")
    List<Role> findAll();

    Optional<Role> findByName(String name);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Role r where r.name = :name")
    Optional<Role> lockByName(String name);
}
