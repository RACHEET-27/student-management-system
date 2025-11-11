package com.example.sms.util;

import com.example.sms.domain.Enrollment;
import com.example.sms.domain.Grade;
import com.example.sms.domain.Student;
import com.example.sms.domain.StudentStatus;
import com.example.sms.domain.Course;
import com.example.sms.exception.InvalidDataException;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Centralised validation utility for domain objects.
 */
public final class InputValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", Pattern.CASE_INSENSITIVE);
    private static final Pattern COURSE_CODE_PATTERN = Pattern.compile("[A-Z]{2,6}-\\d{3}");
    private static final Pattern TERM_PATTERN = Pattern.compile("\\d{4}-(Spring|Summer|Fall|Winter)");

    private InputValidator() {
    }

    public static void validateStudent(Student student) {
        Objects.requireNonNull(student, "student");
        validateRollNumber(student.getRollNumber());
        validateFullName(student.getFullName());
        validateEmail(student.getEmail());
        validateDateOfBirth(student.getDateOfBirth());
        if (student.getStatus() == null) {
            student.setStatus(StudentStatus.ENROLLED);
        }
    }

    public static void validateStudentUpdate(Student student) {
        Objects.requireNonNull(student, "student");
        if (student.getFullName() != null) {
            validateFullName(student.getFullName());
        }
        if (student.getEmail() != null) {
            validateEmail(student.getEmail());
        }
        if (student.getDateOfBirth() != null) {
            validateDateOfBirth(student.getDateOfBirth());
        }
    }

    public static void validateCourse(Course course) {
        Objects.requireNonNull(course, "course");
        if (course.getCode() == null || !COURSE_CODE_PATTERN.matcher(course.getCode()).matches()) {
            throw new InvalidDataException("Course code must match pattern [A-Z]{2,6}-\\d{3}.");
        }
        if (course.getCredits() < 1 || course.getCredits() > 6) {
            throw new InvalidDataException("Course credits must be between 1 and 6.");
        }
        if (course.getTitle() == null || course.getTitle().isBlank()) {
            throw new InvalidDataException("Course title cannot be blank.");
        }
        if (course.getInstructor() == null || course.getInstructor().isBlank()) {
            throw new InvalidDataException("Course instructor cannot be blank.");
        }
    }

    public static void validateCourseUpdate(Course course) {
        Objects.requireNonNull(course, "course");
        if (course.getTitle() != null && course.getTitle().isBlank()) {
            throw new InvalidDataException("Course title cannot be blank.");
        }
        if (course.getCredits() != 0 && (course.getCredits() < 1 || course.getCredits() > 6)) {
            throw new InvalidDataException("Course credits must be between 1 and 6.");
        }
        if (course.getInstructor() != null && course.getInstructor().isBlank()) {
            throw new InvalidDataException("Course instructor cannot be blank.");
        }
    }

    public static void validateEnrollment(Enrollment enrollment) {
        Objects.requireNonNull(enrollment, "enrollment");
        if (enrollment.getTerm() == null || !TERM_PATTERN.matcher(enrollment.getTerm()).matches()) {
            throw new InvalidDataException("Enrollment term must match YYYY-(Spring|Summer|Fall|Winter).");
        }
        if (enrollment.getScore() != null) {
            validateScore(enrollment.getScore());
        }
    }

    public static void validateScore(int score) {
        if (score < 0 || score > 100) {
            throw new InvalidDataException("Score must be between 0 and 100.");
        }
    }

    public static void ensureGradeMatchesScore(Integer score, Grade grade, Grade expected) {
        if (score != null && grade != expected) {
            throw new InvalidDataException("Letter grade " + grade + " does not match score " + score + ".");
        }
    }

    private static void validateRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.isBlank()) {
            throw new InvalidDataException("Roll number cannot be blank.");
        }
    }

    private static void validateFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new InvalidDataException("Full name cannot be blank.");
        }
        int length = fullName.trim().length();
        if (length < 2 || length > 80) {
            throw new InvalidDataException("Full name must be between 2 and 80 characters.");
        }
    }

    private static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidDataException("Email cannot be blank.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidDataException("Email format is invalid.");
        }
    }

    private static void validateDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            throw new InvalidDataException("Date of birth is required.");
        }
        if (!dateOfBirth.isBefore(LocalDate.now())) {
            throw new InvalidDataException("Date of birth must be in the past.");
        }
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        if (age < 15) {
            throw new InvalidDataException("Student must be at least 15 years old.");
        }
    }
}
