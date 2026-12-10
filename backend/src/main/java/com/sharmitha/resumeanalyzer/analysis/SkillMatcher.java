package com.sharmitha.resumeanalyzer.analysis;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Detects known technical skills in free text.
 * <p>
 * Matching is whole-word, so "Java" does not match "JavaScript", "Git" does not match
 * "GitHub" and "C" does not match every word containing the letter c.
 */
@Component
public class SkillMatcher {

    private static final String BEFORE = "(?<![A-Za-z0-9+#.])";
    private static final String AFTER = "(?![A-Za-z0-9+#])";

    private final Map<String, Pattern> skills = new LinkedHashMap<>();

    public SkillMatcher() {
        // Languages
        add("Java", "java");
        add("Python", "python");
        add("C", true, "C");
        add("C++", "c\\+\\+", "cpp");
        add("C#", "c#", "c sharp");
        add("JavaScript", "javascript", "js", "es6");
        add("TypeScript", "typescript");
        add("Kotlin", "kotlin");
        add("Go", "golang");
        add("PHP", "php");
        add("Verilog", "verilog");
        add("MATLAB", "matlab");
        // Web
        add("HTML", "html5?");
        add("CSS", "css3?");
        add("Bootstrap", "bootstrap");
        add("Tailwind CSS", "tailwind(?: css)?");
        add("React", "react(?:\\.?js)?");
        add("Angular", "angular(?:js)?");
        add("Vue.js", "vue(?:\\.?js)?");
        add("Node.js", "node(?:\\.?js)?");
        add("Express.js", "express\\.?js");
        add("Next.js", "next\\.?js");
        add("REST API", "restful(?: apis?| services?)?", "rest (?:apis?|services?|web services?|endpoints?)");
        add("GraphQL", "graphql");
        // Java ecosystem
        add("Spring Boot", "spring ?boot");
        add("Spring", "spring(?! ?boot)(?: framework| mvc| security)?");
        add("Hibernate", "hibernate");
        add("JPA", "jpa");
        add("Maven", "maven");
        add("JUnit", "junit");
        add("Microservices", "micro-?services?");
        // Data
        add("SQL", "sql");
        add("MySQL", "mysql");
        add("PostgreSQL", "postgres(?:ql)?");
        add("MongoDB", "mongo(?:db)?");
        add("Oracle", "oracle(?: db)?");
        add("Redis", "redis");
        // DevOps / cloud
        add("Git", "git");
        add("GitHub", "github");
        add("Docker", "docker");
        add("Kubernetes", "kubernetes", "k8s");
        add("Jenkins", "jenkins");
        add("CI/CD", "ci ?/ ?cd", "continuous integration");
        add("AWS", "aws", "amazon web services");
        add("Azure", "azure");
        add("GCP", "gcp", "google cloud");
        add("Linux", "linux", "unix");
        // Tools
        add("Postman", "postman");
        add("VS Code", "vs ?code", "visual studio code");
        add("IntelliJ IDEA", "intellij(?: idea)?");
        add("Jira", "jira");
        // Data science / AI
        add("Machine Learning", "machine learning", "ml");
        add("Deep Learning", "deep learning");
        add("TensorFlow", "tensorflow");
        add("PyTorch", "pytorch");
        add("Pandas", "pandas");
        add("NumPy", "numpy");
        add("Data Structures", "data structures?", "dsa");
        add("Algorithms", "algorithms?");
        add("OOP", "oops?", "object[- ]oriented(?: programming)?");
        add("Agile", "agile", "scrum");
    }

    private void add(String name, String... aliases) {
        add(name, false, aliases);
    }

    private void add(String name, boolean caseSensitive, String... aliases) {
        String regex = BEFORE + "(?:" + String.join("|", aliases) + ")" + AFTER;
        skills.put(name, caseSensitive ? Pattern.compile(regex) : Pattern.compile(regex, Pattern.CASE_INSENSITIVE));
    }

    /** Returns the skills found in the text, in dictionary order. */
    public List<String> findSkills(String text) {
        List<String> found = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return found;
        }
        String normalized = text.replaceAll("\\s+", " ");
        skills.forEach((name, pattern) -> {
            if (pattern.matcher(normalized).find()) {
                found.add(name);
            }
        });
        return found;
    }
}
