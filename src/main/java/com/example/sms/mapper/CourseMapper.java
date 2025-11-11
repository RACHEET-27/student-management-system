package com.example.sms.mapper;

import com.example.sms.domain.Course;
import com.example.sms.dto.CourseCreateDTO;
import com.example.sms.dto.CourseDTO;
import com.example.sms.dto.CourseUpdateDTO;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Mapper for course entities and DTOs.
 */
public final class CourseMapper {

    private CourseMapper() {
    }

    public static Course toEntity(CourseCreateDTO dto) {
        Objects.requireNonNull(dto, "dto");
        Course course = new Course();
        course.setId(UUID.randomUUID());
        course.setCode(dto.getCode());
        course.setTitle(dto.getTitle());
        course.setCredits(dto.getCredits());
        course.setInstructor(dto.getInstructor());
        course.setCreatedAt(Instant.now());
        return course;
    }

    public static void updateEntity(Course course, CourseUpdateDTO dto) {
        Objects.requireNonNull(course, "course");
        Objects.requireNonNull(dto, "dto");
        if (dto.getTitle() != null) {
            course.setTitle(dto.getTitle());
        }
        if (dto.getCredits() != null) {
            course.setCredits(dto.getCredits());
        }
        if (dto.getInstructor() != null) {
            course.setInstructor(dto.getInstructor());
        }
    }

    public static CourseDTO toDTO(Course course) {
        Objects.requireNonNull(course, "course");
        CourseDTO dto = new CourseDTO();
        dto.setId(course.getId());
        dto.setCode(course.getCode());
        dto.setTitle(course.getTitle());
        dto.setCredits(course.getCredits());
        dto.setInstructor(course.getInstructor());
        dto.setCreatedAt(course.getCreatedAt());
        return dto;
    }
}
