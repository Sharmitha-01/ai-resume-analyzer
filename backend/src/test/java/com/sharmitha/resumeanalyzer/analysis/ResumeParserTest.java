package com.sharmitha.resumeanalyzer.analysis;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResumeParserTest {

    private final ResumeParser parser = new ResumeParser();

    private static final String RESUME = """
            RESUME
            Priya Raman
            priya.raman@example.com | +91 98765 43210
            EDUCATION
            B.Tech Information Technology, 2025 - CGPA 8.5
            SKILLS
            Java, SQL
            """;

    @Test
    void extractsContactDetails() {
        assertThat(parser.extractName(RESUME)).isEqualTo("Priya Raman");
        assertThat(parser.extractEmail(RESUME)).isEqualTo("priya.raman@example.com");
        assertThat(parser.extractPhone(RESUME)).isEqualTo("+91 98765 43210");
    }

    @Test
    void extractsEducationLineInsteadOfHardcodedDegree() {
        assertThat(parser.extractEducation(RESUME)).isEqualTo("B.Tech Information Technology, 2025 - CGPA 8.5");
    }

    @Test
    void detectsSections() {
        assertThat(parser.hasSection(RESUME, "skills")).isTrue();
        assertThat(parser.hasSection(RESUME, "projects?")).isFalse();
    }
}
