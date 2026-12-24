package com.example.online_couse_management.repository;

import com.example.online_couse_management.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudentId(Long studentId);
    List<Enrollment> findByCourseId(Long courseId);
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
    List<Enrollment> findByStudentIdAndStatusIgnoreCase(Long studentId, String status);
    List<Enrollment> findByCourseInstructorIgnoreCase(String instructor);
    List<Enrollment> findByCourseInstructorEntityId(Long instructorId);
    List<Enrollment> findByStatusIgnoreCase(String status);
    long countByStatusIgnoreCase(String status);
    void deleteByCourseId(Long courseId);
}
