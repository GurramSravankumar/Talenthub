package com.sk.talenthub.candidate.dto;

import java.util.List;

import com.sk.talenthub.education.dto.CertificationResponse;
import com.sk.talenthub.education.dto.EducationResponse;
import com.sk.talenthub.experience.dto.ExperienceResponse;
import com.sk.talenthub.experience.dto.ResumeResponse;
import com.sk.talenthub.profile.dto.ProfileResponse;
import com.sk.talenthub.skill.dto.ProjectResponse;
import com.sk.talenthub.skill.dto.SkillResponse;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CandidateResponse {

    private Long candidateId;

    private String email;

    private ProfileResponse profile;

    private List<SkillResponse> skills;

    private List<ExperienceResponse> experiences;

    private List<EducationResponse> educations;

    private List<CertificationResponse> certifications;

    private List<ProjectResponse> projects;

    private List<ResumeResponse> resumes;
}	