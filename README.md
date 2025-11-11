# Student Management System

A complete Java 17 command-line Student Management System that stores data in JSON files and supports both interactive and one-shot usage patterns. The application manages students, courses, enrollments, and generates GPA and transcript reports.

## Features

- In-memory repositories backed by atomic JSON persistence under `./data`.
- Rich validation rules for students, courses, and enrollments.
- Configurable grading policy with GPA calculation.
- Interactive REPL with command repetition (`!!`) and contextual help.
- One-shot CLI commands suitable for scripting.
- Pretty table rendering or JSON output for list/report commands.
- Logging using `java.util.logging` with `--verbose` toggle.
- Extensive unit and integration tests with Maven/JUnit 5.

## Build

```bash
mvn -q clean verify
```

## Run

Build the shaded JAR and execute it:

```bash
java -jar target/student-management-system.jar
```

### One-shot examples

```bash
# Add a student
java -jar target/student-management-system.jar students add --roll 22CS2001 --name "Jordan Kay" --email jordan@example.com --dob 2004-05-18

# List students as JSON
java -jar target/student-management-system.jar students list --json

# Compute GPA for a student identified by roll number
java -jar target/student-management-system.jar reports gpa --student 22CS1001
```

### Interactive REPL

Running the jar without additional commands starts the REPL:

```
Student Management System
Type 'help' to list commands. Type 'exit' to quit. Use '!!' to repeat last command.
sms> students list
...
```

## Configuration

- `--data-dir <path>` overrides the default `./data` directory.
- `--verbose` enables debug logging.
- `--help` prints top-level help and exits.

## Testing

All tests run with Maven:

```bash
mvn -q clean verify
```

## Documentation

Additional documentation is available under the `docs/` directory:

- [`docs/Setup_Instructions.md`](docs/Setup_Instructions.md)
- [`docs/API_Documentation.md`](docs/API_Documentation.md)
- [`docs/JVM_Architecture_Report.md`](docs/JVM_Architecture_Report.md)
