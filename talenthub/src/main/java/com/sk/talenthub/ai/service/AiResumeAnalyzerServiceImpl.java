package com.sk.talenthub.ai.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import com.sk.talenthub.ai.dto.ResumeAnalysisRequest;
import com.sk.talenthub.ai.dto.ResumeAnalysisResponse;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.company.entity.Job;
import com.sk.talenthub.company.repository.JobRepositroy;
import com.sk.talenthub.experience.entity.Resume;
import com.sk.talenthub.experience.repository.ResumeRepository;
import com.sk.talenthub.experience.serivce.FileStorageService;
import com.sk.talenthub.user.entity.User;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
public class AiResumeAnalyzerServiceImpl implements AiResumeAnalyzerService {

    private static final List<String> COMMON_TECH_SKILLS = List.of(
            "java", "spring", "spring boot", "spring mvc", "spring data jpa", "spring security",
            "hibernate", "jpa", "mysql", "postgresql", "sql", "jdbc", "rest", "rest api",
            "microservices", "docker", "kubernetes", "git", "github", "maven", "gradle",
            "react", "reactjs", "javascript", "typescript", "html", "css", "jwt", "oauth2",
            "junit", "mockito", "redis", "kafka", "aws", "python", "openai", "caching"
    );

    private final PdfTextExtractor pdfTextExtractor;
    private final ResumeRepository resumeRepository;
    private final JobRepositroy jobRepository;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    private final String openAiApiKey;
    private final String openAiModel;
    private final boolean fallbackEnabled;

    public AiResumeAnalyzerServiceImpl(
            PdfTextExtractor pdfTextExtractor,
            ResumeRepository resumeRepository,
            JobRepositroy jobRepository,
            FileStorageService fileStorageService,
            ObjectMapper objectMapper,
            RestClient.Builder restClientBuilder,
            @Value("${app.openai.api-key:}") String openAiApiKey,
            @Value("${app.openai.model:gpt-4o-mini}") String openAiModel,
            @Value("${app.openai.base-url:https://api.openai.com/v1}") String openAiBaseUrl,
            @Value("${app.openai.fallback-enabled:true}") boolean fallbackEnabled) {
        this.pdfTextExtractor = pdfTextExtractor;
        this.resumeRepository = resumeRepository;
        this.jobRepository = jobRepository;
        this.fileStorageService = fileStorageService;
        this.objectMapper = objectMapper;
        this.openAiApiKey = openAiApiKey;
        this.openAiModel = openAiModel;
        this.fallbackEnabled = fallbackEnabled;
        this.restClient = restClientBuilder.baseUrl(openAiBaseUrl).build();
    }

    @Override
    public ResumeAnalysisResponse analyzeUploadedResume(MultipartFile file, Long jobId, String jobDescription) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Resume PDF file is required");
        }
        String resolvedJobDescription = resolveJobDescription(jobId, jobDescription);
        try {
            String resumeText = pdfTextExtractor.extractText(file.getBytes());
            return analyzeText(resumeText, resolvedJobDescription);
        } catch (IOException e) {
            throw new BusinessException("Unable to read uploaded resume file");
        }
    }

    @Override
    public ResumeAnalysisResponse analyzeRequest(User user, ResumeAnalysisRequest request) {
        String resolvedJobDescription = resolveJobDescription(request.getJobId(), request.getJobDescription());
        String resumeText = resolveResumeText(request);
        return analyzeText(resumeText, resolvedJobDescription);
    }

    @Override
    public ResumeAnalysisResponse analyzeText(String resumeText, String jobDescription) {
        if (resumeText == null || resumeText.isBlank()) {
            throw new BusinessException("Resume text cannot be empty");
        }
        if (jobDescription == null || jobDescription.isBlank()) {
            throw new BusinessException("Job description cannot be empty");
        }

        if (openAiApiKey != null && !openAiApiKey.isBlank()) {
            try {
                return callOpenAi(resumeText, jobDescription);
            } catch (Exception ex) {
                log.warn("OpenAI analysis failed: {}", ex.getMessage());
                if (!fallbackEnabled) {
                    throw new BusinessException("OpenAI resume analysis failed: " + ex.getMessage());
                }
            }
        } else if (!fallbackEnabled) {
            throw new BusinessException("OpenAI API key is not configured");
        }

        return localFallbackAnalysis(resumeText, jobDescription);
    }

    private ResumeAnalysisResponse callOpenAi(String resumeText, String jobDescription) {
        String systemPrompt = """
                You are an expert technical recruiter and ATS resume analyzer.
                Compare the candidate's resume with the job description and return ONLY a valid JSON object with fields:
                - score: integer between 0 and 100
                - summary: concise 2-3 sentence evaluation
                - matchedSkills: array of strings
                - missingSkills: array of strings
                - strengths: array of strings
                - improvementSuggestions: array of strings
                """;

        String userPrompt = "Job Description:\n" + jobDescription + "\n\nResume:\n" + resumeText;

        Map<String, Object> body = Map.of(
                "model", openAiModel,
                "temperature", 0.2,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        String responseBody = restClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + openAiApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        JsonNode root = objectMapper.readTree(responseBody);
        String content = root.path("choices").get(0).path("message").path("content").asString();
        JsonNode parsed = objectMapper.readTree(content);

        int rawScore = parsed.path("score").asInt(0);
        int boundedScore = Math.max(0, Math.min(100, rawScore));

        return ResumeAnalysisResponse.builder()
                .score(boundedScore)
                .summary(parsed.path("summary").asString("AI evaluation completed."))
                .matchedSkills(readStringArray(parsed.path("matchedSkills")))
                .missingSkills(readStringArray(parsed.path("missingSkills")))
                .strengths(readStringArray(parsed.path("strengths")))
                .improvementSuggestions(readStringArray(parsed.path("improvementSuggestions")))
                .analysisSource("OPENAI")
                .build();
    }

    private ResumeAnalysisResponse localFallbackAnalysis(String resumeText, String jobDescription) {
        String normalizedResume = resumeText.toLowerCase();
        String normalizedJob = jobDescription.toLowerCase();

        Set<String> requiredSkills = new LinkedHashSet<>();
        for (String skill : COMMON_TECH_SKILLS) {
            if (normalizedJob.contains(skill)) {
                requiredSkills.add(skill);
            }
        }

        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();
        for (String skill : requiredSkills) {
            if (normalizedResume.contains(skill)) {
                matchedSkills.add(skill);
            } else {
                missingSkills.add(skill);
            }
        }

        int score;
        if (!requiredSkills.isEmpty()) {
            score = (int) Math.round((matchedSkills.size() * 100.0) / requiredSkills.size());
        } else {
            Set<String> jdWords = Arrays.stream(normalizedJob.split("\\W+"))
                    .filter(w -> w.length() > 3)
                    .collect(Collectors.toSet());
            long hits = jdWords.stream().filter(normalizedResume::contains).count();
            score = jdWords.isEmpty() ? 50 : (int) Math.min(100, Math.round((hits * 100.0) / jdWords.size()));
        }

        List<String> strengths = new ArrayList<>();
        if (!matchedSkills.isEmpty()) {
            strengths.add("Strong alignment on core technologies: " + String.join(", ", matchedSkills));
        } else {
            strengths.add("Resume contains general technical background.");
        }

        List<String> suggestions = new ArrayList<>();
        if (!missingSkills.isEmpty()) {
            suggestions.add("Add experience or projects demonstrating: " + String.join(", ", missingSkills));
        }
        suggestions.add("Quantify project achievements and highlight backend/API metrics.");

        String summary = "Fallback ATS analysis completed with a match score of " + score
                + "/100 (" + matchedSkills.size() + " matched skills, " + missingSkills.size() + " missing skills).";

        return ResumeAnalysisResponse.builder()
                .score(score)
                .summary(summary)
                .matchedSkills(matchedSkills)
                .missingSkills(missingSkills)
                .strengths(strengths)
                .improvementSuggestions(suggestions)
                .analysisSource("LOCAL_FALLBACK")
                .build();
    }

    private String resolveJobDescription(Long jobId, String jobDescription) {
        if (jobDescription != null && !jobDescription.isBlank()) {
            return jobDescription;
        }
        if (jobId != null) {
            Job job = jobRepository.findById(jobId)
                    .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
            return job.getTitle() + "\n" + job.getDescription() + "\nExperience Required: " + job.getExperienceRequired();
        }
        throw new BusinessException("Either jobId or jobDescription must be provided");
    }

    private String resolveResumeText(ResumeAnalysisRequest request) {
        if (request.getResumeText() != null && !request.getResumeText().isBlank()) {
            return request.getResumeText();
        }
        if (request.getResumeId() != null) {
            Resume resume = resumeRepository.findById(request.getResumeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + request.getResumeId()));
            byte[] pdfBytes = fileStorageService.loadBytes(resume.getFileKey());
            return pdfTextExtractor.extractText(pdfBytes);
        }
        throw new BusinessException("Either resumeId or resumeText must be provided");
    }

    private List<String> readStringArray(JsonNode arrayNode) {
        List<String> items = new ArrayList<>();
        if (arrayNode != null && arrayNode.isArray()) {
            for (JsonNode item : arrayNode) {
                items.add(item.asString());
            }
        }
        return items;
    }
}
