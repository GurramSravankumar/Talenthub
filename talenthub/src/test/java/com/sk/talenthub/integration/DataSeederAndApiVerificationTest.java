package com.sk.talenthub.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.sk.talenthub.ai.dto.ResumeAnalysisRequest;
import com.sk.talenthub.auth.dto.LoginRequest;

import jakarta.persistence.EntityManagerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class DataSeederAndApiVerificationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private EntityManagerFactory entityManagerFactory;

    @Test
    void seededUsersJobsManagerControlAndAiResumeAnalyzerWorkEndToEnd() throws Exception {
        try {
            runVerification();
        } finally {
            // Prevent Hibernate L2 Ehcache entries from leaking into subsequent @DataJpaTest runs in the same JVM
            entityManagerFactory.getCache().evictAll();
        }
    }

    private void runVerification() throws Exception {
        String adminToken = loginAndGetToken("gurramsravankr@gmail.com", "Sravan@9398");
        String managerToken = loginAndGetToken("sahida@gmail.com", "sahida@9398");
        String hrToken = loginAndGetToken("pavankalyan@gmail.com", "pavan@9398");
        String candidateToken = loginAndGetToken("aarav.sharma@gmail.com", "Aarav@9398");

        // Admin sees Trisul Pvt. Ltd.
        mockMvc.perform(get("/api/v1/companies/all")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'Trisul Pvt. Ltd.')]").exists());

        // HR Pavan Kalyan sees his 3 jobs (Java Developer, MERN Stack Developer, Data Analyst)
        MvcResult hrJobsRes = mockMvc.perform(get("/api/v1/jobs/my-posts")
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode hrJobs = objectMapper.readTree(hrJobsRes.getResponse().getContentAsString());
        assertThat(hrJobs.size()).isGreaterThanOrEqualTo(3);

        // Manager Sahida controls HR & sees all Trisul Pvt. Ltd. jobs and company interviews
        MvcResult mgrJobsRes = mockMvc.perform(get("/api/v1/jobs/my-posts")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode mgrJobs = objectMapper.readTree(mgrJobsRes.getResponse().getContentAsString());
        assertThat(mgrJobs.size()).isGreaterThanOrEqualTo(3);

        mockMvc.perform(get("/api/v1/interviews/recruiter/me")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));

        // Candidate Aarav views his resume and cannot delete a resume attached to an active application
        MvcResult resumesRes = mockMvc.perform(get("/api/v1/resumes/me")
                        .header("Authorization", "Bearer " + candidateToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode resumes = objectMapper.readTree(resumesRes.getResponse().getContentAsString());
        long resumeId = resumes.get(0).get("resumeId").asLong();

        mockMvc.perform(delete("/api/v1/resumes/" + resumeId)
                        .header("Authorization", "Bearer " + candidateToken))
                .andExpect(status().isBadRequest());

        // AI Resume Analyzer: test both /analyze (saved resumeId + jobId) and /upload (PDF multipart)
        long javaJobId = -1L;
        for (JsonNode job : hrJobs) {
            if ("Java Developer".equals(job.get("title").asString())) {
                javaJobId = job.get("jobId").asLong();
                break;
            }
        }
        assertThat(javaJobId).isPositive();

        ResumeAnalysisRequest aiReq = new ResumeAnalysisRequest();
        aiReq.setResumeId(resumeId);
        aiReq.setJobId(javaJobId);

        mockMvc.perform(post("/api/v1/ai/resume-analyzer/analyze")
                        .header("Authorization", "Bearer " + candidateToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aiReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").isNumber())
                .andExpect(jsonPath("$.matchedSkills").isArray());

        byte[] mernPdf = createSamplePdf(
                "Priya Nair MERN Stack Developer React Node.js Express.js MongoDB TypeScript REST API");
        MockMultipartFile pdfPart = new MockMultipartFile(
                "file", "mern-resume.pdf", "application/pdf", mernPdf);

        mockMvc.perform(multipart("/api/v1/ai/resume-analyzer/upload")
                        .file(pdfPart)
                        .param("jobDescription", "Looking for MERN Stack Developer with React, Node.js, MongoDB, Express.js, Docker")
                        .header("Authorization", "Bearer " + candidateToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").isNumber())
                .andExpect(jsonPath("$.matchedSkills").isArray())
                .andExpect(jsonPath("$.missingSkills").isArray());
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
