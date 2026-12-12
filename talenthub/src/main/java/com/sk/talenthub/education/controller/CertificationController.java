package com.sk.talenthub.education.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.education.dto.CertificationRequest;
import com.sk.talenthub.education.dto.CertificationResponse;
import com.sk.talenthub.education.entity.Certification;
import com.sk.talenthub.education.service.CertificationService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/certifications")
public class CertificationController {

    private final CertificationService certificationService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<CertificationResponse> createCertification(
            Authentication authentication,
            @Valid @RequestBody CertificationRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(certificationService.createCertification(request, user)));
    }

    @PutMapping("/{certificationId}")
    public ResponseEntity<CertificationResponse> updateCertification(
            Authentication authentication,
            @PathVariable Long certificationId,
            @Valid @RequestBody CertificationRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(toResponse(certificationService.updateCertification(certificationId, request, user)));
    }

    @GetMapping("/{certificationId}")
    public ResponseEntity<CertificationResponse> getCertificationById(
            Authentication authentication,
            @PathVariable Long certificationId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(toResponse(certificationService.getCertificationById(certificationId, user)));
    }

    @GetMapping("/me")
    public ResponseEntity<List<CertificationResponse>> getAllMyCertifications(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(certificationService.getAllCertifications(user).stream().map(this::toResponse).toList());
    }

    @DeleteMapping("/{certificationId}")
    public ResponseEntity<Void> deleteCertification(
            Authentication authentication,
            @PathVariable Long certificationId) {
        User user = userService.getCurrentUser(authentication.getName());
        certificationService.deleteCertification(certificationId, user);
        return ResponseEntity.noContent().build();
    }

    private CertificationResponse toResponse(Certification cert) {
        return new CertificationResponse(
                cert.getId(),
                cert.getName(),
                cert.getIssuingOrganization(),
                cert.getIssueDate(),
                cert.getExpirationDate(),
                cert.isDoesNotExpire(),
                cert.getCredentialId(),
                cert.getCredentialUrl(),
                cert.getCertificateImageUrl(),
                cert.getDescription()
        );
    }
}
