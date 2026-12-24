package com.example.online_couse_management.dto;

import java.util.Map;

public class QuizSubmissionRequest {

    // Preferred multi-question format: questionId -> selected option ("A"/"B"/"C"/"D")
    private Map<Long, String> answers;

    // Legacy single-question fallback
    private String selectedOption;

    public QuizSubmissionRequest() {
    }

    public QuizSubmissionRequest(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public QuizSubmissionRequest(Map<Long, String> answers) {
        this.answers = answers;
    }

    public Map<Long, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }
}
