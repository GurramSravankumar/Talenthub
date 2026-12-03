package com.sk.talenthub.education.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class EducationRequest {

    @NotBlank(message = "School name is mandatory")
    @Size(max = 150, message = "School name must not exceed 150 characters")
    private String schoolName;

    @NotBlank(message = "Degree is mandatory")
    @Size(max = 150, message = "Degree must not exceed 150 characters")
    private String degree;

    @Size(max = 150, message = "Field of study must not exceed 150 characters")
    private String fieldOfStudy;

    @Size(max = 150, message = "Location must not exceed 150 characters")
    private String location;

    @NotNull(message = "Start date is mandatory")
    private LocalDate startDate;

    private LocalDate endDate;

    private boolean current;

    @Size(max = 3000, message = "Description must not exceed 3000 characters")
    private String description;
}