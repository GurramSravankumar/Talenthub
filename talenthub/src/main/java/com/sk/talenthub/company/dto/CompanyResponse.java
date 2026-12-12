package com.sk.talenthub.company.dto;

import java.time.LocalDateTime;

import com.sk.talenthub.company.enums.CompanyStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CompanyResponse {

    private Long companyId;
    private String name;
    private String description;
    private String websiteUrl;
    private String industry;
    private String companySize;
    private String logoUrl;
    private CompanyStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
