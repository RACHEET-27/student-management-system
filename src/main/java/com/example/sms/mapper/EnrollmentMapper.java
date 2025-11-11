package com.example.sms.mapper;

import com.example.sms.domain.Enrollment;
import com.example.sms.dto.EnrollmentCreateDTO;
import com.example.sms.dto.EnrollmentDTO;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Mapper for enrollment conversions.
 */
public final class EnrollmentMapper {

    private EnrollmentMapper() {
    }

    public static Enrollment toEntity(EnrollmentCreateDTO dto) {
        Objects.requireNonNull(dto, "dto");
        Enrollment enrollment = new Enrollment();
        enrollment.setId(UUID.randomUUID());
        enrollment.setStudentId(dto.getStudentId());
        enrollment.setCourseId(dto.getCourseId());
        enrollment.setTerm(dto.getTerm());
        enrollment.setCreatedAt(Instant.now());
        return enrollment;
    }

    public static EnrollmentDTO toDTO(Enrollment enrollment) {
        Objects.requireNonNull(enrollment, "enrollment");
        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setId(enrollment.getId());
        dto.setStudentId(enrollment.getStudentId());
        dto.setCourseId(enrollment.getCourseId());
        dto.setTerm(enrollment.getTerm());
        dto.setScore(enrollment.getScore());
        dto.setLetterGrade(enrollment.getLetterGrade());
        dto.setCreatedAt(enrollment.getCreatedAt());
        return dto;
    }
}
