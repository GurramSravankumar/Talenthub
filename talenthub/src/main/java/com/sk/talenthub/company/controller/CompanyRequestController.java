package com.sk.talenthub.company.controller;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.company.dto.CompanyRequestResponse;
import com.sk.talenthub.company.dto.CreateCompanyRequest;
import com.sk.talenthub.company.service.CompanyRequestService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/company-requests")
public class CompanyRequestController {

    private final CompanyRequestService companyRequestService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<CompanyRequestResponse> createRequest(
            Authentication authentication,
            @Valid @RequestBody CreateCompanyRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(companyRequestService.createRequest(user, request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<CompanyRequestResponse>> getMyRequests(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(companyRequestService.getMyRequests(user));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CompanyRequestResponse>> getPendingRequests() {
        return ResponseEntity.ok(companyRequestService.getPendingRequests());
    }

    @PatchMapping("/{requestId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CompanyRequestResponse> approveRequest(
            Authentication authentication,
            @PathVariable Long requestId) {
        User admin = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(companyRequestService.approveRequest(admin, requestId));
    }

    @PatchMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CompanyRequestResponse> rejectRequest(
            Authentication authentication,
            @PathVariable Long requestId,
            @RequestBody(required = false) Map<String, String> body) {
        User admin = userService.getCurrentUser(authentication.getName());
        String reason = body != null ? body.getOrDefault("reason", "Rejected by admin") : "Rejected by admin";
        return ResponseEntity.ok(companyRequestService.rejectRequest(admin, requestId, reason));
    }
}
