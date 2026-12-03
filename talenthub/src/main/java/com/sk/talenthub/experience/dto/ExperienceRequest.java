package com.sk.talenthub.experience.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class ExperienceRequest {

    @NotBlank(message = "Company name is mandatory")
    @Size(max = 150, message = "Company name must not exceed 150 characters")
    private String companyName;

    @NotBlank(message = "Job title is mandatory")
    @Size(max = 150, message = "Job title must not exceed 150 characters")
    private String jobTitle;

    @NotBlank(message = "Employment type is mandatory")
    @Size(max = 150, message = "Employment type must not exceed 150 characters")
    private String employmentType;

    @NotNull(message = "Start date is mandatory")
    private LocalDate startDate;

    private LocalDate endDate;

    private boolean current;

    @Size(max = 3000, message = "Description must not exceed 3000 characters")
    private String description;

    @Size(max = 150, message = "Location must not exceed 150 characters")
    private String location;
}