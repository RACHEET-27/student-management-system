package com.example.sms.repo;

import com.example.sms.domain.Student;
import com.example.sms.domain.StudentStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StudentRepositoryJsonTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldPersistAndReloadStudents() {
        JsonFileStorageStrategy storage = new JsonFileStorageStrategy(tempDir);
        StudentRepository repository = new StudentRepository(storage);
        Student student = new Student();
        UUID id = UUID.randomUUID();
        student.setId(id);
        student.setRollNumber("22CS1999");
        student.setFullName("Persistence Test");
        student.setEmail("persist@example.com");
        student.setDateOfBirth(LocalDate.now().minusYears(20));
        student.setStatus(StudentStatus.ENROLLED);
        student.setCreatedAt(Instant.now());
        repository.save(student);

        StudentRepository reloaded = new StudentRepository(storage);
        Student loaded = reloaded.findById(id).orElseThrow();
        assertEquals("Persistence Test", loaded.getFullName());
        assertEquals("22CS1999", loaded.getRollNumber());
    }
}
