package com.sk.talenthub.education.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EducationResponse {

    private Long educationId;

    private String schoolName;

    private String degree;

    private String fieldOfStudy;

    private String location;

    private LocalDate startDate;

    private LocalDate endDate;

    private boolean current;

    private String description;
}
