package com.aman.tracker.controller;

import com.aman.tracker.service.AssignmentService;
import com.aman.tracker.model.Assignment;
import com.aman.tracker.repository.AssignmentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentRepository assignmentRepository, AssignmentService assignmentService) {
        this.assignmentRepository = assignmentRepository;
        this.assignmentService = assignmentService;
    }
    @GetMapping("/overdue")
    public List<Assignment> getOverdue() {
        return assignmentService.getOverdue();
    }

    @GetMapping("/upcoming")
    public List<Assignment> getUpcoming(@RequestParam(defaultValue = "7") int days) {
        return assignmentService.getUpcoming(days);
    }

    @GetMapping("/prioritized")
    public List<Assignment> getPrioritized() {
        return assignmentService.getPrioritized();
    }
    

    @GetMapping
    public List<Assignment> getAll() {
        return assignmentRepository.findAllByOrderByDueDateAsc();
    }

    @GetMapping("/course/{courseId}")
    public List<Assignment> getByCourse(@PathVariable Long courseId) {
        return assignmentRepository.findByCourseIdOrderByDueDateAsc(courseId);
    }

    @PostMapping
    public Assignment create(@RequestBody Assignment assignment) {
        return assignmentRepository.save(assignment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Assignment> update(@PathVariable Long id,
                                             @RequestBody Assignment updated) {
        return assignmentRepository.findById(id)
                .map(existing -> {
                    existing.setTitle(updated.getTitle());
                    existing.setDueDate(updated.getDueDate());
                    existing.setPriority(updated.getPriority());
                    existing.setCompleted(updated.isCompleted());
                    existing.setCourse(updated.getCourse());
                    return ResponseEntity.ok(assignmentRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!assignmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        assignmentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
