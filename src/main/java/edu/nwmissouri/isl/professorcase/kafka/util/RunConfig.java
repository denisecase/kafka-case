package edu.nwmissouri.isl.professorcase.kafka.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Reads and checks src/main/resources/run.properties.
 */
public class RunConfig {
    private final Path file;
    private final Properties properties = new Properties();

    private RunConfig(Path file) {
        this.file = file;
    }

    // === Read the properties file ===
    public static RunConfig load() {
        return load(Path.of(System.getProperty("user.dir"), "src", "main", "resources", "run.properties"));
    }

    // === Read a specific properties file ===
    public static RunConfig load(Path path) {
        Path file = path.toAbsolutePath();
        System.out.println("Reading config from " + file);
        if (!Files.isRegularFile(file)) {
            throw new AppException("File not found. Expected it at: " + file
                    + "\nRun the program from the project root folder.");
        }

        RunConfig config = new RunConfig(file);
        try (FileInputStream in = new FileInputStream(file.toFile())) {
            config.properties.load(in);
        } catch (IOException | IllegalArgumentException e) {
            throw new AppException("Could not read " + file + "\nDetails: " + e.getMessage());
        }

        if (config.properties.isEmpty()) {
            throw new AppException("No settings found. The file is empty or all comments: " + file);
        }
        return config;
    }

    // === Where the settings came from ===
    public Path file() {
        return file;
    }

    // === Get a required setting ===
    public String require(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new AppException("Missing property '" + key + "' in " + file
                    + "\nAdd a line like: " + key + "=your_value");
        }
        return value.trim();
    }

    // === Get a required whole number, 0 or more ===
    public int requireNumber(String key) {
        String value = require(key);
        try {
            int number = Integer.parseInt(value);
            if (number >= 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // fall through to the message below
        }
        throw new AppException(key + " must be a whole number, 0 or more, but was '" + value + "' in " + file);
    }
}
