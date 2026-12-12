package com.sk.talenthub.recruiter.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.recruiter.dto.RecruiterResponse;
import com.sk.talenthub.recruiter.service.RecruiterService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/recruiters")
public class RecruiterController {

    private final RecruiterService recruiterService;
    private final UserService userService;

    @PostMapping("/join/{companyId}")
    public ResponseEntity<RecruiterResponse> requestJoinCompany(
            Authentication authentication,
            @PathVariable Long companyId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recruiterService.requestJoinCompany(user, companyId));
    }

    @PatchMapping("/{recruiterId}/approve")
    public ResponseEntity<RecruiterResponse> approveRecruiter(
            Authentication authentication,
            @PathVariable Long recruiterId) {
        User approver = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(recruiterService.approveRecruiter(approver, recruiterId));
    }

    @GetMapping("/me")
    public ResponseEntity<RecruiterResponse> getMyRecruiterProfile(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(recruiterService.getMyRecruiterProfile(user));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<RecruiterResponse>> getCompanyRecruiters(@PathVariable Long companyId) {
        return ResponseEntity.ok(recruiterService.getCompanyRecruiters(companyId));
    }
}
