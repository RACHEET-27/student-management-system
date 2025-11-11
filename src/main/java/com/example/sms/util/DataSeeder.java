package com.example.sms.util;

import com.example.sms.domain.StudentStatus;
import com.example.sms.dto.CourseCreateDTO;
import com.example.sms.dto.EnrollmentCreateDTO;
import com.example.sms.dto.EnrollmentScoreUpdateDTO;
import com.example.sms.dto.StudentCreateDTO;
import com.example.sms.dto.StudentDTO;
import com.example.sms.dto.CourseDTO;
import com.example.sms.service.CourseService;
import com.example.sms.service.EnrollmentService;
import com.example.sms.service.StudentService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Seeds repositories with sample data on first run.
 */
public class DataSeeder {

    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public DataSeeder(StudentService studentService, CourseService courseService, EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    public void seedIfEmpty() {
        if (!studentService.findAll().isEmpty() || !courseService.findAll().isEmpty()) {
            return;
        }
        Map<String, StudentDTO> students = seedStudents();
        Map<String, CourseDTO> courses = seedCourses();
        seedEnrollments(students, courses);
    }

    private Map<String, StudentDTO> seedStudents() {
        Map<String, StudentDTO> result = new HashMap<>();
        result.put("22CS1001", createStudent("22CS1001", "Asha R", "asha@example.com", LocalDate.of(2004, 9, 12)));
        result.put("22CS1002", createStudent("22CS1002", "Miguel Alvarez", "miguel@example.com", LocalDate.of(2003, 3, 2)));
        result.put("22CS1003", createStudent("22CS1003", "Priya Das", "priya@example.com", LocalDate.of(2004, 12, 1)));
        return result;
    }

    private StudentDTO createStudent(String roll, String name, String email, LocalDate dob) {
        StudentCreateDTO dto = new StudentCreateDTO();
        dto.setRollNumber(roll);
        dto.setFullName(name);
        dto.setEmail(email);
        dto.setDateOfBirth(dob);
        dto.setStatus(StudentStatus.ENROLLED);
        return studentService.create(dto);
    }

    private Map<String, CourseDTO> seedCourses() {
        Map<String, CourseDTO> result = new HashMap<>();
        result.put("CS-101", createCourse("CS-101", "Data Structures", 4, "Dr. Tanaka"));
        result.put("MA-201", createCourse("MA-201", "Discrete Mathematics", 3, "Prof. Singh"));
        result.put("AI-310", createCourse("AI-310", "Intro to AI", 3, "Dr. Keller"));
        return result;
    }

    private CourseDTO createCourse(String code, String title, int credits, String instructor) {
        CourseCreateDTO dto = new CourseCreateDTO();
        dto.setCode(code);
        dto.setTitle(title);
        dto.setCredits(credits);
        dto.setInstructor(instructor);
        return courseService.create(dto);
    }

    private void seedEnrollments(Map<String, StudentDTO> students, Map<String, CourseDTO> courses) {
        createEnrollment(students.get("22CS1001"), courses.get("CS-101"), "2023-Fall", 92);
        createEnrollment(students.get("22CS1001"), courses.get("MA-201"), "2024-Spring", 81);
        createEnrollment(students.get("22CS1002"), courses.get("AI-310"), "2023-Fall", null);
    }

    private void createEnrollment(StudentDTO student, CourseDTO course, String term, Integer score) {
        EnrollmentCreateDTO createDTO = new EnrollmentCreateDTO();
        createDTO.setStudentId(student.getId());
        createDTO.setCourseId(course.getId());
        createDTO.setTerm(term);
        var enrollment = enrollmentService.create(createDTO);
        if (score != null) {
            EnrollmentScoreUpdateDTO updateDTO = new EnrollmentScoreUpdateDTO();
            updateDTO.setScore(score);
            enrollmentService.setScore(enrollment.getId(), updateDTO);
        }
    }
}
