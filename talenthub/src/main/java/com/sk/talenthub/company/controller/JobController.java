package com.sk.talenthub.company.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.company.dto.JobRequest;
import com.sk.talenthub.company.dto.JobResponse;
import com.sk.talenthub.company.service.JobService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/jobs")
public class JobController {

    private final JobService jobService;
    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<JobResponse> createJob(
            Authentication authentication,
            @Valid @RequestBody JobRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(user, request));
    }

    @PutMapping("/{jobId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<JobResponse> updateJob(
            Authentication authentication,
            @PathVariable Long jobId,
            @Valid @RequestBody JobRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(jobService.updateJob(user, jobId, request));
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> getActiveJobs(
            @RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return ResponseEntity.ok(jobService.searchJobs(keyword));
        }
        return ResponseEntity.ok(jobService.getAllActiveJobs());
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long jobId) {
        return ResponseEntity.ok(jobService.getJobById(jobId));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<JobResponse>> getJobsByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(jobService.getJobsByCompany(companyId));
    }

    @GetMapping("/my-posts")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<List<JobResponse>> getMyPostedJobs(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(jobService.getMyPostedJobs(user));
    }

    @PatchMapping("/{jobId}/status")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<JobResponse> toggleJobStatus(
            Authentication authentication,
            @PathVariable Long jobId,
            @RequestParam boolean active) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(jobService.toggleJobStatus(user, jobId, active));
    }

    @DeleteMapping("/{jobId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<Void> deleteJob(
            Authentication authentication,
            @PathVariable Long jobId) {
        User user = userService.getCurrentUser(authentication.getName());
        jobService.deleteJob(user, jobId);
        return ResponseEntity.noContent().build();
    }
}
