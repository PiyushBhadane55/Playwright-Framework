package config;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.Properties;

public class ConfigManagerTest {

    private Properties baseDefaults() {
        Properties defaults = new Properties();
        defaults.setProperty("env", "internal");
        defaults.setProperty("browser", "chrome");
        defaults.setProperty("headless", "true");
        defaults.setProperty("timeout.defaultMs", "8000");
        defaults.setProperty("timeout.assertionMs", "7000");
        return defaults;
    }

    private Properties baseEnvProps(String baseUrl, String adminUrl, String apiUrl) {
        Properties envProps = new Properties();
        envProps.setProperty("baseUrl", baseUrl);
        envProps.setProperty("adminEventsUrl", adminUrl);
        envProps.setProperty("apiBaseUrl", apiUrl);
        return envProps;
    }

    @Test(groups = {"smoke", "unit"})
    public void verifiesFullFiveTierPrecedenceOrder() {
        Properties defaults = baseDefaults();

        Properties envFile = baseEnvProps(
                "https://env.example.com/login",
                "https://env.example.com/admin/events",
                "https://api.env.example.com/"
        );
        envFile.setProperty("browser", "webkit");
        envFile.setProperty("headless", "false");
        envFile.setProperty("timeout.defaultMs", "11000");

        Properties profile = new Properties();
        profile.setProperty("profile.env", "beta");
        profile.setProperty("profile.browser", "firefox");
        profile.setProperty("profile.headless", "true");

        Map<String, String> osEnv = Map.of(
                "ENV", "uat",
                "BROWSER", "safari",
                "BASE_URL", "https://os.example.com/login"
        );

        Properties cli = new Properties();
        cli.setProperty("browser", "chromium");

        ConfigManager cfg = ConfigManager.resolve(cli, osEnv, profile, envFile, defaults);

        // Tier 1 (CLI) beats tiers 2-5
        Assert.assertEquals(cfg.browser(), SupportedBrowser.CHROMIUM);
        // Tier 2 (OS env) beats tiers 3-5
        Assert.assertEquals(cfg.environment(), Environment.UAT);
        Assert.assertEquals(cfg.baseUrl(), "https://os.example.com/login");
        // Tier 3 (profile) beats tiers 4-5
        Assert.assertTrue(cfg.headless());
        // Tier 4 (env file) beats tier 5 (default)
        Assert.assertEquals(cfg.defaultTimeoutMs(), 11000.0);
        Assert.assertEquals(cfg.apiBaseUrl(), "https://api.env.example.com"); // trailing slash stripped
        // Tier 5 (default) fallback
        Assert.assertEquals(cfg.assertionTimeoutMs(), 7000.0);
    }

    @Test(groups = {"smoke", "unit"})
    public void ignoresUnresolvedMavenPlaceholdersAndFallsBack() {
        Properties cli = new Properties();
        cli.setProperty("browser", "${browser}");
        cli.setProperty("headless", "${headless}");

        Properties profile = new Properties();
        profile.setProperty("profile.env", "${profile.env}");

        Properties envFile = baseEnvProps(
                "https://env.example.com/login",
                "https://env.example.com/admin/events",
                "https://api.env.example.com"
        );

        ConfigManager cfg = ConfigManager.resolve(cli, Map.of(), profile, envFile, baseDefaults());
        Assert.assertEquals(cfg.environment(), Environment.INTERNAL);
        Assert.assertEquals(cfg.browser(), SupportedBrowser.CHROMIUM);
        Assert.assertTrue(cfg.headless());
    }

    @Test(groups = {"smoke", "unit"}, expectedExceptions = IllegalArgumentException.class)
    public void failsFastOnInvalidEnvironment() {
        Properties cli = new Properties();
        cli.setProperty("env", "staging-unknown");
        ConfigManager.resolve(cli, Map.of(), new Properties(), new Properties(), baseDefaults());
    }

    @Test(groups = {"smoke", "unit"}, expectedExceptions = IllegalArgumentException.class)
    public void failsFastOnInvalidBrowser() {
        Properties cli = new Properties();
        cli.setProperty("browser", "internet-explorer");
        Properties envFile = baseEnvProps(
                "https://env.example.com/login",
                "https://env.example.com/admin/events",
                "https://api.env.example.com"
        );
        ConfigManager.resolve(cli, Map.of(), new Properties(), envFile, baseDefaults());
    }

    @Test(groups = {"smoke", "unit"}, expectedExceptions = IllegalArgumentException.class)
    public void failsFastOnInvalidBooleanHeadless() {
        Properties cli = new Properties();
        cli.setProperty("headless", "maybe");
        Properties envFile = baseEnvProps(
                "https://env.example.com/login",
                "https://env.example.com/admin/events",
                "https://api.env.example.com"
        );
        ConfigManager.resolve(cli, Map.of(), new Properties(), envFile, baseDefaults());
    }

    @Test(groups = {"smoke", "unit"}, expectedExceptions = IllegalStateException.class)
    public void failsFastOnMissingMandatoryUrl() {
        ConfigManager.resolve(new Properties(), Map.of(), new Properties(), new Properties(), baseDefaults());
    }

    @Test(groups = {"smoke", "unit"}, expectedExceptions = IllegalStateException.class)
    public void failsFastWhenCredentialMissing() {
        Properties envFile = baseEnvProps(
                "https://env.example.com/login",
                "https://env.example.com/admin/events",
                "https://api.env.example.com"
        );
        ConfigManager cfg = ConfigManager.resolve(new Properties(), Map.of(), new Properties(), envFile, baseDefaults());
        cfg.userPassword();
    }

    @Test(groups = {"smoke", "unit"})
    public void resolvesCredentialsFromCliAndOsEnvWithoutStoringInFiles() {
        Properties envFile = baseEnvProps(
                "https://env.example.com/login",
                "https://env.example.com/admin/events",
                "https://api.env.example.com"
        );
        Properties cli = new Properties();
        cli.setProperty("user.email", "cli@example.com");

        Map<String, String> osEnv = Map.of(
                "USER_EMAIL", "env@example.com",
                "USER_PASSWORD", "env-secret"
        );

        ConfigManager cfg = ConfigManager.resolve(cli, osEnv, new Properties(), envFile, baseDefaults());
        Assert.assertEquals(cfg.userEmail(), "cli@example.com");
        Assert.assertEquals(cfg.userPassword(), "env-secret");
    }
}
