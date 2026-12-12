package com.sk.talenthub.application.dto;

import java.time.LocalDateTime;

import com.sk.talenthub.application.enums.InterviewType;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ScheduleInterviewRequest {

    @NotNull(message = "Application ID is mandatory")
    private Long applicationId;

    @NotNull(message = "Interview type is mandatory")
    private InterviewType type;

    @NotNull(message = "Scheduled date and time is mandatory")
    @Future(message = "Interview must be scheduled in the future")
    private LocalDateTime scheduledAt;

    @Size(max = 500, message = "Meeting link must not exceed 500 characters")
    private String meetingLink;

    @Size(max = 3000, message = "Notes/feedback must not exceed 3000 characters")
    private String feedback;
}
