package com.example.online_couse_management.controller;

import com.example.online_couse_management.dto.StudentProgressDTO;
import com.example.online_couse_management.entity.Enrollment;
import com.example.online_couse_management.entity.Student;
import com.example.online_couse_management.security.AuthorizationService;
import com.example.online_couse_management.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentservice;
    private final AuthorizationService authz;

    public StudentController(StudentService studentservice, AuthorizationService authz) {
        this.studentservice = studentservice;
        this.authz = authz;
    }

    // Legacy direct student registration (locked to ADMIN via SecurityConfig)
    @PostMapping("/register")
    public Student RegisterStudent(@RequestBody Student student) {
        authz.requireAdmin();
        return studentservice.SaveStudent(student);
    }

    // List all students (Instructor / Admin only)
    @GetMapping
    public List<Student> getAllStudents() {
        authz.requireInstructorOrAdmin();
        return studentservice.getAllStudents();
    }

    // Get student by ID (self or admin)
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        authz.requireSelfStudentOrAdmin(id);
        return studentservice.getStudentById(id);
    }

    // Requirement: Update personal details (name, email, contact) — self or admin
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student student) {
        authz.requireSelfStudentOrAdmin(id);
        return studentservice.updateStudent(id, student);
    }

    // Requirement: Track course progress — self or admin
    @GetMapping("/{id}/progress")
    public ResponseEntity<StudentProgressDTO> getStudentProgress(@PathVariable Long id) {
        authz.requireSelfStudentOrAdmin(id);
        return ResponseEntity.ok(studentservice.getStudentProgress(id));
    }

    // Requirement: View completed courses — self or admin
    @GetMapping("/{id}/completed-courses")
    public ResponseEntity<List<Enrollment>> getCompletedCourses(@PathVariable Long id) {
        authz.requireSelfStudentOrAdmin(id);
        return ResponseEntity.ok(studentservice.getCompletedCourses(id));
    }
}
