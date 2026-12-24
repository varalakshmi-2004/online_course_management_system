package com.example.online_couse_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class QuizQuestionRequest {
    @NotBlank(message = "Question text is required.")
    private String questionText;

    @NotBlank(message = "Option A is required.")
    private String optionA;

    @NotBlank(message = "Option B is required.")
    private String optionB;

    private String optionC;
    private String optionD;

    @NotBlank(message = "Correct option is required.")
    @Pattern(regexp = "[ABCDabcd]", message = "Correct option must be A, B, C, or D.")
    private String correctOption;

    public QuizQuestionRequest() {
    }

    public QuizQuestionRequest(String questionText, String optionA, String optionB,
                               String optionC, String optionD, String correctOption) {
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getOptionA() {
        return optionA;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public String getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(String correctOption) {
        this.correctOption = correctOption;
    }
}
