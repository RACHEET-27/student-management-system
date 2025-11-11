package com.example.sms;

import com.example.sms.cli.CommandProcessor;
import com.example.sms.cli.CommandResult;
import com.example.sms.cli.HelpPrinter;
import com.example.sms.cli.ReplRunner;
import com.example.sms.config.AppConfig;
import com.example.sms.repo.CourseRepository;
import com.example.sms.repo.EnrollmentRepository;
import com.example.sms.repo.JsonFileStorageStrategy;
import com.example.sms.repo.StorageStrategy;
import com.example.sms.repo.StudentRepository;
import com.example.sms.service.CourseService;
import com.example.sms.service.CourseServiceImpl;
import com.example.sms.service.EnrollmentService;
import com.example.sms.service.EnrollmentServiceImpl;
import com.example.sms.service.ReportService;
import com.example.sms.service.ReportServiceImpl;
import com.example.sms.service.StudentService;
import com.example.sms.service.StudentServiceImpl;
import com.example.sms.util.DataSeeder;
import com.example.sms.exception.InvalidDataException;
import com.example.sms.exception.ResourceNotFoundException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Application entry point.
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        List<String> tokens = new ArrayList<>(Arrays.asList(args));
        boolean verbose = tokens.remove("--verbose");
        String dataDir = "data";
        for (int i = 0; i < tokens.size(); i++) {
            if ("--data-dir".equals(tokens.get(i))) {
                if (i + 1 >= tokens.size()) {
                    System.err.println("--data-dir requires a value");
                    System.exit(1);
                }
                dataDir = tokens.get(i + 1);
                tokens.remove(i + 1);
                tokens.remove(i);
                break;
            }
        }
        boolean help = tokens.remove("--help");

        Logger logger = Logger.getLogger("com.example.sms");
        logger.setUseParentHandlers(false);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(verbose ? Level.FINE : Level.INFO);
        logger.addHandler(handler);
        logger.setLevel(verbose ? Level.FINE : Level.INFO);

        Path dataPath = Path.of(dataDir);
        StorageStrategy storageStrategy = new JsonFileStorageStrategy(dataPath);
        AppConfig config = new AppConfig(dataPath, storageStrategy, verbose);

        StudentRepository studentRepository = new StudentRepository(storageStrategy);
        CourseRepository courseRepository = new CourseRepository(storageStrategy);
        EnrollmentRepository enrollmentRepository = new EnrollmentRepository(storageStrategy);

        StudentService studentService = new StudentServiceImpl(studentRepository);
        CourseService courseService = new CourseServiceImpl(courseRepository);
        EnrollmentService enrollmentService = new EnrollmentServiceImpl(enrollmentRepository, studentRepository, courseRepository);
        ReportService reportService = new ReportServiceImpl(studentRepository, courseRepository, enrollmentRepository, enrollmentService);

        new DataSeeder(studentService, courseService, enrollmentService).seedIfEmpty();

        CommandProcessor processor = new CommandProcessor(studentService, courseService, enrollmentService, reportService, logger);

        if (help && tokens.isEmpty()) {
            HelpPrinter.printRootHelp(System.out);
            System.exit(0);
        }

        try {
            if (tokens.isEmpty()) {
                int exit = new ReplRunner(processor, System.out, System.err).run();
                System.exit(exit);
            } else {
                CommandResult result = processor.execute(tokens, System.out, System.err);
                System.exit(result.getStatusCode());
            }
        } catch (InvalidDataException | ResourceNotFoundException ex) {
            System.err.println(ex.getMessage());
            logger.log(Level.FINE, "Command failed", ex);
            System.exit(1);
        } catch (RuntimeException ex) {
            System.err.println("Unexpected error: " + ex.getMessage());
            logger.log(Level.SEVERE, "Unexpected error", ex);
            System.exit(1);
        }
    }
}
