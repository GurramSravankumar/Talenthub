package com.sk.talenthub.experience.controller;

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

import com.sk.talenthub.experience.dto.ExperienceRequest;
import com.sk.talenthub.experience.dto.ExperienceResponse;
import com.sk.talenthub.experience.entity.Experience;
import com.sk.talenthub.experience.serivce.ExperienceService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/experiences")
public class ExperienceController {

    private final ExperienceService experienceService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ExperienceResponse> createExperience(
            Authentication authentication,
            @Valid @RequestBody ExperienceRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(experienceService.createExperience(request, user)));
    }

    @PutMapping("/{experienceId}")
    public ResponseEntity<ExperienceResponse> updateExperience(
            Authentication authentication,
            @PathVariable Long experienceId,
            @Valid @RequestBody ExperienceRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(toResponse(experienceService.updateExperience(user, experienceId, request)));
    }

    @GetMapping("/{experienceId}")
    public ResponseEntity<ExperienceResponse> getExperienceById(@PathVariable Long experienceId) {
        return ResponseEntity.ok(toResponse(experienceService.getExperienceById(experienceId)));
    }

    @GetMapping("/me")
    public ResponseEntity<List<ExperienceResponse>> getMyExperiences(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(experienceService.getMyExperiences(user).stream().map(this::toResponse).toList());
    }

    @DeleteMapping("/{experienceId}")
    public ResponseEntity<Void> deleteExperience(
            Authentication authentication,
            @PathVariable Long experienceId) {
        User user = userService.getCurrentUser(authentication.getName());
        experienceService.deleteExperience(user, experienceId);
        return ResponseEntity.noContent().build();
    }

    private ExperienceResponse toResponse(Experience exp) {
        return new ExperienceResponse(
                exp.getId(),
                exp.getCompanyName(),
                exp.getJobTitle(),
                exp.getEmploymentType(),
                exp.getLocation(),
                exp.getStartDate() != null ? exp.getStartDate().toString() : null,
                exp.getEndDate() != null ? exp.getEndDate().toString() : null,
                exp.isCurrent(),
                exp.getDescription()
        );
    }
}
