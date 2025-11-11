package com.example.sms.service;

import com.example.sms.dto.EnrollmentCreateDTO;
import com.example.sms.dto.EnrollmentDTO;
import com.example.sms.dto.EnrollmentScoreUpdateDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for enrolment management and grading.
 */
public interface EnrollmentService extends Searchable<EnrollmentDTO>, Gradeable {

    EnrollmentDTO create(EnrollmentCreateDTO dto);

    EnrollmentDTO setScore(UUID id, EnrollmentScoreUpdateDTO dto);

    List<EnrollmentDTO> findAll();

    List<EnrollmentDTO> findByFilters(UUID studentId, UUID courseId, String term);

    Optional<EnrollmentDTO> findById(UUID id);
}
