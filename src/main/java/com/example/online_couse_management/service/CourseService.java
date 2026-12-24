package com.example.online_couse_management.service;

import com.example.online_couse_management.dto.CourseContentRequest;
import com.example.online_couse_management.entity.Course;
import com.example.online_couse_management.entity.CourseContent;
import com.example.online_couse_management.entity.Instructor;
import com.example.online_couse_management.exception.ResourceNotFoundException;
import com.example.online_couse_management.repository.CourseContentRepository;
import com.example.online_couse_management.repository.CourseRepository;
import com.example.online_couse_management.repository.InstructorRepository;
import com.example.online_couse_management.repository.LessonProgressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    private final CourseRepository courserepository;
    private final CourseContentRepository courseContentRepository;
    private final InstructorRepository instructorRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final NotificationService notificationService;

    public CourseService(CourseRepository courserepository,
                         CourseContentRepository courseContentRepository,
                         InstructorRepository instructorRepository,
                         LessonProgressRepository lessonProgressRepository,
                         NotificationService notificationService) {
        this.courserepository = courserepository;
        this.courseContentRepository = courseContentRepository;
        this.instructorRepository = instructorRepository;
        this.lessonProgressRepository = lessonProgressRepository;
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
        lessonProgressRepository.deleteByContentCourseId(id);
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

    public List<CourseContent> getCourseContents(Long courseId) {
        // Ensure course exists
        getCourseById(courseId);
        return courseContentRepository.findByCourseIdOrderBySequenceNumberAsc(courseId);
    }

    @Transactional
    public void deleteContent(Long contentId) {
        CourseContent content = courseContentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Course content not found with ID: " + contentId));
        lessonProgressRepository.deleteByContentId(contentId);
        courseContentRepository.delete(content);
    }
}
