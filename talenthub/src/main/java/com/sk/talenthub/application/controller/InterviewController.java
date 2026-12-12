package com.sk.talenthub.application.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.application.dto.InterviewResponse;
import com.sk.talenthub.application.dto.ScheduleInterviewRequest;
import com.sk.talenthub.application.dto.UpdateInterviewRequest;
import com.sk.talenthub.application.service.InterviewService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/interviews")
public class InterviewController {

    private final InterviewService interviewService;
    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<InterviewResponse> scheduleInterview(
            Authentication authentication,
            @Valid @RequestBody ScheduleInterviewRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.scheduleInterview(user, request));
    }

    @PutMapping("/{interviewId}/reschedule")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<InterviewResponse> rescheduleInterview(
            Authentication authentication,
            @PathVariable Long interviewId,
            @Valid @RequestBody UpdateInterviewRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(interviewService.rescheduleInterview(user, interviewId, request));
    }

    @PatchMapping("/{interviewId}/complete")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<InterviewResponse> completeInterview(
            Authentication authentication,
            @PathVariable Long interviewId,
            @RequestBody(required = false) Map<String, String> body) {
        User user = userService.getCurrentUser(authentication.getName());
        String feedback = body != null ? body.get("feedback") : null;
        return ResponseEntity.ok(interviewService.completeInterview(user, interviewId, feedback));
    }

    @PatchMapping("/{interviewId}/cancel")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<InterviewResponse> cancelInterview(
            Authentication authentication,
            @PathVariable Long interviewId,
            @RequestBody(required = false) Map<String, String> body) {
        User user = userService.getCurrentUser(authentication.getName());
        String reason = body != null ? body.getOrDefault("reason", "Cancelled by recruiter") : "Cancelled by recruiter";
        return ResponseEntity.ok(interviewService.cancelInterview(user, interviewId, reason));
    }

    @GetMapping("/{interviewId}")
    public ResponseEntity<InterviewResponse> getInterviewById(
            Authentication authentication,
            @PathVariable Long interviewId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(interviewService.getInterviewById(user, interviewId));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<List<InterviewResponse>> getInterviewsByApplication(
            Authentication authentication,
            @PathVariable Long applicationId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(interviewService.getInterviewsByApplication(user, applicationId));
    }

    @GetMapping("/recruiter/me")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'CEO', 'ADMIN')")
    public ResponseEntity<List<InterviewResponse>> getRecruiterInterviews(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(interviewService.getRecruiterInterviews(user));
    }

    @GetMapping("/candidate/me")
    public ResponseEntity<List<InterviewResponse>> getCandidateInterviews(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(interviewService.getCandidateInterviews(user));
    }
}
