package com.example.sms.cli;

import com.example.sms.domain.StudentStatus;
import com.example.sms.dto.CourseDTO;
import com.example.sms.dto.CourseUpdateDTO;
import com.example.sms.dto.EnrollmentDTO;
import com.example.sms.dto.EnrollmentScoreUpdateDTO;
import com.example.sms.dto.StudentDTO;
import com.example.sms.dto.StudentUpdateDTO;
import com.example.sms.exception.InvalidDataException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.report.GPAReportBuilder;
import com.example.sms.report.TranscriptBuilder;
import com.example.sms.report.TranscriptEntry;
import com.example.sms.service.CourseService;
import com.example.sms.service.EnrollmentService;
import com.example.sms.service.ReportService;
import com.example.sms.service.StudentService;
import com.example.sms.util.DateTimeUtils;
import com.example.sms.util.JsonUtils;
import com.example.sms.util.TableFormatter;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Parses commands and delegates to services.
 */
public class CommandProcessor {

    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final ReportService reportService;
    private final Logger logger;

    public CommandProcessor(StudentService studentService,
                            CourseService courseService,
                            EnrollmentService enrollmentService,
                            ReportService reportService,
                            Logger logger) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.reportService = reportService;
        this.logger = logger;
    }

    public CommandResult execute(List<String> tokens, PrintStream out, PrintStream err) {
        if (tokens.isEmpty()) {
            HelpPrinter.printRootHelp(out);
            return CommandResult.ok();
        }
        String group = tokens.remove(0);
        return switch (group) {
            case "students" -> handleStudents(tokens, out, err);
            case "courses" -> handleCourses(tokens, out, err);
            case "enrollments" -> handleEnrollments(tokens, out, err);
            case "reports" -> handleReports(tokens, out, err);
            case "help" -> {
                String command = tokens.isEmpty() ? null : tokens.get(0);
                HelpPrinter.printCommandHelp(command, out);
                yield CommandResult.ok();
            }
            case "exit" -> CommandResult.exit(0);
            default -> {
                err.println("Unknown command group: " + group);
                HelpPrinter.printRootHelp(out);
                yield new CommandResult(1, false);
            }
        };
    }

    private CommandResult handleStudents(List<String> tokens, PrintStream out, PrintStream err) {
        if (tokens.isEmpty()) {
            err.println("Missing student command.");
            HelpPrinter.printStudentsHelp(out);
            return new CommandResult(1, false);
        }
        String command = tokens.remove(0);
        try {
            return switch (command) {
                case "add" -> studentAdd(tokens, out);
                case "get" -> studentGet(tokens, out);
                case "list" -> studentList(tokens, out);
                case "update" -> studentUpdate(tokens, out);
                case "delete" -> studentDelete(tokens, out);
                default -> {
                    err.println("Unknown student command: " + command);
                    yield new CommandResult(1, false);
                }
            };
        } catch (RuntimeException ex) {
            err.println(ex.getMessage());
            logger.fine(() -> "Student command failed: " + ex);
            return new CommandResult(1, false);
        }
    }

    private CommandResult studentAdd(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        String roll = CommandUtils.requireOption(args, "--roll");
        String name = CommandUtils.requireOption(args, "--name");
        String email = CommandUtils.requireOption(args, "--email");
        String dob = CommandUtils.requireOption(args, "--dob");
        String status = CommandUtils.optionalOption(args, "--status");
        com.example.sms.dto.StudentCreateDTO createDTO = new com.example.sms.dto.StudentCreateDTO();
        createDTO.setRollNumber(roll);
        createDTO.setFullName(name);
        createDTO.setEmail(email);
        createDTO.setDateOfBirth(LocalDate.parse(dob));
        if (status != null) {
            createDTO.setStatus(StudentStatus.valueOf(status.toUpperCase(Locale.ROOT)));
        }
        StudentDTO dto = studentService.create(createDTO);
        out.println("Created student " + dto.getFullName() + " (" + dto.getRollNumber() + ")");
        return CommandResult.ok();
    }

    private CommandResult studentGet(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        String id = CommandUtils.optionalOption(args, "--id");
        String roll = CommandUtils.optionalOption(args, "--roll");
        Optional<StudentDTO> result;
        if (id != null) {
            result = studentService.findById(CommandUtils.parseUuid(id));
        } else if (roll != null) {
            result = studentService.findByRollNumber(roll);
        } else {
            throw new InvalidDataException("Provide --id or --roll.");
        }
        StudentDTO dto = result.orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        out.println(JsonUtils.toJson(dto));
        return CommandResult.ok();
    }

    private CommandResult studentList(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        String query = CommandUtils.optionalOption(args, "--query");
        boolean json = CommandUtils.hasFlag(args, "--json");
        List<StudentDTO> students = studentService.findByText(query);
        if (json) {
            out.println(JsonUtils.toJson(students));
        } else {
            List<String> headers = Arrays.asList("Roll", "Name", "Email", "Status", "Created");
            List<List<String>> rows = students.stream().map(dto -> Arrays.asList(
                dto.getRollNumber(),
                dto.getFullName(),
                dto.getEmail(),
                dto.getStatus().name(),
                DateTimeUtils.formatInstant(dto.getCreatedAt())
            )).collect(Collectors.toList());
            out.println(TableFormatter.format(headers, rows));
        }
        return CommandResult.ok();
    }

    private CommandResult studentUpdate(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID id = CommandUtils.parseUuid(CommandUtils.requireOption(args, "--id"));
        StudentUpdateDTO dto = new StudentUpdateDTO();
        String name = CommandUtils.optionalOption(args, "--name");
        if (name != null) {
            dto.setFullName(name);
        }
        String email = CommandUtils.optionalOption(args, "--email");
        if (email != null) {
            dto.setEmail(email);
        }
        String status = CommandUtils.optionalOption(args, "--status");
        if (status != null) {
            dto.setStatus(StudentStatus.valueOf(status.toUpperCase(Locale.ROOT)));
        }
        StudentDTO updated = studentService.update(id, dto);
        out.println("Updated student " + updated.getRollNumber());
        return CommandResult.ok();
    }

    private CommandResult studentDelete(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID id = CommandUtils.parseUuid(CommandUtils.requireOption(args, "--id"));
        studentService.delete(id);
        out.println("Deleted student " + id);
        return CommandResult.ok();
    }

    private CommandResult handleCourses(List<String> tokens, PrintStream out, PrintStream err) {
        if (tokens.isEmpty()) {
            err.println("Missing course command.");
            HelpPrinter.printCoursesHelp(out);
            return new CommandResult(1, false);
        }
        String command = tokens.remove(0);
        try {
            return switch (command) {
                case "add" -> courseAdd(tokens, out);
                case "get" -> courseGet(tokens, out);
                case "list" -> courseList(tokens, out);
                case "update" -> courseUpdate(tokens, out);
                case "delete" -> courseDelete(tokens, out);
                default -> {
                    err.println("Unknown course command: " + command);
                    yield new CommandResult(1, false);
                }
            };
        } catch (RuntimeException ex) {
            err.println(ex.getMessage());
            logger.fine(() -> "Course command failed: " + ex);
            return new CommandResult(1, false);
        }
    }

    private CommandResult courseAdd(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        var dto = new com.example.sms.dto.CourseCreateDTO();
        dto.setCode(CommandUtils.requireOption(args, "--code"));
        dto.setTitle(CommandUtils.requireOption(args, "--title"));
        dto.setCredits(Integer.parseInt(CommandUtils.requireOption(args, "--credits")));
        dto.setInstructor(CommandUtils.requireOption(args, "--instructor"));
        CourseDTO created = courseService.create(dto);
        out.println("Created course " + created.getCode());
        return CommandResult.ok();
    }

    private CommandResult courseGet(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        String id = CommandUtils.optionalOption(args, "--id");
        String code = CommandUtils.optionalOption(args, "--code");
        Optional<CourseDTO> result;
        if (id != null) {
            result = courseService.findById(CommandUtils.parseUuid(id));
        } else if (code != null) {
            result = courseService.findByCode(code);
        } else {
            throw new InvalidDataException("Provide --id or --code");
        }
        CourseDTO dto = result.orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        out.println(JsonUtils.toJson(dto));
        return CommandResult.ok();
    }

    private CommandResult courseList(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        String query = CommandUtils.optionalOption(args, "--query");
        boolean json = CommandUtils.hasFlag(args, "--json");
        List<CourseDTO> courses = courseService.findByText(query);
        if (json) {
            out.println(JsonUtils.toJson(courses));
        } else {
            List<String> headers = Arrays.asList("Code", "Title", "Credits", "Instructor", "Created");
            List<List<String>> rows = courses.stream().map(dto -> Arrays.asList(
                dto.getCode(),
                dto.getTitle(),
                String.valueOf(dto.getCredits()),
                dto.getInstructor(),
                DateTimeUtils.formatInstant(dto.getCreatedAt())
            )).collect(Collectors.toList());
            out.println(TableFormatter.format(headers, rows));
        }
        return CommandResult.ok();
    }

    private CommandResult courseUpdate(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID id = CommandUtils.parseUuid(CommandUtils.requireOption(args, "--id"));
        CourseUpdateDTO dto = new CourseUpdateDTO();
        String title = CommandUtils.optionalOption(args, "--title");
        if (title != null) {
            dto.setTitle(title);
        }
        String credits = CommandUtils.optionalOption(args, "--credits");
        if (credits != null) {
            dto.setCredits(Integer.parseInt(credits));
        }
        String instructor = CommandUtils.optionalOption(args, "--instructor");
        if (instructor != null) {
            dto.setInstructor(instructor);
        }
        CourseDTO updated = courseService.update(id, dto);
        out.println("Updated course " + updated.getCode());
        return CommandResult.ok();
    }

    private CommandResult courseDelete(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID id = CommandUtils.parseUuid(CommandUtils.requireOption(args, "--id"));
        courseService.delete(id);
        out.println("Deleted course " + id);
        return CommandResult.ok();
    }

    private CommandResult handleEnrollments(List<String> tokens, PrintStream out, PrintStream err) {
        if (tokens.isEmpty()) {
            err.println("Missing enrollment command.");
            HelpPrinter.printEnrollmentsHelp(out);
            return new CommandResult(1, false);
        }
        String command = tokens.remove(0);
        try {
            return switch (command) {
                case "add" -> enrollmentAdd(tokens, out);
                case "set-score" -> enrollmentSetScore(tokens, out);
                case "get" -> enrollmentGet(tokens, out);
                case "list" -> enrollmentList(tokens, out);
                default -> {
                    err.println("Unknown enrollment command: " + command);
                    yield new CommandResult(1, false);
                }
            };
        } catch (RuntimeException ex) {
            err.println(ex.getMessage());
            logger.fine(() -> "Enrollment command failed: " + ex);
            return new CommandResult(1, false);
        }
    }

    private CommandResult enrollmentAdd(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID studentId = resolveStudent(CommandUtils.requireOption(args, "--student"));
        UUID courseId = resolveCourse(CommandUtils.requireOption(args, "--course"));
        String term = CommandUtils.requireOption(args, "--term");
        var dto = new com.example.sms.dto.EnrollmentCreateDTO();
        dto.setStudentId(studentId);
        dto.setCourseId(courseId);
        dto.setTerm(term);
        EnrollmentDTO created = enrollmentService.create(dto);
        out.println("Created enrollment " + created.getId());
        return CommandResult.ok();
    }

    private CommandResult enrollmentSetScore(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID id = CommandUtils.parseUuid(CommandUtils.requireOption(args, "--id"));
        int score = Integer.parseInt(CommandUtils.requireOption(args, "--score"));
        EnrollmentScoreUpdateDTO dto = new EnrollmentScoreUpdateDTO();
        dto.setScore(score);
        enrollmentService.setScore(id, dto);
        out.println("Updated score for enrollment " + id);
        return CommandResult.ok();
    }

    private CommandResult enrollmentGet(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID id = CommandUtils.parseUuid(CommandUtils.requireOption(args, "--id"));
        EnrollmentDTO dto = enrollmentService.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        out.println(JsonUtils.toJson(dto));
        return CommandResult.ok();
    }

    private CommandResult enrollmentList(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        String student = CommandUtils.optionalOption(args, "--student");
        String course = CommandUtils.optionalOption(args, "--course");
        String term = CommandUtils.optionalOption(args, "--term");
        boolean json = CommandUtils.hasFlag(args, "--json");
        UUID studentId = student == null ? null : resolveStudent(student);
        UUID courseId = course == null ? null : resolveCourse(course);
        List<EnrollmentDTO> enrollments = enrollmentService.findByFilters(studentId, courseId, term);
        if (json) {
            out.println(JsonUtils.toJson(enrollments));
        } else {
            List<String> headers = Arrays.asList("Id", "Student", "Course", "Term", "Score", "Grade");
            List<List<String>> rows = enrollments.stream().map(dto -> Arrays.asList(
                dto.getId().toString(),
                dto.getStudentId().toString(),
                dto.getCourseId().toString(),
                dto.getTerm(),
                dto.getScore() == null ? "" : dto.getScore().toString(),
                dto.getLetterGrade() == null ? "" : dto.getLetterGrade().name()
            )).collect(Collectors.toList());
            out.println(TableFormatter.format(headers, rows));
        }
        return CommandResult.ok();
    }

    private CommandResult handleReports(List<String> tokens, PrintStream out, PrintStream err) {
        if (tokens.isEmpty()) {
            err.println("Missing report command.");
            HelpPrinter.printReportsHelp(out);
            return new CommandResult(1, false);
        }
        String command = tokens.remove(0);
        try {
            return switch (command) {
                case "gpa" -> reportGpa(tokens, out);
                case "transcript" -> reportTranscript(tokens, out);
                default -> {
                    err.println("Unknown reports command: " + command);
                    yield new CommandResult(1, false);
                }
            };
        } catch (RuntimeException ex) {
            err.println(ex.getMessage());
            logger.fine(() -> "Report command failed: " + ex);
            return new CommandResult(1, false);
        }
    }

    private CommandResult reportGpa(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID studentId = resolveStudent(CommandUtils.requireOption(args, "--student"));
        StudentDTO student = studentService.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        double gpa = reportService.computeGpa(studentId);
        out.println("GPA for " + student.getFullName() + " (" + student.getRollNumber() + "): " + GPAReportBuilder.format(gpa));
        return CommandResult.ok();
    }

    private CommandResult reportTranscript(List<String> tokens, PrintStream out) {
        List<String> args = new ArrayList<>(tokens);
        UUID studentId = resolveStudent(CommandUtils.requireOption(args, "--student"));
        boolean json = CommandUtils.hasFlag(args, "--json");
        List<TranscriptEntry> entries = reportService.buildTranscript(studentId);
        if (json) {
            out.println(JsonUtils.toJson(entries));
        } else {
            out.println(TranscriptBuilder.buildTable(entries));
        }
        return CommandResult.ok();
    }

    private UUID resolveStudent(String token) {
        try {
            UUID id = UUID.fromString(token);
            if (studentService.findById(id).isPresent()) {
                return id;
            }
        } catch (IllegalArgumentException ignored) {
            // treat as roll number
        }
        return studentService.findByRollNumber(token)
            .map(StudentDTO::getId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found for identifier: " + token));
    }

    private UUID resolveCourse(String token) {
        try {
            UUID id = UUID.fromString(token);
            if (courseService.findById(id).isPresent()) {
                return id;
            }
        } catch (IllegalArgumentException ignored) {
        }
        return courseService.findByCode(token)
            .map(CourseDTO::getId)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found for identifier: " + token));
    }

}
