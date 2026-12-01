package com.example.demo.repository;

import com.example.demo.model.User;
import com.example.demo.dto.response.AccountCandidate;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    @Override
    @EntityGraph(attributePaths = "roles")
    List<User> findAll();

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<User> findByUsernameIgnoreCase(String username);
    @Query("""
        select new com.example.demo.dto.response.AccountCandidate(u.id, u.username, u.email)
        from User u join u.roles r
        where u.enabled = true and r.name = 'STUDENT'
          and not exists (select s.id from Student s where s.user = u)
        order by u.username, u.id
        """)
    List<AccountCandidate> findEligibleUnlinkedStudents();

    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> lockById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where upper(u.username) = upper(:username)")
    Optional<User> lockByUsername(String username);

    boolean existsByEnabledTrueAndRoles_Name(String roleName);
    boolean existsByIdNotAndEnabledTrueAndRoles_Name(Long id, String roleName);
}
