package com.example.sms.repo;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

/**
 * Strategy abstraction for persistence mechanisms.
 */
public interface StorageStrategy {

    <T> List<T> load(String resourceName, TypeReference<List<T>> typeReference);

    <T> void save(String resourceName, List<T> data);
}
