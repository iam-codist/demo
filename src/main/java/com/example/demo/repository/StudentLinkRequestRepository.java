package com.example.demo.repository;

import com.example.demo.model.StudentLinkRequest;
import com.example.demo.model.StudentLinkRequest.Status;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StudentLinkRequestRepository extends JpaRepository<StudentLinkRequest, Long> {
    Optional<StudentLinkRequest> findFirstByUser_IdOrderByIdDesc(Long userId);
    Optional<StudentLinkRequest> findByUser_IdAndStatus(Long userId, Status status);

    @EntityGraph(attributePaths = "user")
    List<StudentLinkRequest> findAllByStatusOrderByIdAsc(Status status);

    @Query("select r.user.id from StudentLinkRequest r where r.id = :requestId")
    Optional<Long> findRequesterId(Long requestId);
}
