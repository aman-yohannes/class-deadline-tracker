package com.aman.tracker.repository;

import com.aman.tracker.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findAllByOrderByDueDateAsc();

    List<Assignment> findByCourseIdOrderByDueDateAsc(Long courseId);
}