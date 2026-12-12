package com.sk.talenthub.company.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JobRequest {

    @NotBlank(message = "Job title is mandatory")
    @Size(max = 200, message = "Job title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Job description is mandatory")
    @Size(max = 3000, message = "Job description must not exceed 3000 characters")
    private String description;

    @NotBlank(message = "Location is mandatory")
    @Size(max = 200, message = "Location must not exceed 200 characters")
    private String location;

    @NotBlank(message = "Employment type is mandatory")
    @Size(max = 50, message = "Employment type must not exceed 50 characters")
    private String employmentType;

    @NotBlank(message = "Experience required is mandatory")
    @Size(max = 100, message = "Experience required must not exceed 100 characters")
    private String experienceRequired;

    @NotNull(message = "Application deadline is mandatory")
    @FutureOrPresent(message = "Application deadline must be today or in the future")
    private LocalDate applicationDeadline;

    private Boolean active = true;
}
