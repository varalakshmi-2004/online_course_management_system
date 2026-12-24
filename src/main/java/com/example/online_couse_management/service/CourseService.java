package com.example.online_couse_management.service;

import com.example.online_couse_management.dto.CatalogStatsDTO;
import com.example.online_couse_management.dto.CourseContentRequest;
import com.example.online_couse_management.dto.QuizQuestionRequest;
import com.example.online_couse_management.dto.QuizQuestionViewDTO;
import com.example.online_couse_management.entity.*;
import com.example.online_couse_management.exception.ResourceNotFoundException;
import com.example.online_couse_management.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courserepository;
    private final CourseContentRepository courseContentRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final CertificateRepository certificateRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final NotificationService notificationService;

    public CourseService(CourseRepository courserepository,
                         CourseContentRepository courseContentRepository,
                         InstructorRepository instructorRepository,
                         StudentRepository studentRepository,
                         EnrollmentRepository enrollmentRepository,
                         LessonProgressRepository lessonProgressRepository,
                         CertificateRepository certificateRepository,
                         QuizQuestionRepository quizQuestionRepository,
                         NotificationService notificationService) {
        this.courserepository = courserepository;
        this.courseContentRepository = courseContentRepository;
        this.instructorRepository = instructorRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.certificateRepository = certificateRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public Course SaveCourse(Course course) {
        // Link instructor entity if provided or found by email/name
        if (course.getInstructorEntity() == null && course.getInstructor() != null) {
            Optional<Instructor> instructorOpt = instructorRepository.findByEmail(course.getInstructor());
            if (instructorOpt.isEmpty()) {
                instructorOpt = instructorRepository.findFirstByName(course.getInstructor());
            }
            instructorOpt.ifPresent(course::setInstructorEntity);
        }

        Course savedCourse = courserepository.save(course);

        // Requirement: Sends alerts for new course additions
        try {
            notificationService.notifyAllStudentsNewCourse(savedCourse);
        } catch (Exception e) {
            System.err.println("Failed to send new course notifications: " + e.getMessage());
        }

        return savedCourse;
    }

    public List<Course> getAllCourses() {
        return courserepository.findAll();
    }

    @Transactional(readOnly = true)
    public CatalogStatsDTO getCatalogStats() {
        long totalCourses = courserepository.count();
        long totalLessons = courseContentRepository.count();
        long totalStudents = studentRepository.count();
        long totalEnrollments = enrollmentRepository.count();
        long completedEnrollments = enrollmentRepository.countByStatusIgnoreCase("COMPLETED");

        List<Enrollment> allEnrollments = enrollmentRepository.findAll();
        double avgScore = allEnrollments.stream()
                .filter(e -> e.getScore() != null)
                .mapToDouble(Enrollment::getScore)
                .average()
                .orElse(0.0);

        return new CatalogStatsDTO(
                totalCourses,
                totalLessons,
                totalStudents,
                totalEnrollments,
                completedEnrollments,
                Math.round(avgScore * 10.0) / 10.0
        );
    }

    public Course getCourseById(Long id) {
        return courserepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found by Id: " + id));
    }

    public List<Course> getCoursesByCategory(String category) {
        return courserepository.findByCategoryIgnoreCase(category);
    }

    public List<Course> searchCoursesByTitle(String keyword) {
        return courserepository.findByTitleContainingIgnoreCase(keyword);
    }

    public List<Course> getCoursesByInstructor(String instructor) {
        return courserepository.findByInstructorIgnoreCase(instructor);
    }

    public List<Course> getCoursesByInstructorId(Long instructorId) {
        return courserepository.findByInstructorEntityId(instructorId);
    }

    @Transactional
    public Course updateCourse(Long id, Course updatedCourse) {
        Course existingCourse = getCourseById(id);

        if (updatedCourse.getTitle() != null && !updatedCourse.getTitle().isBlank()) {
            existingCourse.setTitle(updatedCourse.getTitle());
        }
        if (updatedCourse.getDescription() != null) {
            existingCourse.setDescription(updatedCourse.getDescription());
        }
        if (updatedCourse.getInstructor() != null && !updatedCourse.getInstructor().isBlank()) {
            existingCourse.setInstructor(updatedCourse.getInstructor());
        }
        if (updatedCourse.getCategory() != null && !updatedCourse.getCategory().isBlank()) {
            existingCourse.setCategory(updatedCourse.getCategory());
        }
        if (updatedCourse.getInstructorEntity() != null) {
            existingCourse.setInstructorEntity(updatedCourse.getInstructorEntity());
        }

        Course saved = courserepository.save(existingCourse);

        // Requirement: Sends alerts for course updates
        try {
            notificationService.notifyStudentsCourseUpdated(saved);
        } catch (Exception e) {
            System.err.println("Failed to send course update notification: " + e.getMessage());
        }

        return saved;
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = getCourseById(id);
        certificateRepository.deleteByEnrollmentCourseId(id);
        lessonProgressRepository.deleteByEnrollmentCourseId(id);
        lessonProgressRepository.deleteByContentCourseId(id);
        quizQuestionRepository.deleteByContentCourseId(id);
        enrollmentRepository.deleteByCourseId(id);
        courserepository.delete(course);
    }

    // Requirement: Assign content like videos, PDFs, quizzes
    @Transactional
    public CourseContent assignContent(Long courseId, CourseContentRequest request) {
        Course course = getCourseById(courseId);

        CourseContent content = new CourseContent();
        content.setCourse(course);
        content.setTitle(request.getTitle());
        content.setContentType(request.getContentType());
        content.setUrl(request.getUrl());
        content.setDescription(request.getDescription());
        content.setQuizQuestions(request.getQuizQuestions());
        content.setDurationMinutes(request.getDurationMinutes());

        int currentCount = courseContentRepository.findByCourseId(courseId).size();
        content.setSequenceNumber(request.getSequenceNumber() != null ? request.getSequenceNumber() : currentCount + 1);

        CourseContent saved = courseContentRepository.save(content);

        // Notify enrolled students of new coursework/content update
        try {
            notificationService.notifyStudentsCourseUpdated(course);
        } catch (Exception e) {
            System.err.println("Failed to send content update notification: " + e.getMessage());
        }

        return saved;
    }

    @Transactional
    public CourseContent updateContent(Long contentId, CourseContentRequest request) {
        CourseContent existing = courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));

        existing.setTitle(request.getTitle());
        existing.setContentType(request.getContentType());
        existing.setUrl(request.getUrl());
        existing.setDescription(request.getDescription());
        existing.setQuizQuestions(request.getQuizQuestions());
        existing.setDurationMinutes(request.getDurationMinutes());
        if (request.getSequenceNumber() != null) {
            existing.setSequenceNumber(request.getSequenceNumber());
        }

        return courseContentRepository.save(existing);
    }

    public List<CourseContent> getCourseContents(Long courseId) {
        getCourseById(courseId);
        return courseContentRepository.findByCourseIdOrderBySequenceNumberAsc(courseId);
    }

    @Transactional
    public void deleteContent(Long contentId) {
        CourseContent content = courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));
        lessonProgressRepository.deleteByContentId(contentId);
        quizQuestionRepository.deleteByContentId(contentId);
        courseContentRepository.delete(content);
    }

    // Quiz Question Management
    @Transactional(readOnly = true)
    public List<QuizQuestionViewDTO> getQuizQuestionsForStudent(Long contentId) {
        courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));
        return quizQuestionRepository.findByContentIdOrderByIdAsc(contentId).stream()
                .map(q -> new QuizQuestionViewDTO(
                        q.getId(),
                        q.getQuestionText(),
                        q.getOptionA(),
                        q.getOptionB(),
                        q.getOptionC(),
                        q.getOptionD()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<QuizQuestion> getQuizQuestionsForInstructor(Long contentId) {
        courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));
        return quizQuestionRepository.findByContentIdOrderByIdAsc(contentId);
    }

    @Transactional
    public QuizQuestion addQuizQuestion(Long contentId, QuizQuestionRequest request) {
        CourseContent content = courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));
        if (content.getContentType() != ContentType.QUIZ) {
            throw new IllegalArgumentException("Quiz questions can only be added to QUIZ lessons.");
        }

        QuizQuestion q = new QuizQuestion(
                content,
                request.getQuestionText().trim(),
                request.getOptionA().trim(),
                request.getOptionB().trim(),
                request.getOptionC() != null && !request.getOptionC().isBlank() ? request.getOptionC().trim() : null,
                request.getOptionD() != null && !request.getOptionD().isBlank() ? request.getOptionD().trim() : null,
                request.getCorrectOption().trim().toUpperCase()
        );
        return quizQuestionRepository.save(q);
    }

    @Transactional
    public void deleteQuizQuestion(Long questionId) {
        QuizQuestion question = quizQuestionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz question not found with ID: " + questionId));
        quizQuestionRepository.delete(question);
    }
}
