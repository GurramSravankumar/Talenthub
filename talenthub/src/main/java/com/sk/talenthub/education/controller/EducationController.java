package com.sk.talenthub.education.controller;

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

import com.sk.talenthub.education.dto.EducationRequest;
import com.sk.talenthub.education.dto.EducationResponse;
import com.sk.talenthub.education.entity.Education;
import com.sk.talenthub.education.service.EducationService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/educations")
public class EducationController {

    private final EducationService educationService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<EducationResponse> createEducation(
            Authentication authentication,
            @Valid @RequestBody EducationRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(educationService.createEducation(request, user)));
    }

    @PutMapping("/{educationId}")
    public ResponseEntity<EducationResponse> updateEducation(
            Authentication authentication,
            @PathVariable Long educationId,
            @Valid @RequestBody EducationRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(toResponse(educationService.updateEducation(user, educationId, request)));
    }

    @GetMapping("/{educationId}")
    public ResponseEntity<EducationResponse> getEducationById(@PathVariable Long educationId) {
        return ResponseEntity.ok(toResponse(educationService.getEducationById(educationId)));
    }

    @GetMapping("/me")
    public ResponseEntity<List<EducationResponse>> getMyEducations(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(educationService.getMyEducations(user).stream().map(this::toResponse).toList());
    }

    @DeleteMapping("/{educationId}")
    public ResponseEntity<Void> deleteEducation(
            Authentication authentication,
            @PathVariable Long educationId) {
        User user = userService.getCurrentUser(authentication.getName());
        educationService.deleteEducation(user, educationId);
        return ResponseEntity.noContent().build();
    }

    private EducationResponse toResponse(Education ed) {
        return new EducationResponse(
                ed.getId(),
                ed.getSchoolName(),
                ed.getDegree(),
                ed.getFieldOfStudy(),
                ed.getLocation(),
                ed.getStartDate(),
                ed.getEndDate(),
                ed.isCurrent(),
                ed.getDescription()
        );
    }
}
