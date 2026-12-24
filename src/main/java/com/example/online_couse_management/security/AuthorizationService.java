package com.example.online_couse_management.security;

import com.example.online_couse_management.entity.*;
import com.example.online_couse_management.exception.ResourceNotFoundException;
import com.example.online_couse_management.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationService {

    private final StudentRepository studentRepository;
    private final InstructorRepository instructorRepository;
    private final CourseRepository courseRepository;
    private final CourseContentRepository courseContentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final NotificationRepository notificationRepository;
    private final QuizQuestionRepository quizQuestionRepository;

    public AuthorizationService(StudentRepository studentRepository,
                                InstructorRepository instructorRepository,
                                CourseRepository courseRepository,
                                CourseContentRepository courseContentRepository,
                                EnrollmentRepository enrollmentRepository,
                                NotificationRepository notificationRepository,
                                QuizQuestionRepository quizQuestionRepository) {
        this.studentRepository = studentRepository;
        this.instructorRepository = instructorRepository;
        this.courseRepository = courseRepository;
        this.courseContentRepository = courseContentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.notificationRepository = notificationRepository;
        this.quizQuestionRepository = quizQuestionRepository;
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof User user)) {
            throw new BadCredentialsException("Authentication required.");
        }
        return user;
    }

    public boolean isAdmin(User user) {
        return user.getRole() == Role.ROLE_ADMIN;
    }

    public boolean isInstructor(User user) {
        return user.getRole() == Role.ROLE_INSTRUCTOR;
    }

    public boolean isStudent(User user) {
        return user.getRole() == Role.ROLE_STUDENT;
    }

    public boolean ownsStudent(User user, Student student) {
        if (student == null) return false;
        if (student.getUser() != null && student.getUser().getId().equals(user.getId())) {
            return true;
        }
        return student.getEmail() != null && student.getEmail().equalsIgnoreCase(user.getUsername());
    }

    public boolean ownsInstructor(User user, Instructor instructor) {
        if (instructor == null) return false;
        if (instructor.getUser() != null && instructor.getUser().getId().equals(user.getId())) {
            return true;
        }
        return instructor.getEmail() != null && instructor.getEmail().equalsIgnoreCase(user.getUsername());
    }

    public boolean ownsCourse(User user, Course course) {
        if (course == null) return false;
        if (course.getInstructorEntity() != null) {
            return ownsInstructor(user, course.getInstructorEntity());
        }
        if (course.getInstructor() != null && course.getInstructor().equalsIgnoreCase(user.getUsername())) {
            return true;
        }
        // Match by instructor profile name if legacy course stored display name only
        return instructorRepository.findByEmail(user.getUsername())
                .map(inst -> inst.getName() != null && inst.getName().equalsIgnoreCase(course.getInstructor()))
                .orElse(false);
    }

    public void requireAdmin() {
        if (!isAdmin(getCurrentUser())) {
            throw new AccessDeniedException("Admin privileges are required for this action.");
        }
    }

    public void requireInstructorOrAdmin() {
        User user = getCurrentUser();
        if (!isAdmin(user) && !isInstructor(user)) {
            throw new AccessDeniedException("Only instructors or admins can perform this action.");
        }
    }

    public void requireSelfStudentOrAdmin(Long studentId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        if (!ownsStudent(user, student)) {
            throw new AccessDeniedException("You do not have permission to access this student resource.");
        }
    }

    public void requireSelfInstructorOrAdmin(Long instructorId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with ID: " + instructorId));
        if (!ownsInstructor(user, instructor)) {
            throw new AccessDeniedException("You do not have permission to access this instructor resource.");
        }
    }

    public void requireCourseOwnerOrAdmin(Long courseId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));
        if (!ownsCourse(user, course)) {
            throw new AccessDeniedException("You can only modify courses that you teach.");
        }
    }

    public void requireContentOwnerOrAdmin(Long contentId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        CourseContent content = courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));
        if (!ownsCourse(user, content.getCourse())) {
            throw new AccessDeniedException("You can only modify content in courses that you teach.");
        }
    }

    public void requireQuizQuestionOwnerOrAdmin(Long questionId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        QuizQuestion question = quizQuestionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz question not found with ID: " + questionId));
        if (!ownsCourse(user, question.getContent().getCourse())) {
            throw new AccessDeniedException("You can only modify quiz questions in courses that you teach.");
        }
    }

    public void requireEnrollmentStudentOrAdmin(Long enrollmentId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with ID: " + enrollmentId));
        if (!ownsStudent(user, enrollment.getStudent())) {
            throw new AccessDeniedException("You do not have permission to modify this enrollment.");
        }
    }

    public void requireEnrollmentParticipantOrAdmin(Long enrollmentId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with ID: " + enrollmentId));
        if (!ownsStudent(user, enrollment.getStudent()) && !ownsCourse(user, enrollment.getCourse())) {
            throw new AccessDeniedException("You do not have permission to access this enrollment.");
        }
    }

    public void requireEnrollmentCourseInstructorOrAdmin(Long enrollmentId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with ID: " + enrollmentId));
        if (!ownsCourse(user, enrollment.getCourse())) {
            throw new AccessDeniedException("Only the course instructor can grade this enrollment.");
        }
    }

    public void requireSelfEmailOrAdmin(String email) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        if (email == null || !user.getUsername().equalsIgnoreCase(email.trim())) {
            throw new AccessDeniedException("You can only access your own notifications.");
        }
    }

    public void requireNotificationOwnerOrAdmin(Long notificationId) {
        User user = getCurrentUser();
        if (isAdmin(user)) return;
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + notificationId));
        if (notification.getRecipientEmail() == null
                || !notification.getRecipientEmail().equalsIgnoreCase(user.getUsername())) {
            throw new AccessDeniedException("You can only modify your own notifications.");
        }
    }
}
