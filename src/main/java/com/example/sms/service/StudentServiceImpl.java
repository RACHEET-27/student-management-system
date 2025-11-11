package com.example.sms.service;

import com.example.sms.domain.Student;
import com.example.sms.dto.StudentCreateDTO;
import com.example.sms.dto.StudentDTO;
import com.example.sms.dto.StudentUpdateDTO;
import com.example.sms.exception.ConflictException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.mapper.StudentMapper;
import com.example.sms.repo.StudentRepository;
import com.example.sms.util.InputValidator;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of {@link StudentService}.
 */
public class StudentServiceImpl implements StudentService {

    private final StudentRepository repository;

    public StudentServiceImpl(StudentRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudentDTO create(StudentCreateDTO dto) {
        Student entity = StudentMapper.toEntity(dto);
        InputValidator.validateStudent(entity);
        ensureUnique(entity, null);
        repository.save(entity);
        return StudentMapper.toDTO(entity);
    }

    @Override
    public StudentDTO update(UUID id, StudentUpdateDTO dto) {
        Student existing = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        StudentMapper.updateEntity(existing, dto);
        InputValidator.validateStudentUpdate(existing);
        ensureUnique(existing, id);
        repository.save(existing);
        return StudentMapper.toDTO(existing);
    }

    private void ensureUnique(Student student, UUID selfId) {
        repository.findByRollNumber(student.getRollNumber())
            .filter(existing -> !existing.getId().equals(selfId))
            .ifPresent(existing -> {
                throw new ConflictException("Roll number already exists: " + student.getRollNumber());
            });
        repository.findByEmail(student.getEmail())
            .filter(existing -> !existing.getId().equals(selfId))
            .ifPresent(existing -> {
                throw new ConflictException("Email already exists: " + student.getEmail());
            });
    }

    @Override
    public void delete(UUID id) {
        Student existing = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        repository.delete(existing.getId());
    }

    @Override
    public Optional<StudentDTO> findById(UUID id) {
        return repository.findById(id).map(StudentMapper::toDTO);
    }

    @Override
    public Optional<StudentDTO> findByRollNumber(String rollNumber) {
        return repository.findByRollNumber(rollNumber).map(StudentMapper::toDTO);
    }

    @Override
    public List<StudentDTO> findByText(String q) {
        return repository.findByText(q).stream().map(StudentMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<StudentDTO> findAll() {
        return repository.findAll().stream().map(StudentMapper::toDTO).collect(Collectors.toList());
    }
}
