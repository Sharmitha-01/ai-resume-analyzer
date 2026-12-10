package com.sharmitha.resumeanalyzer.analysis;

import com.sharmitha.resumeanalyzer.dto.AnalysisResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Scores a resume against a job description.
 * <ul>
 *   <li><b>Job match</b> - share of the job's required skills found in the resume, blended with
 *       general keyword overlap.</li>
 *   <li><b>ATS score</b> - how parseable/complete the resume is for an applicant tracking system:
 *       contact details, standard sections and job keywords.</li>
 *   <li><b>Resume score</b> - overall resume strength independent of the job.</li>
 * </ul>
 */
@Component
public class ResumeAnalyzer {

    /** Skills commonly asked for in entry-level software roles; used when no job description is given. */
    static final List<String> IN_DEMAND_SKILLS =
            List.of("Java", "Spring Boot", "SQL", "Git", "REST API", "React", "Docker", "AWS");

    private static final Set<String> STOP_WORDS = Set.of(
            "about", "above", "after", "also", "and", "are", "being", "candidate", "candidates", "company",
            "could", "each", "experience", "from", "good", "have", "having", "into", "including", "knowledge",
            "least", "looking", "more", "must", "other", "role", "should", "skills", "strong", "such",
            "team", "than", "that", "their", "them", "then", "there", "these", "they", "this", "using",
            "well", "were", "what", "when", "which", "will", "with", "within", "work", "working", "would",
            "your", "years", "ability", "required", "requirements", "preferred", "responsibilities", "job");

    private final SkillMatcher skillMatcher;
    private final ResumeParser parser;

    public ResumeAnalyzer(SkillMatcher skillMatcher, ResumeParser parser) {
        this.skillMatcher = skillMatcher;
        this.parser = parser;
    }

    public AnalysisResponse analyze(String resumeText, String jobText) {
        boolean hasJob = jobText != null && !jobText.isBlank();
        String lower = resumeText.toLowerCase(Locale.ROOT);

        AnalysisResponse r = new AnalysisResponse();
        r.setCandidateName(parser.extractName(resumeText));
        r.setEmail(parser.extractEmail(resumeText));
        r.setPhone(parser.extractPhone(resumeText));
        r.setEducation(parser.extractEducation(resumeText));

        // ---- Skills ----
        List<String> resumeSkills = skillMatcher.findSkills(resumeText);
        List<String> requiredSkills = hasJob ? skillMatcher.findSkills(jobText) : IN_DEMAND_SKILLS;
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String skill : requiredSkills) {
            (resumeSkills.contains(skill) ? matched : missing).add(skill);
        }
        r.setSkills(resumeSkills);
        r.setMatchedSkills(matched);
        r.setMissingSkills(missing);

        // ---- Job match ----
        int skillMatch = requiredSkills.isEmpty() ? 0 : Math.round(matched.size() * 100f / requiredSkills.size());
        int jobMatch;
        if (!hasJob) {
            jobMatch = skillMatch;
        } else {
            int keywordOverlap = keywordOverlap(lower, jobText);
            jobMatch = requiredSkills.isEmpty()
                    ? keywordOverlap
                    : Math.round(skillMatch * 0.75f + keywordOverlap * 0.25f);
        }
        r.setJobMatchPercentage(clamp(jobMatch));

        // ---- Section detection ----
        boolean hasEducation = r.getEducation() != null || parser.hasSection(resumeText, "education", "academic");
        boolean hasSkillsSection = parser.hasSection(resumeText, "(technical )?skills", "core competencies");
        boolean hasProjects = parser.hasSection(resumeText, "(academic |personal )?projects?") || lower.contains("project");
        boolean hasExperience = parser.hasSection(resumeText, "(work |professional )?experience", "internships?", "employment")
                || lower.contains("intern");
        boolean hasCerts = parser.hasSection(resumeText, "certifications?", "achievements?", "awards?", "courses");
        boolean hasPublication = lower.contains("ieee") || lower.contains("publication") || lower.contains("published");
        boolean hasHackathon = lower.contains("hackathon");
        boolean hasCompetitive = lower.matches("(?s).*(leetcode|codechef|codeforces|hackerrank|hackerearth).*");
        boolean hasNumbers = resumeText.matches("(?s).*\\d+\\s?%.*") || resumeText.matches("(?s).*\\d+\\+.*");
        boolean hasLinks = lower.contains("linkedin") || lower.contains("github.com");
        int wordCount = resumeText.trim().split("\\s+").length;

        // ---- ATS score (contact 20 + sections 40 + keywords 40) ----
        int ats = 0;
        if (r.getEmail() != null) ats += 10;
        if (r.getPhone() != null) ats += 10;
        if (hasEducation) ats += 10;
        if (hasSkillsSection || resumeSkills.size() >= 5) ats += 10;
        if (hasProjects || hasExperience) ats += 15;
        if (hasCerts) ats += 5;
        ats += Math.round(skillMatch * 0.40f);
        r.setAtsScore(clamp(ats));

        // ---- Resume score ----
        int score = Math.min(resumeSkills.size() * 3, 30);
        if (hasEducation) score += 10;
        if (hasProjects) score += 20;
        if (hasExperience) score += 15;
        if (hasPublication) score += 10;
        if (hasHackathon) score += 5;
        if (hasCompetitive) score += 10;
        r.setResumeScore(clamp(score));

        // ---- Strengths ----
        List<String> strengths = new ArrayList<>();
        if (hasPublication) strengths.add("Research publication (e.g. IEEE paper)");
        if (hasExperience) strengths.add("Internship / work experience");
        if (hasProjects) strengths.add("Hands-on project experience");
        if (hasHackathon) strengths.add("Hackathon participation");
        if (hasCompetitive) strengths.add("Competitive programming profile");
        if (resumeSkills.size() >= 8) strengths.add("Broad technical skill set (" + resumeSkills.size() + " skills)");
        if (hasJob && !requiredSkills.isEmpty() && skillMatch >= 70)
            strengths.add("Strong match for this job (" + matched.size() + " of " + requiredSkills.size() + " required skills)");
        if (hasLinks) strengths.add("Includes LinkedIn / GitHub profile links");
        r.setStrengths(strengths);

        // ---- Suggestions ----
        Set<String> suggestions = new LinkedHashSet<>();
        for (String skill : missing) {
            suggestions.add(hasJob
                    ? "Add " + skill + " to your resume if you have used it, or learn it - the job asks for it."
                    : "Consider learning " + skill + " - it is in high demand for software roles.");
        }
        if (r.getEmail() == null || r.getPhone() == null)
            suggestions.add("Put your email and phone number at the top so recruiters and ATS can find them.");
        if (!hasSkillsSection) suggestions.add("Add a clearly titled \"Skills\" section - ATS systems look for it.");
        if (!hasProjects) suggestions.add("Add a Projects section describing what you built and the tech you used.");
        if (!hasExperience) suggestions.add("Include internships, freelance or volunteer experience if you have any.");
        if (!hasNumbers) suggestions.add("Quantify your impact with numbers (e.g. \"reduced load time by 30%\").");
        if (!hasLinks) suggestions.add("Add your LinkedIn and GitHub profile links.");
        if (wordCount < 200) suggestions.add("Your resume looks short - add more detail on projects and achievements.");
        if (wordCount > 1200) suggestions.add("Your resume is long - aim for 1-2 pages focused on relevant work.");
        r.setSuggestions(new ArrayList<>(suggestions));

        return r;
    }

    /** Percentage of distinct meaningful words from the job description that also appear in the resume. */
    int keywordOverlap(String resumeLower, String jobText) {
        Set<String> jobWords = new LinkedHashSet<>();
        for (String w : jobText.toLowerCase(Locale.ROOT).split("[^a-z0-9+#.]+")) {
            String word = w.replaceAll("^\\.+|\\.+$", "");
            if (word.length() > 3 && !STOP_WORDS.contains(word) && !word.matches("\\d+")) {
                jobWords.add(word);
            }
        }
        if (jobWords.isEmpty()) {
            return 0;
        }
        long found = jobWords.stream().filter(resumeLower::contains).count();
        return Math.round(found * 100f / jobWords.size());
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
