package com.sewer.complaint.repository;

import com.sewer.complaint.entity.Complaint;
import com.sewer.complaint.entity.ComplaintStatus;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring writes the SQL from the method names.
// @EntityGraph loads each complaint's user in the same query, instead of one extra query per complaint.
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    @EntityGraph(attributePaths = "user")
    List<Complaint> findByUserEmailOrderByIdDesc(String email);

    @EntityGraph(attributePaths = "user")
    List<Complaint> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "user")
    List<Complaint> findByStatusOrderByIdDesc(ComplaintStatus status);
}
