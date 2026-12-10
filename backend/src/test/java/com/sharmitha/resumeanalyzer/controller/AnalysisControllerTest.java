package com.sharmitha.resumeanalyzer.controller;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AnalysisControllerTest {

    @Autowired
    private MockMvc mvc;

    static byte[] pdf(String... lines) throws Exception {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                cs.setLeading(14);
                cs.newLineAtOffset(50, 720);
                for (String line : lines) {
                    cs.showText(line);
                    cs.newLine();
                }
                cs.endText();
            }
            doc.save(out);
            return out.toByteArray();
        }
    }

    private MockMultipartFile resume() throws Exception {
        return new MockMultipartFile("resume", "resume.pdf", "application/pdf",
                pdf("Meena S", "meena@example.com 9876543210", "EDUCATION",
                        "B.E. Electronics and Communication Engineering", "SKILLS", "Java, Spring Boot, MySQL",
                        "PROJECTS", "Resume analyzer web app"));
    }

    @Test
    void analyzesResumeAgainstPastedJobTextAndSavesHistory() throws Exception {
        String body = mvc.perform(multipart("/analysis/analyze").file(resume())
                        .param("jobDescriptionText", "Looking for Java, Spring Boot and Docker skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidateName").value("Meena S"))
                .andExpect(jsonPath("$.education").value("B.E. Electronics and Communication Engineering"))
                .andExpect(jsonPath("$.matchedSkills", containsInAnyOrder("Java", "Spring Boot")))
                .andExpect(jsonPath("$.missingSkills", contains("Docker")))
                .andExpect(jsonPath("$.jobMatchPercentage", greaterThan(0)))
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();

        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(get("/analysis/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missingSkills", contains("Docker")));
        mvc.perform(get("/analysis/history")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        mvc.perform(delete("/analysis/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/analysis/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void acceptsJobDescriptionPdf() throws Exception {
        MockMultipartFile jd = new MockMultipartFile("jobDescription", "jd.pdf", "application/pdf",
                pdf("Required: Java, AWS"));
        mvc.perform(multipart("/analysis/analyze").file(resume()).file(jd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missingSkills", contains("AWS")));
    }

    @Test
    void rejectsNonPdfWithClearMessage() throws Exception {
        MockMultipartFile txt = new MockMultipartFile("resume", "resume.txt", "text/plain", "hello".getBytes());
        mvc.perform(multipart("/analysis/analyze").file(txt).param("jobDescriptionText", "Java"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("PDF")));
    }

    @Test
    void requiresAJobDescription() throws Exception {
        mvc.perform(multipart("/analysis/analyze").file(resume()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("job description")));
    }
}
