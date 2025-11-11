package com.example.sms.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain entity representing a student's enrollment in a course for a term.
 */
public class Enrollment {

    private UUID id;
    private UUID studentId;
    private UUID courseId;
    private String term;
    private Integer score;
    private Grade letterGrade;
    private Instant createdAt;

    public Enrollment() {
        // default constructor for JSON binding
    }

    public Enrollment(UUID id, UUID studentId, UUID courseId, String term, Integer score, Grade letterGrade,
                      Instant createdAt) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.term = term;
        this.score = score;
        this.letterGrade = letterGrade;
        this.createdAt = createdAt;
    }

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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Enrollment that)) {
            return false;
        }
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Enrollment{" +
            "id=" + id +
            ", studentId=" + studentId +
            ", courseId=" + courseId +
            ", term='" + term + '\'' +
            ", score=" + score +
            ", letterGrade=" + letterGrade +
            '}';
    }
}
