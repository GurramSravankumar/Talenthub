package com.sk.talenthub.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.sk.talenthub.ai.dto.ResumeAnalysisRequest;
import com.sk.talenthub.application.dto.ApplyJobRequest;
import com.sk.talenthub.application.dto.ScheduleInterviewRequest;
import com.sk.talenthub.application.dto.UpdateApplicationStageRequest;
import com.sk.talenthub.application.dto.UpdateInterviewRequest;
import com.sk.talenthub.application.enums.ApplicationStatus;
import com.sk.talenthub.application.enums.InterviewType;
import com.sk.talenthub.auth.dto.LoginRequest;
import com.sk.talenthub.auth.dto.RegisterRequest;
import com.sk.talenthub.company.dto.CreateCompanyRequest;
import com.sk.talenthub.company.dto.JobRequest;
import com.sk.talenthub.education.dto.CertificationRequest;
import com.sk.talenthub.education.dto.EducationRequest;
import com.sk.talenthub.experience.dto.ExperienceRequest;
import com.sk.talenthub.profile.dto.AddressRequest;
import com.sk.talenthub.profile.dto.ProfileRequest;
import com.sk.talenthub.profile.enums.AddressType;
import com.sk.talenthub.skill.dto.ProjectRequest;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.repository.UserRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class TalentHubEndToEndAndUrlTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private CacheManager cacheManager;

    @Test
    void fullEndToEndWorkflowWithCachingUrlSecurityAiAnalyzerAndInterviews() throws Exception {
        // 1. Seed Admin + Register Candidate and Recruiter Owner
        userRepository.save(User.builder()
                .email("admin@talenthub.com")
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .enabled(true)
                .build());

        registerUser("sravan.e2e@gmail.com", "Strong@123", Role.CANDIDATE);
        registerUser("founder.e2e@techcorp.com", "Strong@123", Role.CANDIDATE);

        String adminToken = loginAndGetToken("admin@talenthub.com", "Admin@123");
        String candToken = loginAndGetToken("sravan.e2e@gmail.com", "Strong@123");
        String founderToken = loginAndGetToken("founder.e2e@techcorp.com", "Strong@123");

        // Verify protected endpoints reject unauthenticated requests
        mockMvc.perform(get("/api/v1/candidates/me"))
                .andExpect(status().isUnauthorized());

        // 2. Candidate builds Profile, Address, Experience, Education, Certification, Skill, Project, Resume
        ProfileRequest profileReq = new ProfileRequest();
        profileReq.setFirstName("Sravan");
        profileReq.setLastName("Kumar");
        profileReq.setPhoneNumber("9398543230");
        profileReq.setHeadline("Java Spring Boot Backend Developer");
        profileReq.setSummary("B.Tech graduate skilled in Java, Spring Boot, Hibernate L2 Caching, MySQL, and JUnit.");

        mockMvc.perform(put("/api/v1/candidates/me/profile")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Sravan"));

        AddressRequest addressReq = new AddressRequest();
        addressReq.setType(AddressType.CURRENT);
        addressReq.setAddressLine1("BTM Layout");
        addressReq.setCity("Bengaluru");
        addressReq.setState("Karnataka");
        addressReq.setCountry("India");
        addressReq.setPostalCode("560076");

        mockMvc.perform(put("/api/v1/candidates/me/addresses")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addressReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Bengaluru"));

        ExperienceRequest expReq = new ExperienceRequest();
        expReq.setCompanyName("Zetheta Algorithms");
        expReq.setJobTitle("Backend Project Intern");
        expReq.setEmploymentType("INTERNSHIP");
        expReq.setStartDate(LocalDate.of(2025, 1, 1));
        expReq.setEndDate(LocalDate.of(2025, 6, 1));
        expReq.setCurrent(false);
        expReq.setLocation("Remote");

        mockMvc.perform(post("/api/v1/experiences")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(expReq)))
                .andExpect(status().isCreated());

        EducationRequest eduReq = new EducationRequest();
        eduReq.setSchoolName("Vaagdevi Institute of Technology and Science");
        eduReq.setDegree("B.Tech");
        eduReq.setFieldOfStudy("ECE");
        eduReq.setStartDate(LocalDate.of(2021, 8, 1));
        eduReq.setEndDate(LocalDate.of(2025, 4, 30));
        eduReq.setCurrent(false);

        mockMvc.perform(post("/api/v1/educations")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eduReq)))
                .andExpect(status().isCreated());

        CertificationRequest certReq = new CertificationRequest();
        certReq.setName("Oracle Java Foundations");
        certReq.setIssuingOrganization("Oracle");
        certReq.setIssueDate(LocalDate.of(2025, 5, 1));
        certReq.setDoesNotExpire(true);

        mockMvc.perform(post("/api/v1/certifications")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(certReq)))
                .andExpect(status().isCreated());

        MvcResult skillResult = mockMvc.perform(post("/api/v1/skills")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Spring Boot"))))
                .andExpect(status().isCreated())
                .andReturn();
        long skillId = objectMapper.readTree(skillResult.getResponse().getContentAsString()).get("skillId").asLong();

        mockMvc.perform(post("/api/v1/skills/me/" + skillId)
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk());

        ProjectRequest projReq = new ProjectRequest();
        projReq.setTitle("TalentHub");
        projReq.setDescription("Recruitment platform");
        projReq.setStartDate(LocalDate.of(2026, 1, 1));
        projReq.setOngoing(true);
        projReq.setSkillIds(List.of(skillId));

        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projReq)))
                .andExpect(status().isCreated());

        byte[] resumePdf = createSamplePdf(
                "Gurram Sravan Kumar Java Spring Boot Hibernate MySQL REST APIs JUnit Docker Git");
        MockMultipartFile resumePart = new MockMultipartFile(
                "file", "sravan-resume.pdf", "application/pdf", resumePdf);

        MvcResult resumeRes = mockMvc.perform(multipart("/api/v1/resumes")
                        .file(resumePart)
                        .param("title", "Sravan Java Resume")
                        .param("primaryResume", "true")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.primaryResume").value(true))
                .andReturn();
        long resumeId = objectMapper.readTree(resumeRes.getResponse().getContentAsString()).get("resumeId").asLong();

        mockMvc.perform(get("/api/v1/resumes/" + resumeId + "/file")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk());

        // 3. Company Request -> Admin Approval (promotes founder to HR Recruiter)
        CreateCompanyRequest companyReq = new CreateCompanyRequest();
        companyReq.setCompanyName("TechCorp Solutions");
        companyReq.setIndustry("Software");

        MvcResult compReqRes = mockMvc.perform(post("/api/v1/company-requests")
                        .header("Authorization", "Bearer " + founderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(companyReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        long compReqId = objectMapper.readTree(compReqRes.getResponse().getContentAsString()).get("id").asLong();

        // Candidate cannot approve company request -> 403 Forbidden
        mockMvc.perform(patch("/api/v1/company-requests/" + compReqId + "/approve")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/company-requests/" + compReqId + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // Re-login founder to get JWT with updated HR role
        String hrToken = loginAndGetToken("founder.e2e@techcorp.com", "Strong@123");

        // 4. HR Posts & Updates Job (Verify Spring Cache @Cacheable / @CachePut)
        JobRequest jobReq = new JobRequest();
        jobReq.setTitle("Java Backend Developer");
        jobReq.setDescription("Looking for Java, Spring Boot, Hibernate, MySQL, REST APIs, and Docker.");
        jobReq.setLocation("Bengaluru");
        jobReq.setEmploymentType("FULL_TIME");
        jobReq.setExperienceRequired("0-2 Years");
        jobReq.setApplicationDeadline(LocalDate.now().plusDays(30));

        MvcResult jobRes = mockMvc.perform(post("/api/v1/jobs")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long jobId = objectMapper.readTree(jobRes.getResponse().getContentAsString()).get("jobId").asLong();

        // Populate @Cacheable("jobs")
        mockMvc.perform(get("/api/v1/jobs/" + jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Backend Developer"));
        assertThat(cacheManager.getCache("jobs").get(jobId)).isNotNull();

        // Update job triggers @CachePut("jobs")
        jobReq.setTitle("Senior Java Backend Developer");
        mockMvc.perform(put("/api/v1/jobs/" + jobId)
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Senior Java Backend Developer"));
        assertThat(cacheManager.getCache("jobs").get(jobId)).isNotNull();

        // 5. AI Resume Analyzer (stored resumeId + jobId -> score out of 100)
        ResumeAnalysisRequest aiReq = new ResumeAnalysisRequest();
        aiReq.setResumeId(resumeId);
        aiReq.setJobId(jobId);

        mockMvc.perform(post("/api/v1/ai/resume-analyzer/analyze")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aiReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").isNumber());

        // 6. Candidate Applies -> Recruiter Tracks Stages -> Schedules & Completes Interview
        ApplyJobRequest applyReq = new ApplyJobRequest();
        applyReq.setJobId(jobId);
        applyReq.setResumeId(resumeId);
        applyReq.setCoverLetter("Ready to contribute to TechCorp");

        MvcResult appRes = mockMvc.perform(post("/api/v1/applications")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andReturn();
        long applicationId = objectMapper.readTree(appRes.getResponse().getContentAsString())
                .get("applicationId").asLong();

        UpdateApplicationStageRequest screeningReq = new UpdateApplicationStageRequest();
        screeningReq.setStatus(ApplicationStatus.SCREENING);
        screeningReq.setComment("Resume scored well in AI screening");

        mockMvc.perform(patch("/api/v1/applications/" + applicationId + "/stage")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(screeningReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SCREENING"));

        ScheduleInterviewRequest interviewReq = new ScheduleInterviewRequest();
        interviewReq.setApplicationId(applicationId);
        interviewReq.setType(InterviewType.TECHNICAL);
        interviewReq.setScheduledAt(LocalDateTime.now().plusDays(2));
        interviewReq.setMeetingLink("https://meet.google.com/talenthub-int");

        MvcResult intRes = mockMvc.perform(post("/api/v1/interviews")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(interviewReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andReturn();
        long interviewId = objectMapper.readTree(intRes.getResponse().getContentAsString())
                .get("interviewId").asLong();

        UpdateInterviewRequest rescheduleReq = new UpdateInterviewRequest();
        rescheduleReq.setScheduledAt(LocalDateTime.now().plusDays(3));
        mockMvc.perform(put("/api/v1/interviews/" + interviewId + "/reschedule")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rescheduleReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESCHEDULED"));

        mockMvc.perform(patch("/api/v1/interviews/" + interviewId + "/complete")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("feedback", "Strong Spring & SQL"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        UpdateApplicationStageRequest hiredReq = new UpdateApplicationStageRequest();
        hiredReq.setStatus(ApplicationStatus.HIRED);
        hiredReq.setComment("Offer accepted");
        mockMvc.perform(patch("/api/v1/applications/" + applicationId + "/stage")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hiredReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("HIRED"));

        // Verify Stage Tracking Timeline has APPLIED -> SCREENING -> INTERVIEW -> HIRED
        mockMvc.perform(get("/api/v1/applications/" + applicationId + "/stages")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].stage").value("APPLIED"))
                .andExpect(jsonPath("$[1].stage").value("SCREENING"))
                .andExpect(jsonPath("$[2].stage").value("INTERVIEW"))
                .andExpect(jsonPath("$[3].stage").value("HIRED"));

        // Verify Notifications delivered to candidate & mark first as read
        MvcResult notifRes = mockMvc.perform(get("/api/v1/notifications/me")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode notifs = objectMapper.readTree(notifRes.getResponse().getContentAsString());
        assertThat(notifs.size()).isGreaterThanOrEqualTo(3);

        long notifId = notifs.get(0).get("id").asLong();
        mockMvc.perform(patch("/api/v1/notifications/" + notifId + "/read")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isNoContent());

        // Cannot delete job with existing applications -> 400 Bad Request, deactivate instead
        mockMvc.perform(delete("/api/v1/jobs/" + jobId)
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/jobs/" + jobId + "/status")
                        .param("active", "false")
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        // Create a fresh job without applications, cache it, and delete it to verify @CacheEvict
        JobRequest tempJobReq = new JobRequest();
        tempJobReq.setTitle("Temp Job");
        tempJobReq.setDescription("Temporary job posting");
        tempJobReq.setLocation("Remote");
        tempJobReq.setEmploymentType("CONTRACT");
        tempJobReq.setExperienceRequired("1 Year");
        tempJobReq.setApplicationDeadline(LocalDate.now().plusDays(10));

        MvcResult tempJobRes = mockMvc.perform(post("/api/v1/jobs")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tempJobReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long tempJobId = objectMapper.readTree(tempJobRes.getResponse().getContentAsString()).get("jobId").asLong();

        mockMvc.perform(get("/api/v1/jobs/" + tempJobId))
                .andExpect(status().isOk());
        assertThat(cacheManager.getCache("jobs").get(tempJobId)).isNotNull();

        mockMvc.perform(delete("/api/v1/jobs/" + tempJobId)
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isNoContent());
        assertThat(cacheManager.getCache("jobs").get(tempJobId)).isNull();
    }

    private void registerUser(String email, String password, Role role) throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setEmail(email);
        req.setPassword(password);
        req.setRole(role);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(password);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asString();
    }

    private byte[] createSamplePdf(String text) throws Exception {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(50, 700);
                content.showText(text);
                content.endText();
            }
            doc.save(out);
            return out.toByteArray();
        }
    }
}
