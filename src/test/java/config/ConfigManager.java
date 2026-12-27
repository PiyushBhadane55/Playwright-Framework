package config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.util.Map;
import java.util.Properties;

/**
 * Thread-safe, immutable runtime configuration resolver.
 *
 * <p>Resolution priority (highest to lowest):
 * <ol>
 *   <li>Maven command-line properties ({@code -Dkey=value})</li>
 *   <li>OS / CI environment variables</li>
 *   <li>Maven profile properties ({@code -Dprofile.key=value}, set by Maven profiles)</li>
 *   <li>Environment-specific property file ({@code config/<env>.properties})</li>
 *   <li>Default configuration file ({@code config/default.properties})</li>
 * </ol>
 */
public final class ConfigManager {

    private static final String DEFAULT_CONFIG_RESOURCE = "config/default.properties";
    private static final String PROFILE_PREFIX = "profile.";

    private static final class Holder {
        private static final ConfigManager INSTANCE = fromRuntime();
    }

    private final Environment environment;
    private final SupportedBrowser browser;
    private final boolean headless;
    private final String baseUrl;
    private final String adminEventsUrl;
    private final String apiBaseUrl;
    private final double defaultTimeoutMs;
    private final double assertionTimeoutMs;
    private final double slowMoMs;
    private final int viewportWidth;
    private final int viewportHeight;

    // Retained solely for on-demand credential resolution (fail-fast when accessed).
    private final Properties cliProperties;
    private final Map<String, String> envVariables;

    private ConfigManager(Properties cliProperties,
                          Map<String, String> envVariables,
                          Properties profileProperties,
                          Properties envFileProperties,
                          Properties defaultFileProperties) {
        this.cliProperties = copyProperties(cliProperties);
        this.envVariables = Map.copyOf(envVariables);

        String rawEnv = resolve(
                "env", new String[]{"ENV", "TEST_ENV"},
                this.cliProperties, this.envVariables, profileProperties, new Properties(), defaultFileProperties
        );
        this.environment = Environment.fromString(rawEnv);

        Properties activeEnvProps = (envFileProperties != null)
                ? envFileProperties
                : loadClasspathProperties(this.environment.propertiesFile(), true);

        this.browser = SupportedBrowser.fromString(requireResolved(
                "browser", new String[]{"BROWSER"},
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));

        this.headless = parseStrictBoolean("headless", requireResolved(
                "headless", new String[]{"HEADLESS"},
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));

        this.baseUrl = validateHttpUrl("baseUrl", requireResolved(
                "baseUrl", new String[]{"BASE_URL"},
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));

        this.adminEventsUrl = validateHttpUrl("adminEventsUrl", requireResolved(
                "adminEventsUrl", new String[]{"ADMIN_EVENTS_URL"},
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));

        this.apiBaseUrl = stripTrailingSlash(validateHttpUrl("apiBaseUrl", requireResolved(
                "apiBaseUrl", new String[]{"API_BASE_URL"},
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        )));

        this.defaultTimeoutMs = parsePositiveDouble("timeout.defaultMs", requireResolved(
                "timeout.defaultMs", new String[]{"TIMEOUT_DEFAULT_MS"},
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));

        this.assertionTimeoutMs = parsePositiveDouble("timeout.assertionMs", requireResolved(
                "timeout.assertionMs", new String[]{"TIMEOUT_ASSERTION_MS"},
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));

        this.slowMoMs = parseNonNegativeDouble("slowMoMs", resolveOrDefault(
                "slowMoMs", new String[]{"SLOW_MO_MS"}, "0",
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));

        this.viewportWidth = parsePositiveInt("viewport.width", resolveOrDefault(
                "viewport.width", new String[]{"VIEWPORT_WIDTH"}, "1280",
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));

        this.viewportHeight = parsePositiveInt("viewport.height", resolveOrDefault(
                "viewport.height", new String[]{"VIEWPORT_HEIGHT"}, "720",
                this.cliProperties, this.envVariables, profileProperties, activeEnvProps, defaultFileProperties
        ));
    }

    public static ConfigManager getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Resolves configuration directly from caller-supplied sources.
     * Useful for deterministic unit tests of precedence and validation rules.
     */
    static ConfigManager resolve(Properties cliProperties,
                                 Map<String, String> envVariables,
                                 Properties profileProperties,
                                 Properties envFileProperties,
                                 Properties defaultFileProperties) {
        return new ConfigManager(
                cliProperties, envVariables, profileProperties, envFileProperties, defaultFileProperties
        );
    }

    private static ConfigManager fromRuntime() {
        Properties allSysProps = System.getProperties();
        Properties cliProps = new Properties();
        Properties profileProps = new Properties();

        for (String name : allSysProps.stringPropertyNames()) {
            String value = cleanValue(allSysProps.getProperty(name));
            if (value == null) {
                continue;
            }
            if (name.startsWith(PROFILE_PREFIX)) {
                profileProps.setProperty(name, value);
            } else {
                cliProps.setProperty(name, value);
            }
        }

        Properties defaultProps = loadClasspathProperties(DEFAULT_CONFIG_RESOURCE, true);
        return new ConfigManager(cliProps, System.getenv(), profileProps, null, defaultProps);
    }

    private static String resolve(String key,
                                  String[] envKeys,
                                  Properties cliProps,
                                  Map<String, String> envVars,
                                  Properties profileProps,
                                  Properties envFileProps,
                                  Properties defaultFileProps) {
        // 1. CLI system properties (-D)
        String value = cleanValue(cliProps.getProperty(key));
        if (value != null) {
            return value;
        }

        // 2. OS / CI environment variables
        for (String envKey : envKeys) {
            value = cleanValue(envVars.get(envKey));
            if (value != null) {
                return value;
            }
        }

        // 3. Maven profile properties (profile.*)
        value = cleanValue(profileProps.getProperty(PROFILE_PREFIX + key));
        if (value != null) {
            return value;
        }

        // 4. Environment-specific properties file
        value = cleanValue(envFileProps.getProperty(key));
        if (value != null) {
            return value;
        }

        // 5. Default properties file
        return cleanValue(defaultFileProps.getProperty(key));
    }

    private static String requireResolved(String key,
                                          String[] envKeys,
                                          Properties cliProps,
                                          Map<String, String> envVars,
                                          Properties profileProps,
                                          Properties envFileProps,
                                          Properties defaultFileProps) {
        String value = resolve(key, envKeys, cliProps, envVars, profileProps, envFileProps, defaultFileProps);
        if (value == null) {
            throw new IllegalStateException(
                    "Missing mandatory configuration '" + key
                            + "'. Provide via -D" + key
                            + ", environment variable " + String.join("/", envKeys)
                            + ", profile property " + PROFILE_PREFIX + key
                            + ", or config property files."
            );
        }
        return value;
    }

    private static String resolveOrDefault(String key,
                                           String[] envKeys,
                                           String fallback,
                                           Properties cliProps,
                                           Map<String, String> envVars,
                                           Properties profileProps,
                                           Properties envFileProps,
                                           Properties defaultFileProps) {
        String value = resolve(key, envKeys, cliProps, envVars, profileProps, envFileProps, defaultFileProps);
        return value != null ? value : fallback;
    }

    private String resolveCredential(String propertyKey, String envKey) {
        String value = cleanValue(cliProperties.getProperty(propertyKey));
        if (value != null) {
            return value;
        }
        value = cleanValue(envVariables.get(envKey));
        if (value != null) {
            return value;
        }
        throw new IllegalStateException(
                "Missing credential '" + propertyKey + "'. Credentials must NOT be stored in version-controlled "
                        + "files. Pass -D" + propertyKey + "=<value> or set OS/CI environment variable " + envKey + "."
        );
    }

    private static Properties loadClasspathProperties(String resourcePath, boolean required) {
        Properties props = new Properties();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) {
            cl = ConfigManager.class.getClassLoader();
        }
        try (InputStream is = cl.getResourceAsStream(resourcePath)) {
            if (is == null) {
                if (required) {
                    throw new IllegalStateException(
                            "Configuration resource not found on classpath: " + resourcePath
                    );
                }
                return props;
            }
            props.load(is);
            return props;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load configuration resource: " + resourcePath, e);
        }
    }

    private static String cleanValue(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        // Ignore blank values and unresolved Maven placeholders such as "${browser}"
        if (trimmed.isEmpty() || (trimmed.startsWith("${") && trimmed.endsWith("}"))) {
            return null;
        }
        return trimmed;
    }

    private static Properties copyProperties(Properties source) {
        Properties copy = new Properties();
        if (source != null) {
            for (String name : source.stringPropertyNames()) {
                String value = cleanValue(source.getProperty(name));
                if (value != null) {
                    copy.setProperty(name, value);
                }
            }
        }
        return copy;
    }

    private static boolean parseStrictBoolean(String key, String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException(
                "Invalid boolean value '" + value + "' for '" + key + "'. Expected 'true' or 'false'."
        );
    }

    private static double parsePositiveDouble(String key, String value) {
        try {
            double parsed = Double.parseDouble(value);
            if (parsed <= 0 || Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                throw new IllegalArgumentException("'" + key + "' must be a positive number, got: " + value);
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value '" + value + "' for '" + key + "'.", e);
        }
    }

    private static double parseNonNegativeDouble(String key, String value) {
        try {
            double parsed = Double.parseDouble(value);
            if (parsed < 0 || Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                throw new IllegalArgumentException("'" + key + "' must be >= 0, got: " + value);
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value '" + value + "' for '" + key + "'.", e);
        }
    }

    private static int parsePositiveInt(String key, String value) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                throw new IllegalArgumentException("'" + key + "' must be a positive integer, got: " + value);
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer value '" + value + "' for '" + key + "'.", e);
        }
    }

    private static String validateHttpUrl(String key, String value) {
        try {
            URI uri = URI.create(value);
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException(
                        "Invalid URL '" + value + "' for '" + key + "'. Must be an absolute http/https URL."
                );
            }
            return value;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid URL '" + value + "' for '" + key + "'. Must be an absolute http/https URL.", e
            );
        }
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public Environment environment() {
        return environment;
    }

    public SupportedBrowser browser() {
        return browser;
    }

    public boolean headless() {
        return headless;
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String adminEventsUrl() {
        return adminEventsUrl;
    }

    public String apiBaseUrl() {
        return apiBaseUrl;
    }

    public double defaultTimeoutMs() {
        return defaultTimeoutMs;
    }

    public double assertionTimeoutMs() {
        return assertionTimeoutMs;
    }

    public double slowMoMs() {
        return slowMoMs;
    }

    public int viewportWidth() {
        return viewportWidth;
    }

    public int viewportHeight() {
        return viewportHeight;
    }

    public String userEmail() {
        return resolveCredential("user.email", "USER_EMAIL");
    }

    public String userPassword() {
        return resolveCredential("user.password", "USER_PASSWORD");
    }

    /**
     * Non-sensitive summary safe for CI/CD logs.
     */
    public String summary() {
        return String.format(
                "env=%s | browser=%s | headless=%s | baseUrl=%s | apiBaseUrl=%s | timeout=%.0fms | assertTimeout=%.0fms | viewport=%dx%d",
                environment.id(), browser.id(), headless, baseUrl, apiBaseUrl,
                defaultTimeoutMs, assertionTimeoutMs, viewportWidth, viewportHeight
        );
    }
}
