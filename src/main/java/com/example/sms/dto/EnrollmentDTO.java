package com.example.sms.dto;

import com.example.sms.domain.Grade;

import java.time.Instant;
import java.util.UUID;

/**
 * Read model for enrollments.
 */
public class EnrollmentDTO {

    private UUID id;
    private UUID studentId;
    private UUID courseId;
    private String term;
    private Integer score;
    private Grade letterGrade;
    private Instant createdAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getStudentId() {
        return studentId;
    }

    public void setStudentId(UUID studentId) {
        this.studentId = studentId;
    }

    public UUID getCourseId() {
        return courseId;
    }

    public void setCourseId(UUID courseId) {
        this.courseId = courseId;
    }

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Grade getLetterGrade() {
        return letterGrade;
    }

    public void setLetterGrade(Grade letterGrade) {
        this.letterGrade = letterGrade;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
