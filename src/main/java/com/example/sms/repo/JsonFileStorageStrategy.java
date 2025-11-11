package com.example.sms.repo;

import com.example.sms.util.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * JSON file-based persistence strategy.
 */
public class JsonFileStorageStrategy implements StorageStrategy {

    private final Path dataDirectory;

    public JsonFileStorageStrategy(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    @Override
    public <T> List<T> load(String resourceName, TypeReference<List<T>> typeReference) {
        Path path = resolve(resourceName);
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create data directory " + dataDirectory, e);
        }
        return JsonUtils.readList(path, typeReference);
    }

    @Override
    public <T> void save(String resourceName, List<T> data) {
        Path path = resolve(resourceName);
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create data directory " + dataDirectory, e);
        }
        JsonUtils.writeList(path, data);
    }

    private Path resolve(String resourceName) {
        return dataDirectory.resolve(resourceName);
    }
}
