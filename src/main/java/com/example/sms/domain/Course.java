package com.example.sms.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain entity representing a course offering.
 */
public class Course {

    private UUID id;
    private String code;
    private String title;
    private int credits;
    private String instructor;
    private Instant createdAt;

    public Course() {
        // default constructor for JSON binding
    }

    public Course(UUID id, String code, String title, int credits, String instructor, Instant createdAt) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.instructor = instructor;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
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
        if (!(o instanceof Course course)) {
            return false;
        }
        return Objects.equals(id, course.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Course{" +
            "id=" + id +
            ", code='" + code + '\'' +
            ", title='" + title + '\'' +
            ", credits=" + credits +
            ", instructor='" + instructor + '\'' +
            '}';
    }
}
