package com.sk.talenthub.experience.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResumeResponse {

    private Long resumeId;
    private String title;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private boolean primaryResume;
    private String fileUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}