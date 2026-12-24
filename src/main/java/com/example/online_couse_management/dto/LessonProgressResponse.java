package com.example.online_couse_management.dto;

import java.time.LocalDate;
import java.util.List;

public class LessonProgressResponse {
    private Long enrollmentId;
    private Integer progressPercentage;
    private String status;
    private LocalDate completionDate;
    private Double score;
    private String grade;
    private List<Long> completedLessonIds;
    private Integer correctCount;
    private Integer totalQuestions;
    private String certificateCode;

    public LessonProgressResponse() {
    }

    public LessonProgressResponse(Long enrollmentId, Integer progressPercentage, String status,
                                  LocalDate completionDate, Double score, String grade,
                                  List<Long> completedLessonIds) {
        this.enrollmentId = enrollmentId;
        this.progressPercentage = progressPercentage;
        this.status = status;
        this.completionDate = completionDate;
        this.score = score;
        this.grade = grade;
        this.completedLessonIds = completedLessonIds;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(Integer progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public List<Long> getCompletedLessonIds() {
        return completedLessonIds;
    }

    public void setCompletedLessonIds(List<Long> completedLessonIds) {
        this.completedLessonIds = completedLessonIds;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public String getCertificateCode() {
        return certificateCode;
    }

    public void setCertificateCode(String certificateCode) {
        this.certificateCode = certificateCode;
    }
}
