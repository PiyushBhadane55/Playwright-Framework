package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class BookingConfirmationPage extends BasePage {

    private final Locator reservedMessage;
    private final Locator bookingRefText;
    private final Locator viewMyBookingsLink;

    public BookingConfirmationPage(Page page) {
        super(page);
        this.reservedMessage = page.getByText("Your tickets are reserved.");
        this.bookingRefText = page.locator(".booking-ref");
        this.viewMyBookingsLink = page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName("View My Bookings"));
    }

    public Locator getReservedMessage() {
        return reservedMessage;
    }

    public String getBookingRef() {
        return bookingRefText.innerText();
    }

    public void goToMyBookings() {
        viewMyBookingsLink.click();
    }
}
