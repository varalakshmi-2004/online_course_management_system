package com.example.online_couse_management.repository;

import com.example.online_couse_management.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    List<LessonProgress> findByEnrollmentId(Long enrollmentId);
    Optional<LessonProgress> findByEnrollmentIdAndContentId(Long enrollmentId, Long contentId);
    long countByEnrollmentId(Long enrollmentId);
    void deleteByContentId(Long contentId);
    void deleteByContentCourseId(Long courseId);
    void deleteByEnrollmentCourseId(Long courseId);
}
