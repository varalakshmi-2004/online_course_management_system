package com.example.online_couse_management.repository;

import com.example.online_couse_management.entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    List<QuizQuestion> findByContentIdOrderByIdAsc(Long contentId);
    long countByContentId(Long contentId);
    void deleteByContentId(Long contentId);
    void deleteByContentCourseId(Long courseId);
}
