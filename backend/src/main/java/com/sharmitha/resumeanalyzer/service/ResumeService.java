package com.sharmitha.resumeanalyzer.service;

import com.sharmitha.resumeanalyzer.analysis.ResumeAnalyzer;
import com.sharmitha.resumeanalyzer.dto.AnalysisResponse;
import com.sharmitha.resumeanalyzer.dto.ResumeResponse;
import com.sharmitha.resumeanalyzer.entity.Resume;
import com.sharmitha.resumeanalyzer.exception.ResourceNotFoundException;
import com.sharmitha.resumeanalyzer.repository.ResumeRepository;
import com.sharmitha.resumeanalyzer.util.PDFUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Resume-only analysis (no job description): compares against commonly requested skills. */
@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeAnalyzer resumeAnalyzer;

    public ResumeService(ResumeRepository resumeRepository, ResumeAnalyzer resumeAnalyzer) {
        this.resumeRepository = resumeRepository;
        this.resumeAnalyzer = resumeAnalyzer;
    }

    public ResumeResponse uploadResume(MultipartFile file) {
        String resumeText = PDFUtil.extractText(file, "Resume");
        AnalysisResponse a = resumeAnalyzer.analyze(resumeText, null);

        ResumeResponse response = new ResumeResponse();
        response.setCandidateName(a.getCandidateName());
        response.setEmail(a.getEmail());
        response.setPhone(a.getPhone());
        response.setEducation(a.getEducation());
        response.setSkills(a.getSkills());
        response.setResumeScore(a.getResumeScore());
        response.setStrengths(a.getStrengths());
        response.setMissingSkills(a.getMissingSkills());
        response.setSuggestions(a.getSuggestions());

        Resume resume = new Resume();
        resume.setCandidateName(response.getCandidateName());
        resume.setEmail(response.getEmail());
        resume.setPhone(response.getPhone());
        resume.setEducation(response.getEducation());
        resume.setSkills(String.join(", ", response.getSkills()));
        resume.setResumeScore(response.getResumeScore());
        resume.setStrengths(String.join(", ", response.getStrengths()));
        resume.setMissingSkills(String.join(", ", response.getMissingSkills()));
        resume.setSuggestions(String.join(" | ", response.getSuggestions()));
        resumeRepository.save(resume);

        return response;
    }

    public List<Resume> getResumeHistory() {
        return resumeRepository.findAll();
    }

    public Resume getResumeById(Long id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume " + id + " not found"));
    }

    public String deleteResume(Long id) {
        if (!resumeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Resume " + id + " not found");
        }
        resumeRepository.deleteById(id);
        return "Resume Deleted Successfully";
    }
}
