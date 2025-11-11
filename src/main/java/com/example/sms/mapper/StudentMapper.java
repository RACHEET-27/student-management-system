package com.example.sms.mapper;

import com.example.sms.domain.Student;
import com.example.sms.domain.StudentStatus;
import com.example.sms.dto.StudentCreateDTO;
import com.example.sms.dto.StudentDTO;
import com.example.sms.dto.StudentUpdateDTO;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Mapper responsible for converting between student entities and DTOs.
 */
public final class StudentMapper {

    private StudentMapper() {
    }

    public static Student toEntity(StudentCreateDTO dto) {
        Objects.requireNonNull(dto, "dto");
        Student student = new Student();
        student.setId(UUID.randomUUID());
        student.setRollNumber(dto.getRollNumber());
        student.setFullName(dto.getFullName());
        student.setEmail(dto.getEmail());
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setStatus(dto.getStatus() == null ? StudentStatus.ENROLLED : dto.getStatus());
        student.setCreatedAt(Instant.now());
        return student;
    }

    public static void updateEntity(Student student, StudentUpdateDTO dto) {
        Objects.requireNonNull(student, "student");
        Objects.requireNonNull(dto, "dto");
        if (dto.getFullName() != null) {
            student.setFullName(dto.getFullName());
        }
        if (dto.getEmail() != null) {
            student.setEmail(dto.getEmail());
        }
        if (dto.getStatus() != null) {
            student.setStatus(dto.getStatus());
        }
    }

    public static StudentDTO toDTO(Student student) {
        Objects.requireNonNull(student, "student");
        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setRollNumber(student.getRollNumber());
        dto.setFullName(student.getFullName());
        dto.setEmail(student.getEmail());
        dto.setDateOfBirth(student.getDateOfBirth());
        dto.setStatus(student.getStatus());
        dto.setCreatedAt(student.getCreatedAt());
        return dto;
    }
}
