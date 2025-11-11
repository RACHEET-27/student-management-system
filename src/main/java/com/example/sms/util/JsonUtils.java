package com.example.sms.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;

/**
 * Utility helpers for JSON serialisation/deserialisation.
 */
public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JavaTimeModule());

    private JsonUtils() {
    }

    public static <T> List<T> readList(Path path, TypeReference<List<T>> typeReference) {
        if (!Files.exists(path)) {
            return Collections.emptyList();
        }
        try (InputStream inputStream = Files.newInputStream(path)) {
            return MAPPER.readValue(inputStream, typeReference);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read JSON file: " + path, e);
        }
    }

    public static <T> void writeList(Path path, List<T> data) {
        Path tmp = path.resolveSibling(path.getFileName().toString() + ".tmp");
        try (OutputStream outputStream = Files.newOutputStream(tmp)) {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(outputStream, data);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write JSON file: " + path, e);
        }
        try {
            Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to move JSON tmp file: " + tmp, e);
        }
    }

    public static String toJson(Object value) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(value);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to serialise object to JSON", e);
        }
    }
}
