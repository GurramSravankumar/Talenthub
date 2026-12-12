package com.sk.talenthub.skill.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.skill.dto.ProjectRequest;
import com.sk.talenthub.skill.dto.ProjectResponse;
import com.sk.talenthub.skill.dto.SkillResponse;
import com.sk.talenthub.skill.entity.Project;
import com.sk.talenthub.skill.service.ProjectService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            Authentication authentication,
            @Valid @RequestBody ProjectRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(projectService.createProject(user, request)));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(toResponse(projectService.updateProject(user, projectId, request)));
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(toResponse(projectService.getProjectById(projectId)));
    }

    @GetMapping("/me")
    public ResponseEntity<List<ProjectResponse>> getMyProjects(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(projectService.getMyProjects(user).stream().map(this::toResponse).toList());
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            Authentication authentication,
            @PathVariable Long projectId) {
        User user = userService.getCurrentUser(authentication.getName());
        projectService.deleteProject(user, projectId);
        return ResponseEntity.noContent().build();
    }

    private ProjectResponse toResponse(Project project) {
        List<SkillResponse> skills = project.getSkills().stream()
                .map(s -> new SkillResponse(s.getId(), s.getName()))
                .toList();
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getProjectUrl(),
                project.getRepositoryUrl(),
                project.getStartDate(),
                project.getEndDate(),
                project.isOngoing(),
                skills
        );
    }
}
