package com.sk.talenthub.ai.service;

import org.springframework.web.multipart.MultipartFile;

import com.sk.talenthub.ai.dto.ResumeAnalysisRequest;
import com.sk.talenthub.ai.dto.ResumeAnalysisResponse;
import com.sk.talenthub.user.entity.User;

public interface AiResumeAnalyzerService {

    ResumeAnalysisResponse analyzeUploadedResume(MultipartFile file, Long jobId, String jobDescription);

    ResumeAnalysisResponse analyzeRequest(User user, ResumeAnalysisRequest request);

    ResumeAnalysisResponse analyzeText(String resumeText, String jobDescription);
}
