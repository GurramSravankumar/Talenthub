package com.sk.talenthub.recruiter.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RecruiterResponse {

    private Long recruiterId;
    private Long userId;
    private String email;
    private Long companyId;
    private String companyName;
    private boolean approved;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;
}
