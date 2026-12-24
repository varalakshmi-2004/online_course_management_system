package com.example.online_couse_management.dto;

import com.example.online_couse_management.entity.ContentType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CourseContentRequest {
    @NotBlank(message = "Material title is required.")
    @Size(max = 255, message = "Title must be at most 255 characters.")
    private String title;

    @NotNull(message = "Content type is required.")
    private ContentType contentType; // VIDEO, PDF, QUIZ

    @Size(max = 2000, message = "URL must be at most 2000 characters.")
    private String url;

    @Size(max = 1000, message = "Description must be at most 1000 characters.")
    private String description;

    private String quizQuestions;

    @Min(value = 1, message = "Duration must be at least 1 minute.")
    private Integer durationMinutes;

    @Min(value = 1, message = "Sequence number must be positive.")
    private Integer sequenceNumber;

    public CourseContentRequest() {
    }

    public CourseContentRequest(String title, ContentType contentType, String url, String description, String quizQuestions, Integer durationMinutes, Integer sequenceNumber) {
        this.title = title;
        this.contentType = contentType;
        this.url = url;
        this.description = description;
        this.quizQuestions = quizQuestions;
        this.durationMinutes = durationMinutes;
        this.sequenceNumber = sequenceNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ContentType getContentType() {
        return contentType;
    }

    public void setContentType(ContentType contentType) {
        this.contentType = contentType;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getQuizQuestions() {
        return quizQuestions;
    }

    public void setQuizQuestions(String quizQuestions) {
        this.quizQuestions = quizQuestions;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(Integer sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }
}
