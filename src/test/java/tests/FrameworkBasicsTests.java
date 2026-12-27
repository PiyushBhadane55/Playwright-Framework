package tests;

import com.microsoft.playwright.assertions.LocatorAssertions;
import data.BookingData;
import data.EventData;
import data.TestData;
import data.UserCredentials;
import fixtures.PageManager;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FrameworkBasicsTests extends BaseTest {

    @Test(groups = {"smoke", "sanity", "regression", "ui"},
            description = "Create event - verify the book event")
    public void DemoTest() {
        PageManager pages = pages();
        UserCredentials user = TestData.defaultUser();
        EventData event = TestData.SAMPLE_EVENT;
        BookingData booking = TestData.SAMPLE_BOOKING;

        // Login
        pages.loginPage().login(user);
        assertThat(pages.homePage().getBrowseEventsLink()).isVisible();

        // Step 1 - create event
        pages.adminEventsPage().open(config.adminEventsUrl());
        pages.adminEventsPage().createEvent(event);
        assertThat(pages.adminEventsPage().getEventCreatedMessage()).isVisible();

        // Step 2 - find newly created event
        pages.adminEventsPage().goToEvents();
        assertThat(pages.eventsPage().getEventCards().first()).isVisible();
        System.out.println("event count: " + pages.eventsPage().getEventCount());

        assertThat(pages.eventsPage().getEventCardByTitle(event.title()))
                .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(config.defaultTimeoutMs() + 2000));
        int seatsNumBeforeBooking = pages.eventsPage().getAvailableSeatsCount(event.title());
        System.out.println("Seat num before booking: " + seatsNumBeforeBooking);

        // Step 3 - book ticket
        pages.eventsPage().clickBookNow(event.title());
        pages.bookingPage().confirmBooking(booking);

        // Confirmation page
        assertThat(pages.bookingConfirmationPage().getReservedMessage()).isVisible();
        String bookingRef = pages.bookingConfirmationPage().getBookingRef();
        System.out.println("Booking ref number: " + bookingRef);

        // Verify booking
        pages.bookingConfirmationPage().goToMyBookings();
        assertThat(pages.myBookingsPage().getBookingCardByRef(bookingRef)).isVisible();

        // Verify seat count reduction
        pages.myBookingsPage().goToEvents();
        assertThat(pages.eventsPage().getSeatsLocator(event.title()))
                .not().containsText(seatsNumBeforeBooking + " seats");

        int seatsNumAfterBooking = pages.eventsPage().getAvailableSeatsCount(event.title());
        System.out.println("Seat num After booking: " + seatsNumAfterBooking);
        Assert.assertTrue(seatsNumBeforeBooking > seatsNumAfterBooking);
    }
}
