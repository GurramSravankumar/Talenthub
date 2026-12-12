package com.sk.talenthub.application.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.application.dto.ApplicationResponse;
import com.sk.talenthub.application.dto.ApplicationStageHistoryResponse;
import com.sk.talenthub.application.dto.ApplyJobRequest;
import com.sk.talenthub.application.dto.UpdateApplicationStageRequest;
import com.sk.talenthub.application.service.ApplicationService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ApplicationResponse> applyToJob(
            Authentication authentication,
            @Valid @RequestBody ApplyJobRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.applyToJob(user, request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(applicationService.getMyApplications(user));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<ApplicationResponse> getApplicationById(
            Authentication authentication,
            @PathVariable Long applicationId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(applicationService.getApplicationById(user, applicationId));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsForJob(
            Authentication authentication,
            @PathVariable Long jobId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(applicationService.getApplicationsForJob(user, jobId));
    }

    @PatchMapping("/{applicationId}/stage")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<ApplicationResponse> updateApplicationStage(
            Authentication authentication,
            @PathVariable Long applicationId,
            @Valid @RequestBody UpdateApplicationStageRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(applicationService.updateApplicationStage(user, applicationId, request));
    }

    @GetMapping("/{applicationId}/stages")
    public ResponseEntity<List<ApplicationStageHistoryResponse>> getStageHistory(
            Authentication authentication,
            @PathVariable Long applicationId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(applicationService.getStageHistory(user, applicationId));
    }

    @PatchMapping("/{applicationId}/withdraw")
    public ResponseEntity<ApplicationResponse> withdrawApplication(
            Authentication authentication,
            @PathVariable Long applicationId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(applicationService.withdrawApplication(user, applicationId));
    }
}
