package com.sk.talenthub.skill.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class ProjectRequest {

    @NotBlank(message = "Project title is mandatory")
    @Size(max = 200, message = "Project title must not exceed 200 characters")
    private String title;

    @Size(max = 3000, message = "Project description must not exceed 3000 characters")
    private String description;

    @Size(max = 500, message = "Live demo URL must not exceed 500 characters")
    private String liveDemoUrl;

    @Size(max = 500, message = "Repository URL must not exceed 500 characters")
    private String repositoryUrl;

    @NotNull(message = "Start date is mandatory")
    private LocalDate startDate;

    private LocalDate endDate;

    private boolean ongoing;

    private List<Long> skillIds;
}