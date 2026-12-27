package tests;

import com.microsoft.playwright.assertions.LocatorAssertions;
import data.BookingData;
import data.EventData;
import data.UserCredentials;
import fixtures.PageManager;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.DataProviderUtil;

import java.io.IOException;
import java.util.HashMap;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FrameworkBasicsTestsDataProvider extends BaseTest {
    @DataProvider(name = "eventBookingData")
    public Object[][] eventBookingData() throws IOException {
        return DataProviderUtil.getJsonDataToMap("/src/test/resources/eventBookingData.json");
    }

    @Test(dataProvider = "eventBookingData",
            groups = {"regression", "ui"},
            description = "Create event - verify the book event")
    public void DemoTest(HashMap<String, String> data) {
        PageManager pages = pages();
        String userEmail = data.get("userEmail");
        String userPassword = data.get("userPassword");
        UserCredentials user = new UserCredentials(
                (userEmail == null || userEmail.isBlank()) ? config.userEmail() : userEmail,
                (userPassword == null || userPassword.isBlank()) ? config.userPassword() : userPassword
        );
        EventData event = new EventData(
                data.get("eventTitle"),
                data.get("eventDescription"),
                data.get("eventCategory"),
                data.get("eventCity"),
                data.get("eventVenue"),
                data.get("eventDateTime"),
                data.get("eventPrice"),
                data.get("eventTotalSeats")
        );
        BookingData booking = new BookingData(
                data.get("bookingFullName"),
                data.get("bookingEmail"),
                data.get("bookingPhone")
        );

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
