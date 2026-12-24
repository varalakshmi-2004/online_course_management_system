package com.example.online_couse_management.service;

import com.example.online_couse_management.dto.CertificateVerificationDTO;
import com.example.online_couse_management.entity.Certificate;
import com.example.online_couse_management.entity.Enrollment;
import com.example.online_couse_management.exception.ResourceNotFoundException;
import com.example.online_couse_management.repository.CertificateRepository;
import com.example.online_couse_management.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class CertificateService {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CertificateRepository certificateRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CertificateService(CertificateRepository certificateRepository,
                              EnrollmentRepository enrollmentRepository) {
        this.certificateRepository = certificateRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public Optional<Certificate> issueIfCompleted(Enrollment enrollment) {
        if (enrollment == null) return Optional.empty();
        boolean isCompleted = "COMPLETED".equalsIgnoreCase(enrollment.getStatus())
                || enrollment.getProgressPercentage() >= 100;
        if (!isCompleted) {
            return Optional.empty();
        }

        Optional<Certificate> existing = certificateRepository.findByEnrollmentId(enrollment.getId());
        if (existing.isPresent()) {
            return existing;
        }

        String code = generateUniqueCode();
        LocalDate issuedDate = enrollment.getCompletionDate() != null
                ? enrollment.getCompletionDate()
                : LocalDate.now();
        Double score = enrollment.getScore();
        String grade = enrollment.getGrade() != null ? enrollment.getGrade() : "Completed (Pass)";
        String instructorName = enrollment.getCourse().getInstructor() != null
                ? enrollment.getCourse().getInstructor()
                : "EduHub Faculty";

        Certificate cert = new Certificate(
                enrollment,
                code,
                enrollment.getStudent().getName(),
                enrollment.getCourse().getTitle(),
                instructorName,
                issuedDate,
                score,
                grade
        );
        return Optional.of(certificateRepository.save(cert));
    }

    @Transactional
    public Certificate getOrIssueForEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with ID: " + enrollmentId));

        return issueIfCompleted(enrollment)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Certificate is only available after completing 100% of the course."));
    }

    @Transactional(readOnly = true)
    public CertificateVerificationDTO verifyByCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Verification code is required.");
        }
        Certificate cert = certificateRepository.findByVerificationCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No certificate found matching verification code: " + code.trim()));

        return new CertificateVerificationDTO(
                true,
                cert.getVerificationCode(),
                cert.getStudentName(),
                cert.getCourseTitle(),
                cert.getInstructorName(),
                cert.getIssuedDate(),
                cert.getScore(),
                cert.getGrade()
        );
    }

    private String generateUniqueCode() {
        String year = String.valueOf(LocalDate.now().getYear());
        for (int attempt = 0; attempt < 20; attempt++) {
            StringBuilder sb = new StringBuilder("EDU-").append(year).append('-');
            for (int i = 0; i < 6; i++) {
                sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            }
            String candidate = sb.toString();
            if (certificateRepository.findByVerificationCodeIgnoreCase(candidate).isEmpty()) {
                return candidate;
            }
        }
        return "EDU-" + year + "-" + Long.toHexString(System.nanoTime()).toUpperCase();
    }
}
