package com.sk.talenthub.company.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JobResponse {

    private Long jobId;
    private Long companyId;
    private String companyName;
    private Long recruiterId;
    private String title;
    private String description;
    private String location;
    private String employmentType;
    private String experienceRequired;
    private LocalDate applicationDeadline;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
