package com.sharmitha.resumeanalyzer.analysis;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extracts candidate details and resume sections from plain resume text. */
@Component
public class ResumeParser {

    private static final Pattern EMAIL =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private static final Pattern PHONE =
            Pattern.compile("(?<!\\d)(?:\\+?\\d{1,3}[\\s-]?)?(?:\\(?\\d{2,5}\\)?[\\s-]?)?\\d{3,5}[\\s-]?\\d{4,5}(?!\\d)");

    private static final Pattern DEGREE = Pattern.compile(
            "\\b(B\\.?\\s?E\\b\\.?|B\\.?\\s?Tech|M\\.?\\s?E\\b\\.?|M\\.?\\s?Tech|B\\.?\\s?Sc|M\\.?\\s?Sc|BCA|MCA|MBA|B\\.?\\s?Com|Ph\\.?\\s?D"
                    + "|Bachelor(?:'s)?(?: of)?|Master(?:'s)?(?: of)?|Diploma)",
            Pattern.CASE_INSENSITIVE);

    private static final List<String> NAME_STOP_WORDS =
            List.of("resume", "curriculum vitae", "cv", "profile", "contact");

    public String extractEmail(String text) {
        Matcher m = EMAIL.matcher(text);
        return m.find() ? m.group() : null;
    }

    public String extractPhone(String text) {
        Matcher m = PHONE.matcher(text);
        while (m.find()) {
            String candidate = m.group().trim();
            int digits = candidate.replaceAll("\\D", "").length();
            if (digits >= 10 && digits <= 13) {
                return candidate;
            }
        }
        return null;
    }

    /** First short line that looks like a person's name. */
    public String extractName(String text) {
        for (String raw : text.split("\\r?\\n")) {
            String line = raw.trim();
            if (line.isEmpty()) {
                continue;
            }
            String lower = line.toLowerCase(Locale.ROOT);
            boolean looksLikeName = line.length() <= 50
                    && !line.contains("@")
                    && !line.matches(".*\\d.*")
                    && line.split("\\s+").length <= 5
                    && NAME_STOP_WORDS.stream().noneMatch(lower::equals);
            if (looksLikeName) {
                return line;
            }
        }
        return null;
    }

    /** The line containing the first recognised degree, e.g. "B.E. Electronics and Communication Engineering". */
    public String extractEducation(String text) {
        for (String raw : text.split("\\r?\\n")) {
            String line = raw.trim();
            if (DEGREE.matcher(line).find()) {
                return line.length() > 150 ? line.substring(0, 150) : line;
            }
        }
        return null;
    }

    public boolean hasSection(String text, String... headings) {
        for (String heading : headings) {
            Pattern p = Pattern.compile("(?im)^\\s*" + heading + "\\b");
            if (p.matcher(text).find()) {
                return true;
            }
        }
        return false;
    }
}
