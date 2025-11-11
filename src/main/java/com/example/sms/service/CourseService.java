package com.example.sms.service;

import com.example.sms.dto.CourseCreateDTO;
import com.example.sms.dto.CourseDTO;
import com.example.sms.dto.CourseUpdateDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for course management.
 */
public interface CourseService extends Searchable<CourseDTO> {

    CourseDTO create(CourseCreateDTO dto);

    CourseDTO update(UUID id, CourseUpdateDTO dto);

    void delete(UUID id);

    Optional<CourseDTO> findByCode(String code);

    List<CourseDTO> findAll();
}
