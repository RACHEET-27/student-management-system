package com.example.sms.service;

import com.example.sms.domain.Course;
import com.example.sms.domain.Enrollment;
import com.example.sms.domain.Student;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.repo.CourseRepository;
import com.example.sms.repo.EnrollmentRepository;
import com.example.sms.repo.StudentRepository;
import com.example.sms.report.TranscriptEntry;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link ReportService}.
 */
public class ReportServiceImpl implements ReportService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentService enrollmentService;

    public ReportServiceImpl(StudentRepository studentRepository,
                             CourseRepository courseRepository,
                             EnrollmentRepository enrollmentRepository,
                             EnrollmentService enrollmentService) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentService = enrollmentService;
    }

    @Override
    public double computeGpa(UUID studentId) {
        ensureStudent(studentId);
        return enrollmentService.computeGPA(studentId);
    }

    @Override
    public List<TranscriptEntry> buildTranscript(UUID studentId) {
        Student student = ensureStudent(studentId);
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());
        return enrollments.stream()
            .sorted(Comparator.comparing(Enrollment::getTerm))
            .map(enrollment -> {
                Course course = courseRepository.findById(enrollment.getCourseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + enrollment.getCourseId()));
                return new TranscriptEntry(
                    course.getCode(),
                    course.getTitle(),
                    enrollment.getTerm(),
                    course.getCredits(),
                    enrollment.getScore(),
                    enrollment.getLetterGrade()
                );
            })
            .collect(Collectors.toList());
    }

    private Student ensureStudent(UUID studentId) {
        return studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
    }
}
