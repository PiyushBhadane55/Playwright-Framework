package config;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum Environment {
    INTERNAL("internal"),
    BETA("beta"),
    UAT("uat");

    private final String id;

    Environment(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String propertiesFile() {
        return "config/" + id + ".properties";
    }

    public static Environment fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Environment cannot be null or blank. Valid values: " + validValues());
        }
        String normalized = value.trim().toLowerCase();
        for (Environment env : values()) {
            if (env.id.equals(normalized)) {
                return env;
            }
        }
        throw new IllegalArgumentException(
                "Invalid environment '" + value + "'. Valid values: " + validValues());
    }

    private static String validValues() {
        return Arrays.stream(values())
                .map(Environment::id)
                .collect(Collectors.joining(", "));
    }
}
