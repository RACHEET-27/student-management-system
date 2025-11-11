package com.example.sms.service;

import com.example.sms.domain.Course;
import com.example.sms.dto.CourseCreateDTO;
import com.example.sms.dto.CourseDTO;
import com.example.sms.dto.CourseUpdateDTO;
import com.example.sms.exception.ConflictException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.mapper.CourseMapper;
import com.example.sms.repo.CourseRepository;
import com.example.sms.util.InputValidator;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of {@link CourseService}.
 */
public class CourseServiceImpl implements CourseService {

    private final CourseRepository repository;

    public CourseServiceImpl(CourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public CourseDTO create(CourseCreateDTO dto) {
        Course course = CourseMapper.toEntity(dto);
        InputValidator.validateCourse(course);
        ensureUnique(course, null);
        repository.save(course);
        return CourseMapper.toDTO(course);
    }

    @Override
    public CourseDTO update(UUID id, CourseUpdateDTO dto) {
        Course existing = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
        CourseMapper.updateEntity(existing, dto);
        InputValidator.validateCourse(existing);
        ensureUnique(existing, id);
        repository.save(existing);
        return CourseMapper.toDTO(existing);
    }

    private void ensureUnique(Course course, UUID selfId) {
        repository.findByCode(course.getCode())
            .filter(existing -> !existing.getId().equals(selfId))
            .ifPresent(existing -> {
                throw new ConflictException("Course code already exists: " + course.getCode());
            });
    }

    @Override
    public void delete(UUID id) {
        Course course = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
        repository.delete(course.getId());
    }

    @Override
    public Optional<CourseDTO> findById(UUID id) {
        return repository.findById(id).map(CourseMapper::toDTO);
    }

    @Override
    public Optional<CourseDTO> findByCode(String code) {
        return repository.findByCode(code).map(CourseMapper::toDTO);
    }

    @Override
    public List<CourseDTO> findByText(String q) {
        return repository.findByText(q).stream().map(CourseMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<CourseDTO> findAll() {
        return repository.findAll().stream().map(CourseMapper::toDTO).collect(Collectors.toList());
    }
}
