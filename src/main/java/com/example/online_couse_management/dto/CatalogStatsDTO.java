package com.example.online_couse_management.dto;

public class CatalogStatsDTO {
    private long totalCourses;
    private long totalLessons;
    private long totalStudents;
    private long totalEnrollments;
    private long completedEnrollments;
    private double averageScore;

    public CatalogStatsDTO() {
    }

    public CatalogStatsDTO(long totalCourses, long totalLessons, long totalStudents,
                           long totalEnrollments, long completedEnrollments, double averageScore) {
        this.totalCourses = totalCourses;
        this.totalLessons = totalLessons;
        this.totalStudents = totalStudents;
        this.totalEnrollments = totalEnrollments;
        this.completedEnrollments = completedEnrollments;
        this.averageScore = averageScore;
    }

    public long getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(long totalCourses) {
        this.totalCourses = totalCourses;
    }

    public long getTotalLessons() {
        return totalLessons;
    }

    public void setTotalLessons(long totalLessons) {
        this.totalLessons = totalLessons;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalEnrollments() {
        return totalEnrollments;
    }

    public void setTotalEnrollments(long totalEnrollments) {
        this.totalEnrollments = totalEnrollments;
    }

    public long getCompletedEnrollments() {
        return completedEnrollments;
    }

    public void setCompletedEnrollments(long completedEnrollments) {
        this.completedEnrollments = completedEnrollments;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }
}
