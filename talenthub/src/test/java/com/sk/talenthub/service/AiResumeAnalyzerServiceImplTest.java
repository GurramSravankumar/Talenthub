package com.sk.talenthub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.ByteArrayOutputStream;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.sk.talenthub.ai.dto.ResumeAnalysisResponse;
import com.sk.talenthub.ai.service.AiResumeAnalyzerServiceImpl;
import com.sk.talenthub.ai.service.PdfTextExtractor;
import com.sk.talenthub.company.repository.JobRepositroy;
import com.sk.talenthub.experience.repository.ResumeRepository;
import com.sk.talenthub.experience.serivce.FileStorageService;

import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class AiResumeAnalyzerServiceImplTest {

    @Mock private ResumeRepository resumeRepository;
    @Mock private JobRepositroy jobRepository;
    @Mock private FileStorageService fileStorageService;

    private final PdfTextExtractor pdfTextExtractor = new PdfTextExtractor();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void analyzeTextShouldCallOpenAiAndReturnScoreOutOf100() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        String openAiJsonResponse = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "{\\"score\\": 88, \\"summary\\": \\"Strong Java Spring Boot backend candidate.\\", \\"matchedSkills\\": [\\"Java\\", \\"Spring Boot\\", \\"MySQL\\"], \\"missingSkills\\": [\\"Kubernetes\\"], \\"strengths\\": [\\"Hibernate Level 2 Caching\\"], \\"improvementSuggestions\\": [\\"Add Kubernetes deployment examples\\"]}"
                      }
                    }
                  ]
                }
                """;

        server.expect(requestTo("https://api.openai.com/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-openai-key"))
                .andRespond(withSuccess(openAiJsonResponse, MediaType.APPLICATION_JSON));

        AiResumeAnalyzerServiceImpl service = new AiResumeAnalyzerServiceImpl(
                pdfTextExtractor,
                resumeRepository,
                jobRepository,
                fileStorageService,
                objectMapper,
                builder,
                "test-openai-key",
                "gpt-4o-mini",
                "https://api.openai.com/v1",
                false
        );

        ResumeAnalysisResponse result = service.analyzeText(
                "Java, Spring Boot, Hibernate Level 2 Caching, MySQL, JUnit",
                "Looking for Java Spring Boot developer with MySQL and Kubernetes"
        );

        server.verify();
        assertThat(result.getScore()).isEqualTo(88);
        assertThat(result.getAnalysisSource()).isEqualTo("OPENAI");
        assertThat(result.getMatchedSkills()).containsExactly("Java", "Spring Boot", "MySQL");
        assertThat(result.getMissingSkills()).containsExactly("Kubernetes");
    }

    @Test
    void analyzeUploadedPdfShouldExtractTextAndComputeFallbackScoreWhenApiKeyMissing() throws Exception {
        byte[] pdfBytes = createSamplePdf("Gurram Sravan Kumar - Java Spring Boot MySQL Hibernate Docker");
        MockMultipartFile pdfFile = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", pdfBytes);

        AiResumeAnalyzerServiceImpl service = new AiResumeAnalyzerServiceImpl(
                pdfTextExtractor,
                resumeRepository,
                jobRepository,
                fileStorageService,
                objectMapper,
                RestClient.builder(),
                "",
                "gpt-4o-mini",
                "https://api.openai.com/v1",
                true
        );

        ResumeAnalysisResponse result = service.analyzeUploadedResume(
                pdfFile,
                null,
                "Need Java, Spring Boot, MySQL, Docker, and Kubernetes"
        );

        assertThat(result.getAnalysisSource()).isEqualTo("LOCAL_FALLBACK");
        assertThat(result.getScore()).isBetween(60, 100);
        assertThat(result.getMatchedSkills()).contains("java", "spring boot", "mysql", "docker");
        assertThat(result.getMissingSkills()).contains("kubernetes");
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
