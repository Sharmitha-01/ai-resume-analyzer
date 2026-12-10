package com.sharmitha.resumeanalyzer.controller;

import com.sharmitha.resumeanalyzer.dto.ResumeResponse;
import com.sharmitha.resumeanalyzer.entity.Resume;
import com.sharmitha.resumeanalyzer.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    // Test API
    @GetMapping("/test")
    public String testResumeAPI() {
        return "Resume API Working Successfully";
    }

    // Upload Resume
    @PostMapping("/upload")
    public ResumeResponse uploadResume(@RequestParam("file") MultipartFile file) {
        return resumeService.uploadResume(file);
    }

    // Get All Resume History
    @GetMapping("/history")
    public List<Resume> getResumeHistory() {
        return resumeService.getResumeHistory();
    }

    // Get Resume By ID
    @GetMapping("/history/{id}")
    public Resume getResumeById(@PathVariable Long id) {
        return resumeService.getResumeById(id);
    }

    // Delete Resume By ID
    @DeleteMapping("/history/{id}")
    public String deleteResume(@PathVariable Long id) {
        return resumeService.deleteResume(id);
    }
}