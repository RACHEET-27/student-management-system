# Setup Instructions

Follow these steps to build and run the Student Management System locally.

## Prerequisites

- **Java 17**
  - Verify installation with `java -version`.
- **Apache Maven 3.8+**
  - Verify installation with `mvn -version`.

## Project Checkout

```bash
git clone <repository-url>
cd student-management-system
```

## Build

Use Maven to compile the code, run the test suite, and create the executable JAR:

```bash
mvn -q clean verify
```

The shaded JAR is produced at `target/student-management-system.jar`.

## Run

```bash
java -jar target/student-management-system.jar
```

- Omit additional arguments to enter interactive mode.
- Provide a command to execute in one-shot mode, for example:
  ```bash
  java -jar target/student-management-system.jar students list --json
  ```

## Data Directory

By default, application data is stored in `./data`. To use a custom directory:

```bash
java -jar target/student-management-system.jar --data-dir /path/to/storage
```

The application creates the directory if it does not exist and manages JSON files atomically to protect against data loss.
