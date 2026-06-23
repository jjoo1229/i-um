package com.ium.api.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class EnvFileLoader {
    private EnvFileLoader() {
    }

    public static void load() {
        List<Path> candidates = List.of(
                Path.of(".env"),
                Path.of("..", ".env")
        );

        candidates.stream()
                .filter(Files::isRegularFile)
                .findFirst()
                .ifPresent(EnvFileLoader::load);
    }

    private static void load(Path path) {
        try {
            Files.readAllLines(path).stream()
                    .map(String::trim)
                    .filter(line -> !line.isBlank() && !line.startsWith("#"))
                    .forEach(EnvFileLoader::setProperty);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load env file: " + path, e);
        }
    }

    private static void setProperty(String line) {
        int separator = line.indexOf('=');
        if (separator <= 0) {
            return;
        }

        String key = line.substring(0, separator).trim();
        String value = line.substring(separator + 1).trim();
        if (!key.isBlank() && System.getProperty(key) == null && System.getenv(key) == null) {
            System.setProperty(key, value);
        }
    }
}
