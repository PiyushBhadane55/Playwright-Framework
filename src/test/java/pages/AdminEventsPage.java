package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import data.EventData;

public class AdminEventsPage extends BasePage {

    private final Locator titleInput;
    private final Locator descriptionInput;
    private final Locator categorySelect;
    private final Locator cityInput;
    private final Locator venueInput;
    private final Locator dateTimeInput;
    private final Locator priceInput;
    private final Locator totalSeatsInput;
    private final Locator addEventButton;
    private final Locator eventCreatedMessage;

    public AdminEventsPage(Page page) {
        super(page);
        this.titleInput = page.locator("#event-title-input");
        this.descriptionInput = page.getByPlaceholder("Describe the event…");
        this.categorySelect = page.getByLabel("Category");
        this.cityInput = page.getByLabel("City");
        this.venueInput = page.getByLabel("Venue");
        this.dateTimeInput = page.getByLabel("Event Date & Time");
        this.priceInput = page.getByLabel("Price ($)");
        this.totalSeatsInput = page.getByLabel("Total Seats");
        this.addEventButton = page.locator("#add-event-btn");
        this.eventCreatedMessage = page.getByText("Event Created");
    }

    public void open(String adminEventsUrl) {
        navigateTo(adminEventsUrl);
    }

    public void createEvent(EventData event) {
        titleInput.fill(event.title());
        descriptionInput.fill(event.description());
        categorySelect.selectOption(event.category());
        cityInput.fill(event.city());
        venueInput.fill(event.venue());
        dateTimeInput.fill(event.dateTime());
        priceInput.fill(event.price());
        totalSeatsInput.fill(event.totalSeats());
        addEventButton.click();
    }

    public Locator getEventCreatedMessage() {
        return eventCreatedMessage;
    }
}
