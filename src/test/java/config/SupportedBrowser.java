package config;

public enum SupportedBrowser {
    CHROMIUM("chromium"),
    FIREFOX("firefox"),
    WEBKIT("webkit");

    private final String id;

    SupportedBrowser(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static SupportedBrowser fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Browser cannot be null or blank. Valid values: chrome, chromium, firefox, webkit, safari");
        }
        return switch (value.trim().toLowerCase()) {
            case "chrome", "chromium" -> CHROMIUM;
            case "firefox" -> FIREFOX;
            case "webkit", "safari" -> WEBKIT;
            default -> throw new IllegalArgumentException(
                    "Invalid browser '" + value + "'. Valid values: chrome, chromium, firefox, webkit, safari");
        };
    }
}
