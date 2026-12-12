package com.sk.talenthub.skill.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.skill.dto.ProjectRequest;
import com.sk.talenthub.skill.entity.Project;
import com.sk.talenthub.skill.entity.Skill;
import com.sk.talenthub.skill.repository.ProjectRepository;
import com.sk.talenthub.skill.repository.SkillRepository;
import com.sk.talenthub.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final CandidateRepository candidateRepository;
    private final SkillRepository skillRepository;

    @Override
    @Transactional
    public Project createProject(User user, ProjectRequest request) {

        Candidate candidate = getCandidate(user);

        validateDates(request);

        Set<Skill> skills = getSkills(request.getSkillIds());

        Project project = Project.builder()
                .candidate(candidate)
                .title(request.getTitle())
                .description(request.getDescription())
                .projectUrl(request.getLiveDemoUrl())
                .repositoryUrl(request.getRepositoryUrl())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .ongoing(request.isOngoing())
                .skills(skills)
                .build();

        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public Project updateProject(
            User user,
            Long projectId,
            ProjectRequest request) {

        Candidate candidate = getCandidate(user);

        validateDates(request);

        Project project = projectRepository
                .findByIdAndCandidateId(projectId, candidate.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found with id: " + projectId));

        Set<Skill> skills = getSkills(request.getSkillIds());

        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setProjectUrl(request.getLiveDemoUrl());
        project.setRepositoryUrl(request.getRepositoryUrl());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setOngoing(request.isOngoing());
        project.setSkills(skills);

        return projectRepository.save(project);
    }

    @Override
    @Transactional(readOnly = true)
    public Project getProjectById(Long projectId) {

        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found with id: " + projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getMyProjects(User user) {

        Candidate candidate = getCandidate(user);

        return projectRepository.findByCandidateId(candidate.getId());
    }

    @Override
    @Transactional
    public void deleteProject(User user, Long projectId) {

        Candidate candidate = getCandidate(user);
        
      //Project project =  projectRepository.findByIdAndCandidateId(projectId, candidate.getId());

        Project project = projectRepository.findByIdAndCandidateId(projectId, candidate.getId())
                          .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found with id: " + projectId));

        projectRepository.delete(project);
    }

    private Candidate getCandidate(User user) {

        return candidateRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidate not found for user: " + user.getEmail()));
    }

    private Set<Skill> getSkills(List<Long> skillIds) {

        if (skillIds == null || skillIds.isEmpty()) {
            return new HashSet<>();
        }

        Set<Skill> skills = new HashSet<>(skillRepository.findAllById(skillIds));

        if (skills.size() != new HashSet<>(skillIds).size()) {
            throw new ResourceNotFoundException(
                    "One or more skills not found");
        }

        return skills;
    }

    private void validateDates(ProjectRequest request) {

        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (request.isOngoing() && endDate != null) {
            throw new BusinessException(
                    "End date must be empty for an ongoing project");
        }

        if (!request.isOngoing() && endDate == null) {
            throw new BusinessException(
                    "End date is required for a completed project");
        }

        if (endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException(
                    "Start date cannot be after end date");
        }
    }
}