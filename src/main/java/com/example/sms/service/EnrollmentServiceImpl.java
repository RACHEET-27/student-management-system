package com.example.sms.service;

import com.example.sms.domain.Course;
import com.example.sms.domain.Enrollment;
import com.example.sms.domain.Grade;
import com.example.sms.domain.Student;
import com.example.sms.dto.EnrollmentCreateDTO;
import com.example.sms.dto.EnrollmentDTO;
import com.example.sms.dto.EnrollmentScoreUpdateDTO;
import com.example.sms.exception.ConflictException;
import com.example.sms.exception.InvalidDataException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.mapper.EnrollmentMapper;
import com.example.sms.patterns.GradeFactory;
import com.example.sms.patterns.StandardGradePolicy;
import com.example.sms.repo.CourseRepository;
import com.example.sms.repo.EnrollmentRepository;
import com.example.sms.repo.StudentRepository;
import com.example.sms.util.InputValidator;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of {@link EnrollmentService}.
 */
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final GradeFactory gradeFactory;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
                                 StudentRepository studentRepository,
                                 CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.gradeFactory = new GradeFactory(new StandardGradePolicy());
    }

    @Override
    public EnrollmentDTO create(EnrollmentCreateDTO dto) {
        Student student = studentRepository.findById(dto.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + dto.getStudentId()));
        Course course = courseRepository.findById(dto.getCourseId())
            .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + dto.getCourseId()));
        enrollmentRepository.findByStudentCourseAndTerm(student.getId(), course.getId(), dto.getTerm())
            .ifPresent(existing -> {
                throw new ConflictException("Enrollment already exists for term " + dto.getTerm());
            });
        Enrollment enrollment = EnrollmentMapper.toEntity(dto);
        InputValidator.validateEnrollment(enrollment);
        enrollmentRepository.save(enrollment);
        return EnrollmentMapper.toDTO(enrollment);
    }

    @Override
    public EnrollmentDTO setScore(UUID id, EnrollmentScoreUpdateDTO dto) {
        Enrollment enrollment = enrollmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found: " + id));
        if (dto.getScore() == null) {
            throw new InvalidDataException("Score value is required.");
        }
        InputValidator.validateScore(dto.getScore());
        Grade grade = toLetterGrade(dto.getScore());
        enrollment.setScore(dto.getScore());
        enrollment.setLetterGrade(grade);
        enrollmentRepository.save(enrollment);
        return EnrollmentMapper.toDTO(enrollment);
    }

    @Override
    public Grade toLetterGrade(int score) {
        InputValidator.validateScore(score);
        return gradeFactory.fromScore(score);
    }

    @Override
    public double computeGPA(UUID studentId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        double total = 0.0;
        int count = 0;
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getLetterGrade() != null) {
                total += enrollment.getLetterGrade().getPoints();
                count++;
            }
        }
        return count == 0 ? 0.0 : total / count;
    }

    @Override
    public Optional<EnrollmentDTO> findById(UUID id) {
        return enrollmentRepository.findById(id).map(EnrollmentMapper::toDTO);
    }

    @Override
    public List<EnrollmentDTO> findByText(String q) {
        return findAll();
    }

    @Override
    public List<EnrollmentDTO> findAll() {
        return enrollmentRepository.findAll().stream().map(EnrollmentMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<EnrollmentDTO> findByFilters(UUID studentId, UUID courseId, String term) {
        return enrollmentRepository.findByFilters(studentId, courseId, term).stream()
            .map(EnrollmentMapper::toDTO)
            .collect(Collectors.toList());
    }
}
