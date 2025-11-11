package com.example.sms.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Contract for services that support id lookups and free text searches.
 */
public interface Searchable<T> {

    Optional<T> findById(UUID id);

    List<T> findByText(String q);
}
