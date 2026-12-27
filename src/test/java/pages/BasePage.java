package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public abstract class BasePage {

    protected final Page page;
    private final Locator navEventsLink;

    protected BasePage(Page page) {
        this.page = page;
        this.navEventsLink = page.locator("#nav-events");
    }

    public void navigateTo(String url) {
        page.navigate(url);
    }

    public void goToEvents() {
        navEventsLink.click();
    }
}
