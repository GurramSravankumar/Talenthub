package com.sk.talenthub.company.dto;

import java.time.LocalDateTime;

import com.sk.talenthub.company.enums.CompanyRequestStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CompanyRequestResponse {

    private Long id;
    private Long requestedByUserId;
    private String companyName;
    private String description;
    private String websiteUrl;
    private String industry;
    private String companySize;
    private String logoUrl;
    private CompanyRequestStatus status;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
    private Long reviewedByUserId;
}
