package com.sk.talenthub.application.dto;

import com.sk.talenthub.application.enums.ApplicationStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateApplicationStageRequest {

    @NotNull(message = "Target application stage is mandatory")
    private ApplicationStatus status;

    @Size(max = 2000, message = "Comment must not exceed 2000 characters")
    private String comment;
}
