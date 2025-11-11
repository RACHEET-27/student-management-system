package com.example.sms.dto;

import com.example.sms.domain.StudentStatus;

import java.time.LocalDate;

/**
 * DTO used when creating a new student.
 */
public class StudentCreateDTO {

    private String rollNumber;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private StudentStatus status;

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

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

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public StudentStatus getStatus() {
        return status;
    }

    public void setStatus(StudentStatus status) {
        this.status = status;
    }
}
