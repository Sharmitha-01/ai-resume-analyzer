package com.sharmitha.resumeanalyzer.controller;

import com.sharmitha.resumeanalyzer.dto.JobDescriptionResponse;
import com.sharmitha.resumeanalyzer.service.JobDescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/job")
public class JobDescriptionController {

    @Autowired
    private JobDescriptionService jobDescriptionService;

    @PostMapping("/upload")
    public JobDescriptionResponse uploadJobDescription(
            @RequestParam("file") MultipartFile file) {

        return jobDescriptionService.analyzeJobDescription(file);
    }
}