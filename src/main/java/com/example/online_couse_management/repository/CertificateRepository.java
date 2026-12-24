package com.example.online_couse_management.repository;

import com.example.online_couse_management.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByEnrollmentId(Long enrollmentId);
    Optional<Certificate> findByVerificationCodeIgnoreCase(String verificationCode);
    void deleteByEnrollmentCourseId(Long courseId);
}
