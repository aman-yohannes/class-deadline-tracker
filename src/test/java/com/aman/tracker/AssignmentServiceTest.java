package com.aman.tracker.service;

import com.aman.tracker.model.Assignment;
import com.aman.tracker.model.Priority;
import com.aman.tracker.repository.AssignmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    // "Today" is fixed at 2026-12-17 for every test
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-17T12:00:00Z"), ZoneId.of("UTC"));

    @Mock
    private AssignmentRepository repository;

    private AssignmentService service;

    @BeforeEach
    void setUp() {
        service = new AssignmentService(repository, clock);
    }

    private Assignment make(String title, String dueDate, Priority priority, boolean completed) {
        Assignment a = new Assignment();
        a.setTitle(title);
        a.setDueDate(LocalDate.parse(dueDate));
        a.setPriority(priority);
        a.setCompleted(completed);
        return a;
    }

    @Test
    void overdueReturnsOnlyPastIncompleteAssignments() {
        when(repository.findAll()).thenReturn(List.of(
                make("past, not done", "2026-12-10", Priority.HIGH, false),
                make("past, done", "2026-12-10", Priority.HIGH, true),
                make("due today", "2026-12-17", Priority.LOW, false),
                make("future", "2026-12-25", Priority.LOW, false)));

        List<Assignment> result = service.getOverdue();

        assertEquals(1, result.size());
        assertEquals("past, not done", result.get(0).getTitle());
    }

    @Test
    void upcomingIncludesTodayAndLastDayOfWindow() {
        when(repository.findAll()).thenReturn(List.of(
                make("yesterday", "2026-12-16", Priority.LOW, false),
                make("today", "2026-12-17", Priority.LOW, false),
                make("day 7", "2026-12-24", Priority.LOW, false),
                make("day 8", "2026-12-25", Priority.LOW, false)));

        List<Assignment> result = service.getUpcoming(7);

        assertEquals(2, result.size());
        assertEquals("today", result.get(0).getTitle());
        assertEquals("day 7", result.get(1).getTitle());
    }

    @Test
    void prioritizedSortsByDueDateThenHighestPriority() {
        when(repository.findAll()).thenReturn(List.of(
                make("later", "2026-12-30", Priority.HIGH, false),
                make("same day low", "2026-12-20", Priority.LOW, false),
                make("same day high", "2026-12-20", Priority.HIGH, false),
                make("completed", "2026-12-01", Priority.HIGH, true)));

        List<Assignment> result = service.getPrioritized();

        assertEquals(3, result.size());
        assertEquals("same day high", result.get(0).getTitle());
        assertEquals("same day low", result.get(1).getTitle());
        assertEquals("later", result.get(2).getTitle());
    }
}