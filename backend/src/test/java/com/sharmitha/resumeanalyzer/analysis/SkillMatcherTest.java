package com.sharmitha.resumeanalyzer.analysis;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SkillMatcherTest {

    private final SkillMatcher matcher = new SkillMatcher();

    @Test
    void javaScriptDoesNotCountAsJava() {
        assertThat(matcher.findSkills("Built a site in JavaScript")).contains("JavaScript").doesNotContain("Java");
    }

    @Test
    void gitHubDoesNotCountAsGitAndMySqlNotAsSql() {
        List<String> skills = matcher.findSkills("Projects hosted on GitHub, data in MySQL");
        assertThat(skills).contains("GitHub", "MySQL").doesNotContain("Git", "SQL");
    }

    @Test
    void letterCOnlyMatchesTheLanguage() {
        assertThat(matcher.findSkills("Experienced communicator, accurate and concise")).doesNotContain("C");
        assertThat(matcher.findSkills("Languages: C, C++, Python")).contains("C", "C++", "Python");
    }

    @Test
    void recognisesAliases() {
        assertThat(matcher.findSkills("ReactJS, NodeJS, SpringBoot, RESTful APIs, k8s"))
                .contains("React", "Node.js", "Spring Boot", "REST API", "Kubernetes");
    }

    @Test
    void commonWordsAreNotSkills() {
        assertThat(matcher.findSkills("I want to express interest; the rest is history. Go team!"))
                .doesNotContain("Express.js", "REST API", "Go");
    }
}
