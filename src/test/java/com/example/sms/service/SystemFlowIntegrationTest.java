package com.example.sms.service;

import com.example.sms.domain.StudentStatus;
import com.example.sms.dto.CourseCreateDTO;
import com.example.sms.dto.EnrollmentCreateDTO;
import com.example.sms.dto.EnrollmentScoreUpdateDTO;
import com.example.sms.dto.StudentCreateDTO;
import com.example.sms.repo.CourseRepository;
import com.example.sms.repo.EnrollmentRepository;
import com.example.sms.repo.InMemoryStorageStrategy;
import com.example.sms.repo.StudentRepository;
import com.example.sms.report.TranscriptEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SystemFlowIntegrationTest {

    private StudentService studentService;
    private CourseService courseService;
    private EnrollmentService enrollmentService;
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        InMemoryStorageStrategy storage = new InMemoryStorageStrategy();
        StudentRepository studentRepository = new StudentRepository(storage);
        CourseRepository courseRepository = new CourseRepository(storage);
        EnrollmentRepository enrollmentRepository = new EnrollmentRepository(storage);
        studentService = new StudentServiceImpl(studentRepository);
        courseService = new CourseServiceImpl(courseRepository);
        enrollmentService = new EnrollmentServiceImpl(enrollmentRepository, studentRepository, courseRepository);
        reportService = new ReportServiceImpl(studentRepository, courseRepository, enrollmentRepository, enrollmentService);
    }

    @Test
    void shouldComputeGpaAfterScoring() {
        var student = studentService.create(student("22CS2000", "Integration Tester", "tester@example.com"));
        var course = courseService.create(course("CS-500", "Systems Testing", 3, "Dr. QA"));
        EnrollmentCreateDTO enrollmentCreate = new EnrollmentCreateDTO();
        enrollmentCreate.setStudentId(student.getId());
        enrollmentCreate.setCourseId(course.getId());
        enrollmentCreate.setTerm("2024-Fall");
        var enrollment = enrollmentService.create(enrollmentCreate);

        EnrollmentScoreUpdateDTO scoreUpdate = new EnrollmentScoreUpdateDTO();
        scoreUpdate.setScore(95);
        enrollmentService.setScore(enrollment.getId(), scoreUpdate);

        double gpa = reportService.computeGpa(student.getId());
        assertEquals(4.0, gpa);

        List<TranscriptEntry> transcript = reportService.buildTranscript(student.getId());
        assertEquals(1, transcript.size());
        assertNotNull(transcript.get(0).getLetterGrade());
        assertEquals("CS-500", transcript.get(0).getCourseCode());
    }

    private StudentCreateDTO student(String roll, String name, String email) {
        StudentCreateDTO dto = new StudentCreateDTO();
        dto.setRollNumber(roll);
        dto.setFullName(name);
        dto.setEmail(email);
        dto.setDateOfBirth(LocalDate.now().minusYears(19));
        dto.setStatus(StudentStatus.ENROLLED);
        return dto;
    }

    private CourseCreateDTO course(String code, String title, int credits, String instructor) {
        CourseCreateDTO dto = new CourseCreateDTO();
        dto.setCode(code);
        dto.setTitle(title);
        dto.setCredits(credits);
        dto.setInstructor(instructor);
        return dto;
    }
}
