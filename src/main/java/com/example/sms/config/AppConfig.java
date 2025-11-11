package com.example.sms.config;

import com.example.sms.repo.StorageStrategy;

import java.nio.file.Path;

/**
 * Application configuration assembled during start-up.
 */
public class AppConfig {

    private final Path dataDirectory;
    private final StorageStrategy storageStrategy;
    private final boolean verboseLogging;

    public AppConfig(Path dataDirectory, StorageStrategy storageStrategy, boolean verboseLogging) {
        this.dataDirectory = dataDirectory;
        this.storageStrategy = storageStrategy;
        this.verboseLogging = verboseLogging;
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public StorageStrategy getStorageStrategy() {
        return storageStrategy;
    }

    public boolean isVerboseLogging() {
        return verboseLogging;
    }
}
