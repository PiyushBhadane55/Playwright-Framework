package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;


import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BasicsTests {

    //piyushB1@gmail.com
    //piyushB1@gmail.com
    Playwright playwright;
    Page page;
    Browser browser;

    @BeforeTest
    public void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.setDefaultTimeout(8000);
        page.navigate("https://eventhub.rahulshettyacademy.com/login");
        PlaywrightAssertions.setDefaultAssertionTimeout(7000);//Global assertion time out 7 sec
    }

    @Test(description = "Create event - verfiy the book event")
    public void DemoTest() {
        page.getByLabel("Email").fill("piyushB1@gmail.com");
        page.getByPlaceholder("you@email.com").fill("piyushB1@gmail.com");
        page.getByLabel("Password").fill("piyushB1@gmail.com");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();

        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();

        //Step 1 - create event
        page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");

        page.locator("#event-title-input").fill("Piyush");
        page.getByPlaceholder("Describe the event…").fill("TEST");

        page.getByLabel("Category").selectOption("Sports");
        page.getByLabel("City").fill("Test City");
        page.getByLabel("Venue").fill("Test place");
        page.getByLabel("Event Date & Time").fill("2027-11-18T01:00");
        page.getByLabel("Price ($)").fill("1000");
        page.getByLabel("Total Seats").fill("100");
        page.locator("#add-event-btn").click();

        //Event Created
        assertThat(page.getByText("Event Created")).isVisible();  //default 5 sec


        //Step 2 find new event created
        page.locator("#nav-events").click();
        Locator eventCards = page.getByTestId("event-card");
        assertThat(eventCards.first()).isVisible();   // waits for the list to load
        System.out.println("event count: " + eventCards.count());
        //visible of the card
        Locator targetCard = eventCards.filter(new Locator.FilterOptions().setHasText("Piyush"));
        assertThat(targetCard).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000));
        String seatsTextBeforeBooking = targetCard.getByText("seats").innerText();
        int seatsNumBeforeBooking = Integer.parseInt(seatsTextBeforeBooking.split(" ")[0]);
        System.out.println("Seat num before booking: " + seatsNumBeforeBooking);

        targetCard.getByTestId("book-now-btn").click();

        //Step 3 book ticket
        page.getByLabel("Full Name").fill("Test 1");
        page.getByPlaceholder("you@email.com").fill("teest@email.com");
        page.getByLabel("Phone Number").fill("+91 9511840613");
        page.getByRole(AriaRole.BUTTON, new com.microsoft.playwright.Page.GetByRoleOptions().setName("Confirm Booking")).click();

        //confirm page
        assertThat(page.getByText("Your tickets are reserved.")).isVisible();
        String bookingRef = page.locator(".booking-ref").innerText();
        System.out.println("Booking ref number: " + bookingRef);
//        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View My Bookings")).click();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("View My Bookings")).click();

        //verfiy booking
        Locator bookingCard = page.locator("#booking-card");
        Locator targetBookingCard = bookingCard.filter(new Locator.FilterOptions().setHasText(bookingRef));
        assertThat(targetBookingCard).isVisible();
        //count reduction count
        //count reduction count
        page.locator("#nav-events").click();

        Locator targetCardAfterBooking = page.getByTestId("event-card")
                .filter(new Locator.FilterOptions().setHasText("Piyush"));

// waits up to 7s for the seat count to change from the old value
        assertThat(targetCardAfterBooking.getByText("seats"))
                .not().containsText(seatsNumBeforeBooking + " seats");

        String seatsTextAfterBooking = targetCardAfterBooking.getByText("seats").innerText();
        System.out.println("Seat num After booking: " + seatsTextAfterBooking);

        int seatsNumAfterBooking = Integer.parseInt(seatsTextAfterBooking.split(" ")[0]);
        Assert.assertTrue(seatsNumBeforeBooking > seatsNumAfterBooking);
    }

    @AfterMethod
    public void teardown() {

    }


}
