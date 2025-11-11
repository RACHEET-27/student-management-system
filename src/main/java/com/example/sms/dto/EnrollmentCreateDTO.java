package com.example.sms.dto;

import java.util.UUID;

/**
 * DTO for creating an enrollment.
 */
public class EnrollmentCreateDTO {

    private UUID studentId;
    private UUID courseId;
    private String term;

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
}
