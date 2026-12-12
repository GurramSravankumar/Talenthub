package com.sk.talenthub.ai.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sk.talenthub.ai.dto.ResumeAnalysisRequest;
import com.sk.talenthub.ai.dto.ResumeAnalysisResponse;
import com.sk.talenthub.ai.service.AiResumeAnalyzerService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/ai/resume-analyzer")
public class AiResumeAnalyzerController {

    private final AiResumeAnalyzerService aiResumeAnalyzerService;
    private final UserService userService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeAnalysisResponse> analyzeUploadedResume(
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) String jobDescription) {
        return ResponseEntity.ok(
                aiResumeAnalyzerService.analyzeUploadedResume(file, jobId, jobDescription)
        );
    }

    @PostMapping("/analyze")
    public ResponseEntity<ResumeAnalysisResponse> analyzeResume(
            Authentication authentication,
            @RequestBody ResumeAnalysisRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(aiResumeAnalyzerService.analyzeRequest(user, request));
    }
}
