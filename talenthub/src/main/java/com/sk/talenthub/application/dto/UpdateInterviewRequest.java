package com.sk.talenthub.application.dto;

import java.time.LocalDateTime;

import com.sk.talenthub.application.enums.InterviewType;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateInterviewRequest {

    private InterviewType type;

    @Future(message = "Rescheduled time must be in the future")
    private LocalDateTime scheduledAt;

    @Size(max = 500, message = "Meeting link must not exceed 500 characters")
    private String meetingLink;

    @Size(max = 3000, message = "Feedback must not exceed 3000 characters")
    private String feedback;
}
