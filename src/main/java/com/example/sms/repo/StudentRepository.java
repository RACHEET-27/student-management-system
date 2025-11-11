package com.example.sms.repo;

import com.example.sms.domain.Student;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Repository managing {@link Student} entities.
 */
public class StudentRepository {

    private static final String RESOURCE_NAME = "students.json";
    private static final TypeReference<List<Student>> TYPE = new TypeReference<>() {
    };

    private final StorageStrategy storageStrategy;
    private final Map<UUID, Student> students = new LinkedHashMap<>();
    private final Map<String, UUID> rollIndex = new LinkedHashMap<>();
    private final Map<String, UUID> emailIndex = new LinkedHashMap<>();

    public StudentRepository(StorageStrategy storageStrategy) {
        this.storageStrategy = storageStrategy;
        load();
    }

    private void load() {
        storageStrategy.load(RESOURCE_NAME, TYPE).forEach(student -> {
            students.put(student.getId(), student);
            rollIndex.put(student.getRollNumber().toLowerCase(Locale.ROOT), student.getId());
            emailIndex.put(student.getEmail().toLowerCase(Locale.ROOT), student.getId());
        });
    }

    public synchronized void save(Student student) {
        Student existing = students.get(student.getId());
        if (existing != null) {
            rollIndex.remove(existing.getRollNumber().toLowerCase(Locale.ROOT));
            emailIndex.remove(existing.getEmail().toLowerCase(Locale.ROOT));
        }
        students.put(student.getId(), student);
        rollIndex.put(student.getRollNumber().toLowerCase(Locale.ROOT), student.getId());
        emailIndex.put(student.getEmail().toLowerCase(Locale.ROOT), student.getId());
        persist();
    }

    public synchronized void delete(UUID id) {
        Student removed = students.remove(id);
        if (removed != null) {
            rollIndex.remove(removed.getRollNumber().toLowerCase(Locale.ROOT));
            emailIndex.remove(removed.getEmail().toLowerCase(Locale.ROOT));
            persist();
        }
    }

    public Optional<Student> findById(UUID id) {
        return Optional.ofNullable(students.get(id));
    }

    public Optional<Student> findByRollNumber(String rollNumber) {
        if (rollNumber == null) {
            return Optional.empty();
        }
        UUID id = rollIndex.get(rollNumber.toLowerCase(Locale.ROOT));
        return Optional.ofNullable(id == null ? null : students.get(id));
    }

    public Optional<Student> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        UUID id = emailIndex.get(email.toLowerCase(Locale.ROOT));
        return Optional.ofNullable(id == null ? null : students.get(id));
    }

    public List<Student> findAll() {
        return new ArrayList<>(students.values());
    }

    public List<Student> findByText(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.toLowerCase(Locale.ROOT);
        return students.values().stream()
            .filter(student -> student.getRollNumber().toLowerCase(Locale.ROOT).contains(q)
                || student.getFullName().toLowerCase(Locale.ROOT).contains(q)
                || student.getEmail().toLowerCase(Locale.ROOT).contains(q))
            .collect(Collectors.toList());
    }

    private void persist() {
        storageStrategy.save(RESOURCE_NAME, new ArrayList<>(students.values()));
    }
}
