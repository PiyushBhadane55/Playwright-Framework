package tests;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import config.ConfigManager;
import fixtures.BrowserFactory;
import fixtures.PageManager;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

/**
 * Provides thread-safe, config-driven Playwright fixtures using {@link ConfigManager}
 * and {@link BrowserFactory}. Each test method runs in its own isolated
 * {@link BrowserContext}, {@link Page}, and {@link PageManager}.
 */
public class BaseTest {

    protected static final ThreadLocal<BrowserContext> CONTEXT_TL = new ThreadLocal<>();
    protected static final ThreadLocal<Page> PAGE_TL = new ThreadLocal<>();
    protected static final ThreadLocal<PageManager> PAGES_TL = new ThreadLocal<>();

    protected ConfigManager config;

    @BeforeSuite(alwaysRun = true)
    public void initSuite() {
        config = ConfigManager.getInstance();
        System.out.println("[ConfigManager] " + config.summary());
    }

    @BeforeMethod(alwaysRun = true)
    public void setUpTest() {
        if (config == null) {
            config = ConfigManager.getInstance();
        }
        BrowserContext context = BrowserFactory.createContext(config);
        Page page = BrowserFactory.createPage(context, config);
        PageManager pages = new PageManager(page);

        CONTEXT_TL.set(context);
        PAGE_TL.set(page);
        PAGES_TL.set(pages);

        pages.loginPage().open(config.baseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownTest() {
        BrowserContext context = CONTEXT_TL.get();
        try {
            if (context != null) {
                context.close();
            }
        } finally {
            CONTEXT_TL.remove();
            PAGE_TL.remove();
            PAGES_TL.remove();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void closeSuite() {
        BrowserFactory.closeAll();
    }

    protected Page page() {
        return PAGE_TL.get();
    }

    protected BrowserContext context() {
        return CONTEXT_TL.get();
    }

    protected PageManager pages() {
        return PAGES_TL.get();
    }
}
