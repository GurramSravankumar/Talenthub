package com.sk.talenthub.experience.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.experience.dto.ResumeRequest;
import com.sk.talenthub.experience.dto.ResumeResponse;
import com.sk.talenthub.experience.serivce.ResumeService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final UserService userService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeResponse> uploadResume(
            Authentication authentication,
            @Valid @ModelAttribute ResumeRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.uploadResume(user, request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<ResumeResponse>> getMyResumes(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(resumeService.getMyResumes(user));
    }

    @GetMapping("/{resumeId}")
    public ResponseEntity<ResumeResponse> getResumeById(@PathVariable Long resumeId) {
        return ResponseEntity.ok(resumeService.getResumeById(resumeId));
    }

    @GetMapping("/{resumeId}/file")
    public ResponseEntity<Resource> downloadResumeFile(@PathVariable Long resumeId) {
        ResumeResponse metadata = resumeService.getResumeById(resumeId);
        Resource resource = resumeService.downloadResumeFile(resumeId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + metadata.getOriginalFileName() + "\"")
                .body(resource);
    }

    @PatchMapping("/{resumeId}/primary")
    public ResponseEntity<ResumeResponse> setPrimaryResume(
            Authentication authentication,
            @PathVariable Long resumeId) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(resumeService.setPrimaryResume(user, resumeId));
    }

    @DeleteMapping("/{resumeId}")
    public ResponseEntity<Void> deleteResume(
            Authentication authentication,
            @PathVariable Long resumeId) {
        User user = userService.getCurrentUser(authentication.getName());
        resumeService.deleteResume(user, resumeId);
        return ResponseEntity.noContent().build();
    }
}
