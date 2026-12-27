package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class MyBookingsPage extends BasePage {

    private final Locator bookingCards;

    public MyBookingsPage(Page page) {
        super(page);
        this.bookingCards = page.locator("#booking-card");
    }

    public Locator getBookingCardByRef(String bookingRef) {
        return bookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
    }
}
