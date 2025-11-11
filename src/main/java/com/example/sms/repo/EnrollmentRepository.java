package com.example.sms.repo;

import com.example.sms.domain.Enrollment;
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
 * Repository managing {@link Enrollment} entities.
 */
public class EnrollmentRepository {

    private static final String RESOURCE_NAME = "enrollments.json";
    private static final TypeReference<List<Enrollment>> TYPE = new TypeReference<>() {
    };

    private final StorageStrategy storageStrategy;
    private final Map<UUID, Enrollment> enrollments = new LinkedHashMap<>();

    public EnrollmentRepository(StorageStrategy storageStrategy) {
        this.storageStrategy = storageStrategy;
        load();
    }

    private void load() {
        storageStrategy.load(RESOURCE_NAME, TYPE).forEach(enrollment -> enrollments.put(enrollment.getId(), enrollment));
    }

    public synchronized void save(Enrollment enrollment) {
        enrollments.put(enrollment.getId(), enrollment);
        persist();
    }

    public Optional<Enrollment> findById(UUID id) {
        return Optional.ofNullable(enrollments.get(id));
    }

    public List<Enrollment> findAll() {
        return new ArrayList<>(enrollments.values());
    }

    public List<Enrollment> findByStudentId(UUID studentId) {
        return enrollments.values().stream()
            .filter(enrollment -> enrollment.getStudentId().equals(studentId))
            .collect(Collectors.toList());
    }

    public List<Enrollment> findByCourseId(UUID courseId) {
        return enrollments.values().stream()
            .filter(enrollment -> enrollment.getCourseId().equals(courseId))
            .collect(Collectors.toList());
    }

    public Optional<Enrollment> findByStudentCourseAndTerm(UUID studentId, UUID courseId, String term) {
        if (term == null) {
            return Optional.empty();
        }
        String normalisedTerm = term.toLowerCase(Locale.ROOT);
        return enrollments.values().stream()
            .filter(enrollment -> enrollment.getStudentId().equals(studentId)
                && enrollment.getCourseId().equals(courseId)
                && enrollment.getTerm().toLowerCase(Locale.ROOT).equals(normalisedTerm))
            .findFirst();
    }

    public List<Enrollment> findByFilters(UUID studentId, UUID courseId, String term) {
        return enrollments.values().stream()
            .filter(enrollment -> studentId == null || enrollment.getStudentId().equals(studentId))
            .filter(enrollment -> courseId == null || enrollment.getCourseId().equals(courseId))
            .filter(enrollment -> term == null || enrollment.getTerm().equalsIgnoreCase(term))
            .collect(Collectors.toList());
    }

    private void persist() {
        storageStrategy.save(RESOURCE_NAME, new ArrayList<>(enrollments.values()));
    }
}
