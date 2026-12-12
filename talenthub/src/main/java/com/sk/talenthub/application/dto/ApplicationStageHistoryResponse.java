package com.sk.talenthub.application.dto;

import java.time.LocalDateTime;

import com.sk.talenthub.application.enums.ApplicationStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApplicationStageHistoryResponse {

    private Long stageHistoryId;
    private ApplicationStatus stage;
    private Long recruiterId;
    private String recruiterEmail;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String comment;
}
