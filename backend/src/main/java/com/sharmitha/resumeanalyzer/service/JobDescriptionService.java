package com.sharmitha.resumeanalyzer.service;

import com.sharmitha.resumeanalyzer.analysis.SkillMatcher;
import com.sharmitha.resumeanalyzer.dto.JobDescriptionResponse;
import com.sharmitha.resumeanalyzer.util.PDFUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class JobDescriptionService {

    private final SkillMatcher skillMatcher;

    public JobDescriptionService(SkillMatcher skillMatcher) {
        this.skillMatcher = skillMatcher;
    }

    public JobDescriptionResponse analyzeJobDescription(MultipartFile file) {
        String jdText = PDFUtil.extractText(file, "Job description");
        JobDescriptionResponse response = new JobDescriptionResponse();
        response.setRequiredSkills(skillMatcher.findSkills(jdText));
        return response;
    }
}
