package com.sk.talenthub.education.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class CertificationRequest {

    @NotBlank(message = "Certification name is mandatory")
    @Size(max = 200, message = "Certification name must not exceed 200 characters")
    private String name;

    @NotBlank(message = "Issuing organization is mandatory")
    @Size(max = 200, message = "Issuing organization must not exceed 200 characters")
    private String issuingOrganization;

    @NotNull(message = "Issue date is mandatory")
    private LocalDate issueDate;

    private LocalDate expirationDate;

    private boolean doesNotExpire;

    @Size(max = 100, message = "Credential ID must not exceed 100 characters")
    private String credentialId;

    @Size(max = 500, message = "Credential URL must not exceed 500 characters")
    private String credentialUrl;

    @Size(max = 500, message = "Certificate image URL must not exceed 500 characters")
    private String certificateImageUrl;

    @Size(max = 3000, message = "Description must not exceed 3000 characters")
    private String description;
}