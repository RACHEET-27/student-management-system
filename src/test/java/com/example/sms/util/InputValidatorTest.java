package com.example.sms.util;

import com.example.sms.domain.Student;
import com.example.sms.domain.StudentStatus;
import com.example.sms.exception.InvalidDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "a"})
    void shouldRejectInvalidNames(String name) {
        Student student = createStudent();
        student.setFullName(name);
        assertThrows(InvalidDataException.class, () -> InputValidator.validateStudent(student));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "user@", "user@example"})
    void shouldRejectInvalidEmail(String email) {
        Student student = createStudent();
        student.setEmail(email);
        assertThrows(InvalidDataException.class, () -> InputValidator.validateStudent(student));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101})
    void shouldRejectInvalidScores(int score) {
        assertThrows(InvalidDataException.class, () -> InputValidator.validateScore(score));
    }

    @Test
    void shouldAcceptValidStudent() {
        Student student = createStudent();
        assertDoesNotThrow(() -> InputValidator.validateStudent(student));
    }

    private Student createStudent() {
        Student student = new Student();
        student.setId(UUID.randomUUID());
        student.setRollNumber("22CS1000");
        student.setFullName("Test User");
        student.setEmail("test@example.com");
        student.setDateOfBirth(LocalDate.now().minusYears(20));
        student.setStatus(StudentStatus.ENROLLED);
        return student;
    }
}
