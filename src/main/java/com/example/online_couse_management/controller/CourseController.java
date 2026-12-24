package com.example.online_couse_management.controller;

import com.example.online_couse_management.dto.CatalogStatsDTO;
import com.example.online_couse_management.dto.CourseContentRequest;
import com.example.online_couse_management.dto.QuizQuestionRequest;
import com.example.online_couse_management.dto.QuizQuestionViewDTO;
import com.example.online_couse_management.entity.Course;
import com.example.online_couse_management.entity.CourseContent;
import com.example.online_couse_management.entity.QuizQuestion;
import com.example.online_couse_management.entity.User;
import com.example.online_couse_management.repository.InstructorRepository;
import com.example.online_couse_management.security.AuthorizationService;
import com.example.online_couse_management.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService cs;
    private final AuthorizationService authz;
    private final InstructorRepository instructorRepository;

    public CourseController(CourseService cs,
                            AuthorizationService authz,
                            InstructorRepository instructorRepository) {
        this.cs = cs;
        this.authz = authz;
        this.instructorRepository = instructorRepository;
    }

    // Public real-time catalog stats
    @GetMapping("/stats")
    public ResponseEntity<CatalogStatsDTO> getCatalogStats() {
        return ResponseEntity.ok(cs.getCatalogStats());
    }

    // Requirement: Create course (linked to authenticated instructor unless Admin)
    @PostMapping
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        if (course.getTitle() == null || course.getTitle().isBlank()) {
            throw new IllegalArgumentException("Course title is required.");
        }
        attachCurrentInstructorIfApplicable(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(cs.SaveCourse(course));
    }

    @PostMapping("/add")
    public ResponseEntity<Course> AddCoures(@RequestBody Course course) {
        return createCourse(course);
    }

    // Requirement: List all available courses for students (supports filtering by category & search keyword)
    @GetMapping
    public List<Course> getAllCourses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return cs.searchCoursesByTitle(search);
        }
        if (category != null && !category.isBlank()) {
            return cs.getCoursesByCategory(category);
        }
        return cs.getAllCourses();
    }

    @GetMapping("/{id}")
    public Course getCourseById(@PathVariable Long id) {
        return cs.getCourseById(id);
    }

    // Requirement: Manage courses (update) — owner or admin only
    @PutMapping("/{id}")
    public Course updateCourse(@PathVariable Long id, @RequestBody Course course) {
        authz.requireCourseOwnerOrAdmin(id);
        return cs.updateCourse(id, course);
    }

    // Requirement: Manage courses (delete) — owner or admin only
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCourse(@PathVariable Long id) {
        authz.requireCourseOwnerOrAdmin(id);
        cs.deleteCourse(id);
        return ResponseEntity.ok("Course deleted successfully.");
    }

    // Requirement: Assign content like videos, PDFs, quizzes — owner or admin only
    @PostMapping("/{id}/content")
    public ResponseEntity<CourseContent> assignContent(
            @PathVariable Long id,
            @Valid @RequestBody CourseContentRequest request) {
        authz.requireCourseOwnerOrAdmin(id);
        CourseContent created = cs.assignContent(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<List<CourseContent>> getCourseContents(@PathVariable Long id) {
        return ResponseEntity.ok(cs.getCourseContents(id));
    }

    @PutMapping("/content/{contentId}")
    public ResponseEntity<CourseContent> updateContent(
            @PathVariable Long contentId,
            @Valid @RequestBody CourseContentRequest request) {
        authz.requireContentOwnerOrAdmin(contentId);
        return ResponseEntity.ok(cs.updateContent(contentId, request));
    }

    @DeleteMapping("/content/{contentId}")
    public ResponseEntity<String> deleteContent(@PathVariable Long contentId) {
        authz.requireContentOwnerOrAdmin(contentId);
        cs.deleteContent(contentId);
        return ResponseEntity.ok("Course content deleted successfully.");
    }

    // Multi-question Quiz endpoints
    @GetMapping("/content/{contentId}/quiz-questions")
    public ResponseEntity<List<QuizQuestionViewDTO>> getQuizQuestionsForStudent(@PathVariable Long contentId) {
        return ResponseEntity.ok(cs.getQuizQuestionsForStudent(contentId));
    }

    @GetMapping("/content/{contentId}/quiz-questions/manage")
    public ResponseEntity<List<QuizQuestion>> getQuizQuestionsForInstructor(@PathVariable Long contentId) {
        authz.requireContentOwnerOrAdmin(contentId);
        return ResponseEntity.ok(cs.getQuizQuestionsForInstructor(contentId));
    }

    @PostMapping("/content/{contentId}/quiz-questions")
    public ResponseEntity<QuizQuestion> addQuizQuestion(
            @PathVariable Long contentId,
            @Valid @RequestBody QuizQuestionRequest request) {
        authz.requireContentOwnerOrAdmin(contentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(cs.addQuizQuestion(contentId, request));
    }

    @DeleteMapping("/quiz-questions/{questionId}")
    public ResponseEntity<String> deleteQuizQuestion(@PathVariable Long questionId) {
        authz.requireQuizQuestionOwnerOrAdmin(questionId);
        cs.deleteQuizQuestion(questionId);
        return ResponseEntity.ok("Quiz question deleted successfully.");
    }

    private void attachCurrentInstructorIfApplicable(Course course) {
        User currentUser = authz.getCurrentUser();
        if (authz.isInstructor(currentUser)) {
            instructorRepository.findByEmail(currentUser.getUsername()).ifPresent(inst -> {
                course.setInstructorEntity(inst);
                if (course.getInstructor() == null || course.getInstructor().isBlank()) {
                    course.setInstructor(inst.getName());
                }
            });
        }
    }
}
