package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class EventsPage extends BasePage {

    private static final String SEATS_TEXT = "seats";
    private static final String BOOK_NOW_TEST_ID = "book-now-btn";

    private final Locator eventCards;

    public EventsPage(Page page) {
        super(page);
        this.eventCards = page.getByTestId("event-card");
    }

    public Locator getEventCards() {
        return eventCards;
    }

    public int getEventCount() {
        return eventCards.count();
    }

    public Locator getEventCardByTitle(String title) {
        return eventCards.filter(new Locator.FilterOptions().setHasText(title));
    }

    public Locator getSeatsLocator(String title) {
        return getEventCardByTitle(title).getByText(SEATS_TEXT);
    }

    public int getAvailableSeatsCount(String title) {
        String seatsText = getSeatsLocator(title).innerText().trim();
        return Integer.parseInt(seatsText.split(" ")[0]);
    }

    public void clickBookNow(String title) {
        getEventCardByTitle(title).getByTestId(BOOK_NOW_TEST_ID).click();
    }
}
