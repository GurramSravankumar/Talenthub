package com.sk.talenthub.education.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CertificationResponse {

    private Long certificationId;

    private String name;

    private String issuingOrganization;

    private LocalDate issueDate;

    private LocalDate expirationDate;

    private boolean doesNotExpire;

    private String credentialId;

    private String credentialUrl;

    private String certificateImageUrl;

    private String description;
}