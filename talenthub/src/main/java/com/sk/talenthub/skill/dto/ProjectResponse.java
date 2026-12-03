package com.sk.talenthub.skill.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProjectResponse {

    private Long projectId;

    private String title;

    private String description;

    private String liveDemoUrl;

    private String repositoryUrl;

    private LocalDate startDate;

    private LocalDate endDate;

    private boolean ongoing;

    private List<SkillResponse> skills;
}
