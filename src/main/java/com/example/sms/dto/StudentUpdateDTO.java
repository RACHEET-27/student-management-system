package com.example.sms.dto;

import com.example.sms.domain.StudentStatus;

/**
 * DTO used when updating an existing student.
 */
public class StudentUpdateDTO {

    private String fullName;
    private String email;
    private StudentStatus status;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public StudentStatus getStatus() {
        return status;
    }

    public void setStatus(StudentStatus status) {
        this.status = status;
    }
}
