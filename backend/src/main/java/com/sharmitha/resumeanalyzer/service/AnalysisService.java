package com.sharmitha.resumeanalyzer.service;

import com.sharmitha.resumeanalyzer.analysis.ResumeAnalyzer;
import com.sharmitha.resumeanalyzer.dto.AnalysisResponse;
import com.sharmitha.resumeanalyzer.entity.Analysis;
import com.sharmitha.resumeanalyzer.exception.InvalidFileException;
import com.sharmitha.resumeanalyzer.exception.ResourceNotFoundException;
import com.sharmitha.resumeanalyzer.repository.AnalysisRepository;
import com.sharmitha.resumeanalyzer.util.PDFUtil;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@Service
public class AnalysisService {

    private static final String LIST_SEPARATOR = " | ";

    private final AnalysisRepository analysisRepository;
    private final ResumeAnalyzer resumeAnalyzer;

    public AnalysisService(AnalysisRepository analysisRepository, ResumeAnalyzer resumeAnalyzer) {
        this.analysisRepository = analysisRepository;
        this.resumeAnalyzer = resumeAnalyzer;
    }

    /**
     * Analyzes a resume PDF against a job description given either as a PDF or as pasted text.
     */
    public AnalysisResponse analyzeResume(MultipartFile resumeFile,
                                          MultipartFile jobDescriptionFile,
                                          String jobDescriptionText) {

        String resumeText = PDFUtil.extractText(resumeFile, "Resume");

        String jobText;
        if (jobDescriptionFile != null && !jobDescriptionFile.isEmpty()) {
            jobText = PDFUtil.extractText(jobDescriptionFile, "Job description");
        } else if (jobDescriptionText != null && !jobDescriptionText.isBlank()) {
            jobText = jobDescriptionText;
        } else {
            throw new InvalidFileException("Please upload a job description PDF or paste the job description text.");
        }

        AnalysisResponse response = resumeAnalyzer.analyze(resumeText, jobText);
        Analysis saved = analysisRepository.save(toEntity(response));
        response.setId(saved.getId());
        response.setCreatedAt(saved.getCreatedAt());
        return response;
    }

    public List<AnalysisResponse> getAnalysisHistory() {
        return analysisRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream().map(AnalysisService::toResponse).toList();
    }

    public AnalysisResponse getAnalysisById(Long id) {
        return analysisRepository.findById(id)
                .map(AnalysisService::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis " + id + " not found"));
    }

    public void deleteAnalysis(Long id) {
        if (!analysisRepository.existsById(id)) {
            throw new ResourceNotFoundException("Analysis " + id + " not found");
        }
        analysisRepository.deleteById(id);
    }

    private static Analysis toEntity(AnalysisResponse r) {
        Analysis a = new Analysis();
        a.setCandidateName(r.getCandidateName());
        a.setEmail(r.getEmail());
        a.setPhone(r.getPhone());
        a.setEducation(r.getEducation());
        a.setResumeScore(r.getResumeScore());
        a.setAtsScore(r.getAtsScore());
        a.setJobMatchPercentage(r.getJobMatchPercentage());
        a.setSkills(join(r.getSkills()));
        a.setMatchedSkills(join(r.getMatchedSkills()));
        a.setMissingSkills(join(r.getMissingSkills()));
        a.setStrengths(join(r.getStrengths()));
        a.setSuggestions(join(r.getSuggestions()));
        return a;
    }

    private static AnalysisResponse toResponse(Analysis a) {
        AnalysisResponse r = new AnalysisResponse();
        r.setId(a.getId());
        r.setCreatedAt(a.getCreatedAt());
        r.setCandidateName(a.getCandidateName());
        r.setEmail(a.getEmail());
        r.setPhone(a.getPhone());
        r.setEducation(a.getEducation());
        r.setResumeScore(a.getResumeScore());
        r.setAtsScore(a.getAtsScore());
        r.setJobMatchPercentage(a.getJobMatchPercentage());
        r.setSkills(split(a.getSkills()));
        r.setMatchedSkills(split(a.getMatchedSkills()));
        r.setMissingSkills(split(a.getMissingSkills()));
        r.setStrengths(split(a.getStrengths()));
        r.setSuggestions(split(a.getSuggestions()));
        return r;
    }

    private static String join(List<String> values) {
        return values == null ? "" : String.join(LIST_SEPARATOR, values);
    }

    private static List<String> split(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        // Older rows were stored comma-separated
        String separator = value.contains("|") ? "\\s*\\|\\s*" : "\\s*,\\s*";
        return Arrays.stream(value.split(separator)).filter(s -> !s.isBlank()).toList();
    }
}
