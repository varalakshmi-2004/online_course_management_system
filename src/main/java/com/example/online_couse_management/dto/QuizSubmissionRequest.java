package com.example.online_couse_management.dto;

import jakarta.validation.constraints.NotBlank;

public class QuizSubmissionRequest {

    @NotBlank(message = "Please select an answer choice.")
    private String selectedOption;

    public QuizSubmissionRequest() {
    }

    public QuizSubmissionRequest(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }
}
