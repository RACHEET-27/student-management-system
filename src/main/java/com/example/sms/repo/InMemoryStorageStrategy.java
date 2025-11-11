package com.example.sms.repo;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory storage primarily used in tests.
 */
public class InMemoryStorageStrategy implements StorageStrategy {

    private final Map<String, List<?>> storage = new HashMap<>();

    @SuppressWarnings("unchecked")
    @Override
    public <T> List<T> load(String resourceName, TypeReference<List<T>> typeReference) {
        return new ArrayList<>((List<T>) storage.getOrDefault(resourceName, new ArrayList<>()));
    }

    @Override
    public <T> void save(String resourceName, List<T> data) {
        storage.put(resourceName, new ArrayList<>(data));
    }
}
