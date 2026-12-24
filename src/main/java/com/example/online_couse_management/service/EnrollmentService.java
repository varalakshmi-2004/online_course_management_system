package com.example.online_couse_management.service;

import com.example.online_couse_management.dto.LessonProgressResponse;
import com.example.online_couse_management.dto.QuizSubmissionRequest;
import com.example.online_couse_management.dto.StudentPerformanceDTO;
import com.example.online_couse_management.dto.StudentProgressDTO;
import com.example.online_couse_management.entity.*;
import com.example.online_couse_management.exception.ConflictException;
import com.example.online_couse_management.exception.ResourceNotFoundException;
import com.example.online_couse_management.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CourseContentRepository courseContentRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final CertificateService certificateService;
    private final NotificationService notificationService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository,
                             CourseContentRepository courseContentRepository,
                             LessonProgressRepository lessonProgressRepository,
                             QuizQuestionRepository quizQuestionRepository,
                             CertificateService certificateService,
                             NotificationService notificationService) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.courseContentRepository = courseContentRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.certificateService = certificateService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Enrollment enrollStudent(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));

        Optional<Enrollment> existingOpt = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
        if (existingOpt.isPresent()) {
            Enrollment existing = existingOpt.get();
            if ("DROPPED".equalsIgnoreCase(existing.getStatus())) {
                existing.setStatus("ONGOING");
                existing.setEnrollmentDate(LocalDate.now());
                return enrollmentRepository.save(existing);
            }
            throw new ConflictException("Student is already enrolled in this course with status: " + existing.getStatus());
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setStatus("ONGOING");
        enrollment.setProgressPercentage(0);

        Enrollment saved = enrollmentRepository.save(enrollment);

        // Requirement: Notifies instructors of newly enrolled students
        try {
            notificationService.notifyInstructorNewEnrollment(saved);
        } catch (Exception e) {
            System.err.println("Failed to send new enrollment notification: " + e.getMessage());
        }

        return saved;
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with ID: " + id));
    }

    public List<Enrollment> getEnrollmentsByStudentId(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    // Requirement: Provides history of courses taken by the student
    public List<Enrollment> getStudentCourseHistory(Long studentId) {
        studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        return enrollmentRepository.findByStudentId(studentId);
    }

    // Requirement: View completed courses
    public List<Enrollment> getCompletedCourses(Long studentId) {
        studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        return enrollmentRepository.findByStudentIdAndStatusIgnoreCase(studentId, "COMPLETED");
    }

    // Requirement: Track course progress
    public StudentProgressDTO getStudentProgress(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);

        StudentProgressDTO dto = new StudentProgressDTO();
        dto.setStudentId(student.getId());
        dto.setStudentName(student.getName());
        dto.setStudentEmail(student.getEmail());
        dto.setTotalEnrolledCourses(enrollments.size());

        int ongoing = 0;
        int completed = 0;
        int totalProgress = 0;

        List<StudentProgressDTO.CourseProgressItem> items = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if ("COMPLETED".equalsIgnoreCase(e.getStatus())) {
                completed++;
            } else if ("ONGOING".equalsIgnoreCase(e.getStatus())) {
                ongoing++;
            }
            int prog = e.getProgressPercentage();
            totalProgress += prog;

            items.add(new StudentProgressDTO.CourseProgressItem(
                    e.getId(),
                    e.getCourse().getId(),
                    e.getCourse().getTitle(),
                    e.getCourse().getCategory(),
                    e.getCourse().getInstructor(),
                    e.getEnrollmentDate(),
                    e.getCompletionDate(),
                    e.getStatus(),
                    prog,
                    e.getScore(),
                    e.getGrade()
            ));
        }

        dto.setOngoingCoursesCount(ongoing);
        dto.setCompletedCoursesCount(completed);
        dto.setOverallAverageProgress(enrollments.isEmpty() ? 0.0 : (double) totalProgress / enrollments.size());
        dto.setCourses(items);

        return dto;
    }

    @Transactional
    public Enrollment updateEnrollmentStatus(Long id, String status) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollment.setStatus(status.toUpperCase());
        Enrollment saved = enrollmentRepository.save(enrollment);
        certificateService.issueIfCompleted(saved);
        return saved;
    }

    @Transactional
    public Enrollment updateProgress(Long id, Integer progressPercentage) {
        Enrollment enrollment = getEnrollmentById(id);
        if (progressPercentage < 0 || progressPercentage > 100) {
            throw new IllegalArgumentException("Progress percentage must be between 0 and 100");
        }
        enrollment.setProgressPercentage(progressPercentage);
        Enrollment saved = enrollmentRepository.save(enrollment);
        certificateService.issueIfCompleted(saved);
        return saved;
    }

    @Transactional
    public Enrollment submitQuizScore(Long id, Double score) {
        Enrollment enrollment = getEnrollmentById(id);
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100");
        }
        enrollment.setScore(score);
        return enrollmentRepository.save(enrollment);
    }

    // DB-backed per-lesson completion tracking
    @Transactional(readOnly = true)
    public List<Long> getCompletedLessonIds(Long enrollmentId) {
        getEnrollmentById(enrollmentId);
        return lessonProgressRepository.findByEnrollmentId(enrollmentId).stream()
                .map(lp -> lp.getContent().getId())
                .collect(Collectors.toList());
    }

    @Transactional
    public LessonProgressResponse markLessonCompleted(Long enrollmentId, Long contentId) {
        Enrollment enrollment = getEnrollmentById(enrollmentId);
        CourseContent content = courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));

        if (!content.getCourse().getId().equals(enrollment.getCourse().getId())) {
            throw new IllegalArgumentException("This lesson does not belong to the enrolled course.");
        }

        if (lessonProgressRepository.findByEnrollmentIdAndContentId(enrollmentId, contentId).isEmpty()) {
            lessonProgressRepository.save(new LessonProgress(enrollment, content));
        }

        List<Long> completedIds = lessonProgressRepository.findByEnrollmentId(enrollmentId).stream()
                .map(lp -> lp.getContent().getId())
                .collect(Collectors.toList());

        int totalLessons = Math.max(1, courseContentRepository.findByCourseId(enrollment.getCourse().getId()).size());
        int computedProgress = completedIds.size() >= totalLessons
                ? 100
                : Math.min(100, (int) Math.round((completedIds.size() * 100.0) / totalLessons));

        int newProgress = Math.max(enrollment.getProgressPercentage(), computedProgress);
        enrollment.setProgressPercentage(newProgress);
        enrollment = enrollmentRepository.save(enrollment);

        String certCode = certificateService.issueIfCompleted(enrollment)
                .map(Certificate::getVerificationCode)
                .orElse(null);

        LessonProgressResponse response = new LessonProgressResponse(
                enrollment.getId(),
                enrollment.getProgressPercentage(),
                enrollment.getStatus(),
                enrollment.getCompletionDate(),
                enrollment.getScore(),
                enrollment.getGrade(),
                completedIds
        );
        response.setCertificateCode(certCode);
        return response;
    }

    @Transactional
    public LessonProgressResponse submitQuizAttempt(Long enrollmentId, Long contentId, String selectedOption) {
        return submitQuizAttempt(enrollmentId, contentId, new QuizSubmissionRequest(selectedOption));
    }

    @Transactional
    public LessonProgressResponse submitQuizAttempt(Long enrollmentId, Long contentId, QuizSubmissionRequest request) {
        Enrollment enrollment = getEnrollmentById(enrollmentId);
        CourseContent content = courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));

        if (!content.getCourse().getId().equals(enrollment.getCourse().getId())) {
            throw new IllegalArgumentException("This quiz does not belong to the enrolled course.");
        }
        if (content.getContentType() != ContentType.QUIZ) {
            throw new IllegalArgumentException("The selected lesson is not a quiz.");
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByContentIdOrderByIdAsc(contentId);
        int correctCount = 0;
        int totalQuestions = questions.size();
        double score;

        if (!questions.isEmpty()) {
            Map<Long, String> answers = request.getAnswers();
            if (answers == null || answers.isEmpty()) {
                throw new IllegalArgumentException("Please answer all quiz questions before submitting.");
            }
            for (QuizQuestion q : questions) {
                String submitted = answers.get(q.getId());
                if (submitted == null || submitted.isBlank()) {
                    throw new IllegalArgumentException("Please answer every question before submitting.");
                }
                if (q.getCorrectOption().equalsIgnoreCase(submitted.trim())) {
                    correctCount++;
                }
            }
            score = Math.round((correctCount * 1000.0) / totalQuestions) / 10.0;
        } else {
            // Legacy fallback when no structured QuizQuestion rows exist
            if (request.getSelectedOption() == null || request.getSelectedOption().isBlank()) {
                throw new IllegalArgumentException("Please select an answer choice.");
            }
            boolean isCorrect = "correct".equalsIgnoreCase(request.getSelectedOption());
            totalQuestions = 1;
            correctCount = isCorrect ? 1 : 0;
            score = isCorrect ? 95.0 : 70.0;
        }

        enrollment.setScore(score);
        enrollmentRepository.save(enrollment);

        LessonProgressResponse response = markLessonCompleted(enrollmentId, contentId);
        response.setCorrectCount(correctCount);
        response.setTotalQuestions(totalQuestions);
        return response;
    }

    // Requirement: View enrolled students and track their performance (Instructor)
    public List<StudentPerformanceDTO> getStudentPerformanceForCourse(Long courseId) {
        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        return enrollments.stream().map(this::mapToPerformanceDTO).collect(Collectors.toList());
    }

    public List<StudentPerformanceDTO> getStudentPerformanceForInstructor(Long instructorId) {
        List<Enrollment> enrollments = enrollmentRepository.findByCourseInstructorEntityId(instructorId);
        return enrollments.stream().map(this::mapToPerformanceDTO).collect(Collectors.toList());
    }

    public List<StudentPerformanceDTO> getStudentPerformanceForInstructorName(String instructorName) {
        List<Enrollment> enrollments = enrollmentRepository.findByCourseInstructorIgnoreCase(instructorName);
        return enrollments.stream().map(this::mapToPerformanceDTO).collect(Collectors.toList());
    }

    private StudentPerformanceDTO mapToPerformanceDTO(Enrollment e) {
        return new StudentPerformanceDTO(
                e.getId(),
                e.getCourse().getId(),
                e.getCourse().getTitle(),
                e.getStudent().getId(),
                e.getStudent().getName(),
                e.getStudent().getEmail(),
                e.getStudent().getContact(),
                e.getEnrollmentDate(),
                e.getCompletionDate(),
                e.getStatus(),
                e.getProgressPercentage(),
                e.getScore(),
                e.getGrade()
        );
    }
}
