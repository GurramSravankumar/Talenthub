package com.sk.talenthub.application.dto;

import java.time.LocalDateTime;

import com.sk.talenthub.application.enums.InterviewStatus;
import com.sk.talenthub.application.enums.InterviewType;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InterviewResponse {

    private Long interviewId;
    private Long applicationId;
    private String jobTitle;
    private String candidateName;
    private Long recruiterId;
    private String recruiterEmail;
    private InterviewType type;
    private InterviewStatus status;
    private LocalDateTime scheduledAt;
    private String meetingLink;
    private String feedback;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
