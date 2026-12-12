package com.sk.talenthub.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApplyJobRequest {

    @NotNull(message = "Job ID is mandatory")
    private Long jobId;

    private Long resumeId;

    @Size(max = 2000, message = "Cover letter must not exceed 2000 characters")
    private String coverLetter;
}
