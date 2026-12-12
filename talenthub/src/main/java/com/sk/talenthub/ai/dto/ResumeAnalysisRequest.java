package com.sk.talenthub.ai.dto;

import lombok.Data;

@Data
public class ResumeAnalysisRequest {

    private Long resumeId;
    private Long jobId;
    private String resumeText;
    private String jobDescription;
}
