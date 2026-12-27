package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import data.BookingData;

public class BookingPage extends BasePage {

    private final Locator fullNameInput;
    private final Locator emailInput;
    private final Locator phoneInput;
    private final Locator confirmBookingButton;

    public BookingPage(Page page) {
        super(page);
        this.fullNameInput = page.getByLabel("Full Name");
        this.emailInput = page.getByPlaceholder("you@email.com");
        this.phoneInput = page.getByLabel("Phone Number");
        this.confirmBookingButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Confirm Booking"));
    }

    public void confirmBooking(BookingData booking) {
        confirmBooking(booking.fullName(), booking.email(), booking.phone());
    }

    public void confirmBooking(String fullName, String email, String phone) {
        fullNameInput.fill(fullName);
        emailInput.fill(email);
        phoneInput.fill(phone);
        confirmBookingButton.click();
    }
}
