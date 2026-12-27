package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class HomePage extends BasePage {

    private final Locator browseEventsLink;

    public HomePage(Page page) {
        super(page);
        this.browseEventsLink = page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName("Browse Events →"));
    }

    public Locator getBrowseEventsLink() {
        return browseEventsLink;
    }

    public void clickBrowseEvents() {
        browseEventsLink.click();
    }
}
