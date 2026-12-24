package com.example.online_couse_management.controller;

import com.example.online_couse_management.dto.CertificateVerificationDTO;
import com.example.online_couse_management.entity.Certificate;
import com.example.online_couse_management.security.AuthorizationService;
import com.example.online_couse_management.service.CertificateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/certificates")
public class CertificateController {

    private final CertificateService certificateService;
    private final AuthorizationService authz;

    public CertificateController(CertificateService certificateService, AuthorizationService authz) {
        this.certificateService = certificateService;
        this.authz = authz;
    }

    // Authenticated participant (student owner / course instructor / admin)
    @GetMapping("/enrollment/{enrollmentId}")
    public ResponseEntity<Certificate> getCertificateForEnrollment(@PathVariable Long enrollmentId) {
        authz.requireEnrollmentParticipantOrAdmin(enrollmentId);
        return ResponseEntity.ok(certificateService.getOrIssueForEnrollment(enrollmentId));
    }

    // Public verification endpoint by verification code (no PII exposed)
    @GetMapping("/verify/{code}")
    public ResponseEntity<CertificateVerificationDTO> verifyCertificate(@PathVariable String code) {
        return ResponseEntity.ok(certificateService.verifyByCode(code));
    }
}
