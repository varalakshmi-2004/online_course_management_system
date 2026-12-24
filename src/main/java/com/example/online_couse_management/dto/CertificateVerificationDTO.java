package com.example.online_couse_management.dto;

import java.time.LocalDate;

public class CertificateVerificationDTO {
    private boolean valid;
    private String verificationCode;
    private String studentName;
    private String courseTitle;
    private String instructorName;
    private LocalDate issuedDate;
    private Double score;
    private String grade;

    public CertificateVerificationDTO() {
    }

    public CertificateVerificationDTO(boolean valid, String verificationCode, String studentName,
                                      String courseTitle, String instructorName, LocalDate issuedDate,
                                      Double score, String grade) {
        this.valid = valid;
        this.verificationCode = verificationCode;
        this.studentName = studentName;
        this.courseTitle = courseTitle;
        this.instructorName = instructorName;
        this.issuedDate = issuedDate;
        this.score = score;
        this.grade = grade;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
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
}
