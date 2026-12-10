package com.sharmitha.resumeanalyzer.analysis;

import com.sharmitha.resumeanalyzer.dto.AnalysisResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResumeAnalyzerTest {

    private final ResumeAnalyzer analyzer = new ResumeAnalyzer(new SkillMatcher(), new ResumeParser());

    private static final String RESUME = """
            Arun Kumar
            arun@example.com  9876543210
            linkedin.com/in/arun  github.com/arun
            EDUCATION
            B.E. Computer Science and Engineering
            SKILLS
            Java, Spring Boot, MySQL, Git, HTML, CSS
            PROJECTS
            Library management system with REST APIs - cut lookup time by 40%
            EXPERIENCE
            Software intern at Acme
            """;

    @Test
    void computesJobMatchFromRequiredSkills() {
        String job = "We need Java, Spring Boot, Docker and AWS developers.";
        AnalysisResponse r = analyzer.analyze(RESUME, job);

        assertThat(r.getMatchedSkills()).containsExactly("Java", "Spring Boot");
        assertThat(r.getMissingSkills()).containsExactly("Docker", "AWS");
        assertThat(r.getJobMatchPercentage()).isBetween(30, 70);
        assertThat(r.getSuggestions()).anyMatch(s -> s.contains("Docker"));
    }

    @Test
    void perfectSkillMatchScoresHigh() {
        AnalysisResponse r = analyzer.analyze(RESUME, "Java, Spring Boot, MySQL, Git");
        assertThat(r.getMissingSkills()).isEmpty();
        assertThat(r.getAtsScore()).isGreaterThanOrEqualTo(90);
        assertThat(r.getStrengths()).anyMatch(s -> s.startsWith("Strong match"));
    }

    @Test
    void scoresStayWithinZeroToHundred() {
        AnalysisResponse r = analyzer.analyze("x", "nothing relevant here");
        assertThat(r.getResumeScore()).isBetween(0, 100);
        assertThat(r.getAtsScore()).isBetween(0, 100);
        assertThat(r.getJobMatchPercentage()).isBetween(0, 100);
    }

    @Test
    void withoutJobDescriptionComparesAgainstInDemandSkills() {
        AnalysisResponse r = analyzer.analyze(RESUME, null);
        assertThat(r.getMatchedSkills()).contains("Java", "Spring Boot");
        assertThat(r.getMissingSkills()).contains("Docker", "AWS");
    }
}
