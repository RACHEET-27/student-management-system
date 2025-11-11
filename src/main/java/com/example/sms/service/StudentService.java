package com.example.sms.service;

import com.example.sms.dto.StudentCreateDTO;
import com.example.sms.dto.StudentDTO;
import com.example.sms.dto.StudentUpdateDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for student operations.
 */
public interface StudentService extends Searchable<StudentDTO> {

    StudentDTO create(StudentCreateDTO dto);

    StudentDTO update(UUID id, StudentUpdateDTO dto);

    void delete(UUID id);

    Optional<StudentDTO> findByRollNumber(String rollNumber);

    List<StudentDTO> findAll();
}
