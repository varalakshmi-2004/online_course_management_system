package com.example.online_couse_management.controller;

import com.example.online_couse_management.dto.LessonProgressResponse;
import com.example.online_couse_management.dto.QuizSubmissionRequest;
import com.example.online_couse_management.entity.Enrollment;
import com.example.online_couse_management.security.AuthorizationService;
import com.example.online_couse_management.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final AuthorizationService authz;

    public EnrollmentController(EnrollmentService enrollmentService, AuthorizationService authz) {
        this.enrollmentService = enrollmentService;
        this.authz = authz;
    }

    // Requirement: Links students to courses, stores date of enrollment and status
    @PostMapping("/student/{studentId}/course/{courseId}")
    public ResponseEntity<Enrollment> enrollStudent(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        authz.requireSelfStudentOrAdmin(studentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enrollStudent(studentId, courseId));
    }

    @GetMapping
    public List<Enrollment> getAllEnrollments() {
        authz.requireAdmin();
        return enrollmentService.getAllEnrollments();
    }

    @GetMapping("/{id}")
    public Enrollment getEnrollmentById(@PathVariable Long id) {
        authz.requireEnrollmentParticipantOrAdmin(id);
        return enrollmentService.getEnrollmentById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<Enrollment> getEnrollmentsByStudentId(@PathVariable Long studentId) {
        authz.requireSelfStudentOrAdmin(studentId);
        return enrollmentService.getEnrollmentsByStudentId(studentId);
    }

    // Requirement: Provides history of courses taken by the student
    @GetMapping("/student/{studentId}/history")
    public ResponseEntity<List<Enrollment>> getStudentCourseHistory(@PathVariable Long studentId) {
        authz.requireSelfStudentOrAdmin(studentId);
        return ResponseEntity.ok(enrollmentService.getStudentCourseHistory(studentId));
    }

    // Requirement: Update enrollment status (ongoing, completed, dropped)
    @PutMapping("/{id}/status")
    public Enrollment updateEnrollmentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        authz.requireEnrollmentParticipantOrAdmin(id);
        return enrollmentService.updateEnrollmentStatus(id, status);
    }

    // Requirement: Track course progress
    @PutMapping("/{id}/progress")
    public ResponseEntity<Enrollment> updateProgress(
            @PathVariable Long id,
            @RequestParam Integer progress) {
        authz.requireEnrollmentParticipantOrAdmin(id);
        return ResponseEntity.ok(enrollmentService.updateProgress(id, progress));
    }

    // DB-backed completed lessons for an enrollment
    @GetMapping("/{id}/lessons/completed")
    public ResponseEntity<List<Long>> getCompletedLessons(@PathVariable Long id) {
        authz.requireEnrollmentParticipantOrAdmin(id);
        return ResponseEntity.ok(enrollmentService.getCompletedLessonIds(id));
    }

    @PostMapping("/{id}/lessons/{lessonId}/complete")
    public ResponseEntity<LessonProgressResponse> markLessonCompleted(
            @PathVariable Long id,
            @PathVariable Long lessonId) {
        authz.requireEnrollmentStudentOrAdmin(id);
        return ResponseEntity.ok(enrollmentService.markLessonCompleted(id, lessonId));
    }

    // Student quiz submission (server computes score and marks lesson complete)
    @PostMapping("/{id}/lessons/{lessonId}/quiz")
    public ResponseEntity<LessonProgressResponse> submitQuiz(
            @PathVariable Long id,
            @PathVariable Long lessonId,
            @Valid @RequestBody QuizSubmissionRequest request) {
        authz.requireEnrollmentStudentOrAdmin(id);
        return ResponseEntity.ok(enrollmentService.submitQuizAttempt(id, lessonId, request.getSelectedOption()));
    }

    // Instructor manual grading only (prevents students from overwriting their own grades)
    @PostMapping("/{id}/score")
    public ResponseEntity<Enrollment> submitScore(
            @PathVariable Long id,
            @RequestParam Double score) {
        authz.requireEnrollmentCourseInstructorOrAdmin(id);
        return ResponseEntity.ok(enrollmentService.submitQuizScore(id, score));
    }
}
