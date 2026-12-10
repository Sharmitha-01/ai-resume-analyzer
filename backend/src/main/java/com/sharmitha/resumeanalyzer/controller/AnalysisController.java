package com.sharmitha.resumeanalyzer.controller;

import com.sharmitha.resumeanalyzer.dto.AnalysisResponse;
import com.sharmitha.resumeanalyzer.service.AnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /** Analyze a resume PDF against a job description PDF or pasted job description text. */
    @PostMapping("/analyze")
    public AnalysisResponse analyzeResume(
            @RequestParam("resume") MultipartFile resume,
            @RequestParam(value = "jobDescription", required = false) MultipartFile jobDescription,
            @RequestParam(value = "jobDescriptionText", required = false) String jobDescriptionText) {

        return analysisService.analyzeResume(resume, jobDescription, jobDescriptionText);
    }

    @GetMapping("/history")
    public List<AnalysisResponse> getHistory() {
        return analysisService.getAnalysisHistory();
    }

    @GetMapping("/{id}")
    public AnalysisResponse getAnalysisById(@PathVariable Long id) {
        return analysisService.getAnalysisById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnalysis(@PathVariable Long id) {
        analysisService.deleteAnalysis(id);
        return ResponseEntity.noContent().build();
    }
}
