package com.example.sms.repo;

import com.example.sms.domain.Course;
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
 * Repository managing {@link Course} entities.
 */
public class CourseRepository {

    private static final String RESOURCE_NAME = "courses.json";
    private static final TypeReference<List<Course>> TYPE = new TypeReference<>() {
    };

    private final StorageStrategy storageStrategy;
    private final Map<UUID, Course> courses = new LinkedHashMap<>();
    private final Map<String, UUID> codeIndex = new LinkedHashMap<>();

    public CourseRepository(StorageStrategy storageStrategy) {
        this.storageStrategy = storageStrategy;
        load();
    }

    private void load() {
        storageStrategy.load(RESOURCE_NAME, TYPE).forEach(course -> {
            courses.put(course.getId(), course);
            codeIndex.put(course.getCode().toLowerCase(Locale.ROOT), course.getId());
        });
    }

    public synchronized void save(Course course) {
        Course existing = courses.get(course.getId());
        if (existing != null) {
            codeIndex.remove(existing.getCode().toLowerCase(Locale.ROOT));
        }
        courses.put(course.getId(), course);
        codeIndex.put(course.getCode().toLowerCase(Locale.ROOT), course.getId());
        persist();
    }

    public synchronized void delete(UUID id) {
        Course removed = courses.remove(id);
        if (removed != null) {
            codeIndex.remove(removed.getCode().toLowerCase(Locale.ROOT));
            persist();
        }
    }

    public Optional<Course> findById(UUID id) {
        return Optional.ofNullable(courses.get(id));
    }

    public Optional<Course> findByCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        UUID id = codeIndex.get(code.toLowerCase(Locale.ROOT));
        return Optional.ofNullable(id == null ? null : courses.get(id));
    }

    public List<Course> findAll() {
        return new ArrayList<>(courses.values());
    }

    public List<Course> findByText(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.toLowerCase(Locale.ROOT);
        return courses.values().stream()
            .filter(course -> course.getCode().toLowerCase(Locale.ROOT).contains(q)
                || course.getTitle().toLowerCase(Locale.ROOT).contains(q)
                || course.getInstructor().toLowerCase(Locale.ROOT).contains(q))
            .collect(Collectors.toList());
    }

    private void persist() {
        storageStrategy.save(RESOURCE_NAME, new ArrayList<>(courses.values()));
    }
}
