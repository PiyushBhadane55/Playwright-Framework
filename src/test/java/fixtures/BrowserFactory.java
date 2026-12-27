package fixtures;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import config.ConfigManager;
import config.SupportedBrowser;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Thread-safe Playwright browser factory designed for parallel TestNG execution.
 *
 * <p>Playwright Java objects are not thread-safe, so each worker thread receives
 * its own {@link Playwright} and {@link Browser} instance via {@link ThreadLocal}.
 * Every test method creates and disposes its own isolated {@link BrowserContext}.
 */
public final class BrowserFactory {

    private static final ThreadLocal<Playwright> PLAYWRIGHT_TL = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER_TL = new ThreadLocal<>();

    // Track all instances created across parallel worker threads for deterministic suite cleanup.
    private static final Queue<Browser> ALL_BROWSERS = new ConcurrentLinkedQueue<>();
    private static final Queue<Playwright> ALL_PLAYWRIGHTS = new ConcurrentLinkedQueue<>();

    private BrowserFactory() {
    }

    public static BrowserContext createContext(ConfigManager config) {
        PlaywrightAssertions.setDefaultAssertionTimeout(config.assertionTimeoutMs());
        Browser browser = getOrCreateBrowser(config);
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
                .setViewportSize(config.viewportWidth(), config.viewportHeight());
        return browser.newContext(contextOptions);
    }

    public static Page createPage(BrowserContext context, ConfigManager config) {
        Page page = context.newPage();
        page.setDefaultTimeout(config.defaultTimeoutMs());
        return page;
    }

    public static void closeCurrentThread() {
        Browser browser = BROWSER_TL.get();
        if (browser != null) {
            ALL_BROWSERS.remove(browser);
            safeCloseBrowser(browser);
            BROWSER_TL.remove();
        }
        Playwright playwright = PLAYWRIGHT_TL.get();
        if (playwright != null) {
            ALL_PLAYWRIGHTS.remove(playwright);
            safeClosePlaywright(playwright);
            PLAYWRIGHT_TL.remove();
        }
    }

    public static void closeAll() {
        BROWSER_TL.remove();
        PLAYWRIGHT_TL.remove();

        Browser browser;
        while ((browser = ALL_BROWSERS.poll()) != null) {
            safeCloseBrowser(browser);
        }
        Playwright playwright;
        while ((playwright = ALL_PLAYWRIGHTS.poll()) != null) {
            safeClosePlaywright(playwright);
        }
    }

    private static Browser getOrCreateBrowser(ConfigManager config) {
        Browser browser = BROWSER_TL.get();
        if (browser != null && browser.isConnected()) {
            return browser;
        }
        Playwright playwright = PLAYWRIGHT_TL.get();
        if (playwright == null) {
            playwright = Playwright.create();
            PLAYWRIGHT_TL.set(playwright);
            ALL_PLAYWRIGHTS.add(playwright);
        }
        browser = launch(playwright, config.browser(), config.headless(), config.slowMoMs());
        BROWSER_TL.set(browser);
        ALL_BROWSERS.add(browser);
        return browser;
    }

    private static Browser launch(Playwright playwright,
                                  SupportedBrowser browserType,
                                  boolean headless,
                                  double slowMoMs) {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setSlowMo(slowMoMs);
        return switch (browserType) {
            case FIREFOX -> playwright.firefox().launch(options);
            case WEBKIT -> playwright.webkit().launch(options);
            case CHROMIUM -> playwright.chromium().launch(options);
        };
    }

    private static void safeCloseBrowser(Browser browser) {
        try {
            browser.close();
        } catch (Exception ignored) {
            // Best-effort cleanup during teardown.
        }
    }

    private static void safeClosePlaywright(Playwright playwright) {
        try {
            playwright.close();
        } catch (Exception ignored) {
            // Best-effort cleanup during teardown.
        }
    }
}
