package com.sharmitha.resumeanalyzer.dto;

import java.util.List;

public class JobDescriptionResponse {

    private List<String> requiredSkills;

    public JobDescriptionResponse() {
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<String> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }
}