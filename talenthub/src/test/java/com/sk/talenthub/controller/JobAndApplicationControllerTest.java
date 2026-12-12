package com.sk.talenthub.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sk.talenthub.ai.controller.AiResumeAnalyzerController;
import com.sk.talenthub.ai.dto.ResumeAnalysisResponse;
import com.sk.talenthub.ai.service.AiResumeAnalyzerService;
import com.sk.talenthub.application.controller.ApplicationController;
import com.sk.talenthub.application.controller.InterviewController;
import com.sk.talenthub.application.dto.ApplicationResponse;
import com.sk.talenthub.application.dto.ApplyJobRequest;
import com.sk.talenthub.application.dto.InterviewResponse;
import com.sk.talenthub.application.dto.ScheduleInterviewRequest;
import com.sk.talenthub.application.dto.UpdateApplicationStageRequest;
import com.sk.talenthub.application.enums.ApplicationStatus;
import com.sk.talenthub.application.enums.InterviewStatus;
import com.sk.talenthub.application.enums.InterviewType;
import com.sk.talenthub.application.service.ApplicationService;
import com.sk.talenthub.application.service.InterviewService;
import com.sk.talenthub.auth.security.SecurityConfig;
import com.sk.talenthub.company.controller.JobController;
import com.sk.talenthub.company.dto.JobRequest;
import com.sk.talenthub.company.dto.JobResponse;
import com.sk.talenthub.company.service.JobService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.service.UserService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest({
        JobController.class,
        ApplicationController.class,
        InterviewController.class,
        AiResumeAnalyzerController.class
})
@Import(SecurityConfig.class)
class JobAndApplicationControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private JobService jobService;
    @MockitoBean private ApplicationService applicationService;
    @MockitoBean private InterviewService interviewService;
    @MockitoBean private AiResumeAnalyzerService aiResumeAnalyzerService;
    @MockitoBean private UserService userService;
    @MockitoBean private UserDetailsService userDetailsService;

    @Test
    void publicGetJobsShouldWorkWithoutAuthWhilePostJobRequiresHrRole() throws Exception {
        JobResponse job = new JobResponse(
                1L, 10L, "Acme", 20L, "Java Developer", "Spring Boot", "Bengaluru",
                "FULL_TIME", "0-2 yrs", LocalDate.now().plusDays(20), true,
                LocalDateTime.now(), LocalDateTime.now());
        when(jobService.getAllActiveJobs()).thenReturn(List.of(job));

        mockMvc.perform(get("/api/v1/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java Developer"));

        JobRequest createReq = new JobRequest();
        createReq.setTitle("Java Developer");
        createReq.setDescription("Spring Boot REST APIs");
        createReq.setLocation("Bengaluru");
        createReq.setEmploymentType("FULL_TIME");
        createReq.setExperienceRequired("0-2 yrs");
        createReq.setApplicationDeadline(LocalDate.now().plusDays(20));

        // Candidate cannot post a job -> 403 Forbidden
        mockMvc.perform(post("/api/v1/jobs")
                        .with(jwt().jwt(j -> j.subject("cand@gmail.com").claim("role", "CANDIDATE"))
                                .authorities(new SimpleGrantedAuthority("ROLE_CANDIDATE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isForbidden());

        // HR can post a job -> 201 Created
        User hr = User.builder().id(2L).email("hr@acme.com").role(Role.HR).build();
        when(userService.getCurrentUser("hr@acme.com")).thenReturn(hr);
        when(jobService.createJob(eq(hr), any(JobRequest.class))).thenReturn(job);

        mockMvc.perform(post("/api/v1/jobs")
                        .with(jwt().jwt(j -> j.subject("hr@acme.com").claim("role", "HR"))
                                .authorities(new SimpleGrantedAuthority("ROLE_HR")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobId").value(1));
    }

    @Test
    void applicationStageTrackingAndInterviewEndpointsShouldReturnExpectedResponses() throws Exception {
        User cand = User.builder().id(1L).email("cand@gmail.com").role(Role.CANDIDATE).build();
        User hr = User.builder().id(2L).email("hr@acme.com").role(Role.HR).build();

        ApplicationResponse appResp = new ApplicationResponse(
                100L, 1L, "Java Developer", "Acme", 5L, "Sravan Kumar", "cand@gmail.com",
                9L, "Primary", ApplicationStatus.APPLIED, "Cover letter",
                LocalDateTime.now(), LocalDateTime.now());

        when(userService.getCurrentUser("cand@gmail.com")).thenReturn(cand);
        when(applicationService.applyToJob(eq(cand), any(ApplyJobRequest.class))).thenReturn(appResp);

        ApplyJobRequest applyReq = new ApplyJobRequest();
        applyReq.setJobId(1L);
        applyReq.setResumeId(9L);

        mockMvc.perform(post("/api/v1/applications")
                        .with(jwt().jwt(j -> j.subject("cand@gmail.com").claim("role", "CANDIDATE"))
                                .authorities(new SimpleGrantedAuthority("ROLE_CANDIDATE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"));

        ApplicationResponse moved = new ApplicationResponse(
                100L, 1L, "Java Developer", "Acme", 5L, "Sravan Kumar", "cand@gmail.com",
                9L, "Primary", ApplicationStatus.SCREENING, "Cover letter",
                LocalDateTime.now(), LocalDateTime.now());

        when(userService.getCurrentUser("hr@acme.com")).thenReturn(hr);
        when(applicationService.updateApplicationStage(eq(hr), eq(100L), any(UpdateApplicationStageRequest.class)))
                .thenReturn(moved);

        UpdateApplicationStageRequest stageReq = new UpdateApplicationStageRequest();
        stageReq.setStatus(ApplicationStatus.SCREENING);
        stageReq.setComment("Shortlisted");

        mockMvc.perform(patch("/api/v1/applications/100/stage")
                        .with(jwt().jwt(j -> j.subject("hr@acme.com").claim("role", "HR"))
                                .authorities(new SimpleGrantedAuthority("ROLE_HR")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(stageReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SCREENING"));

        InterviewResponse interviewResp = new InterviewResponse(
                50L, 100L, "Java Developer", "Sravan Kumar", 20L, "hr@acme.com",
                InterviewType.TECHNICAL, InterviewStatus.SCHEDULED, LocalDateTime.now().plusDays(2),
                "https://meet.google.com/xyz", null, LocalDateTime.now(), LocalDateTime.now());

        when(interviewService.scheduleInterview(eq(hr), any(ScheduleInterviewRequest.class))).thenReturn(interviewResp);

        ScheduleInterviewRequest scheduleReq = new ScheduleInterviewRequest();
        scheduleReq.setApplicationId(100L);
        scheduleReq.setType(InterviewType.TECHNICAL);
        scheduleReq.setScheduledAt(LocalDateTime.now().plusDays(2));
        scheduleReq.setMeetingLink("https://meet.google.com/xyz");

        mockMvc.perform(post("/api/v1/interviews")
                        .with(jwt().jwt(j -> j.subject("hr@acme.com").claim("role", "HR"))
                                .authorities(new SimpleGrantedAuthority("ROLE_HR")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(scheduleReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("TECHNICAL"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    void aiResumeAnalyzerUploadUrlShouldReturnScoreOutOf100() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", "%PDF-1.4 dummy".getBytes());

        ResumeAnalysisResponse analysis = ResumeAnalysisResponse.builder()
                .score(85)
                .summary("Good match")
                .matchedSkills(List.of("Java", "Spring Boot"))
                .missingSkills(List.of("Docker"))
                .strengths(List.of("Backend APIs"))
                .improvementSuggestions(List.of("Add Docker"))
                .analysisSource("OPENAI")
                .build();

        when(aiResumeAnalyzerService.analyzeUploadedResume(any(), eq(1L), eq(null))).thenReturn(analysis);

        mockMvc.perform(multipart("/api/v1/ai/resume-analyzer/upload")
                        .file(file)
                        .param("jobId", "1")
                        .with(jwt().jwt(j -> j.subject("cand@gmail.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(85))
                .andExpect(jsonPath("$.analysisSource").value("OPENAI"));
    }
}
