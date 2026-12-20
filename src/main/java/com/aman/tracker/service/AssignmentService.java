package com.aman.tracker.service;

import com.aman.tracker.model.Assignment;
import com.aman.tracker.model.Priority;
import com.aman.tracker.repository.AssignmentRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final Clock clock;

    public AssignmentService(AssignmentRepository assignmentRepository, Clock clock) {
        this.assignmentRepository = assignmentRepository;
        this.clock = clock;
    }

    /** Incomplete assignments whose due date has already passed. */
    public List<Assignment> getOverdue() {
        LocalDate today = LocalDate.now(clock);
        return assignmentRepository.findAll().stream()
                .filter(a -> !a.isCompleted())
                .filter(a -> a.getDueDate() != null && a.getDueDate().isBefore(today))
                .sorted(byDueDateThenPriority())
                .toList();
    }

    /** Incomplete assignments due from today through the next {@code days} days (inclusive). */
    public List<Assignment> getUpcoming(int days) {
        LocalDate today = LocalDate.now(clock);
        LocalDate end = today.plusDays(days);
        return assignmentRepository.findAll().stream()
                .filter(a -> !a.isCompleted())
                .filter(a -> a.getDueDate() != null
                        && !a.getDueDate().isBefore(today)
                        && !a.getDueDate().isAfter(end))
                .sorted(byDueDateThenPriority())
                .toList();
    }

    /** All incomplete assignments: earliest due date first, then highest priority. */
    public List<Assignment> getPrioritized() {
        return assignmentRepository.findAll().stream()
                .filter(a -> !a.isCompleted())
                .sorted(byDueDateThenPriority())
                .toList();
    }

    private Comparator<Assignment> byDueDateThenPriority() {
        return Comparator
                .comparing(Assignment::getDueDate, Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()))
                .thenComparing(Assignment::getPriority, Comparator.nullsLast(Comparator.<Priority>reverseOrder()));
    }
}