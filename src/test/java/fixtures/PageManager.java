package fixtures;

import com.microsoft.playwright.Page;
import pages.AdminEventsPage;
import pages.BookingConfirmationPage;
import pages.BookingPage;
import pages.EventsPage;
import pages.HomePage;
import pages.JuiceShopPage;
import pages.LoginPage;
import pages.MyBookingsPage;

/**
 * Centralized, test-scoped factory that lazily creates and caches
 * one instance of each page object per {@link Page}.
 */
public class PageManager {

    private final Page page;

    private LoginPage loginPage;
    private HomePage homePage;
    private AdminEventsPage adminEventsPage;
    private EventsPage eventsPage;
    private BookingPage bookingPage;
    private BookingConfirmationPage bookingConfirmationPage;
    private MyBookingsPage myBookingsPage;
    private JuiceShopPage juiceShopPage;

    public PageManager(Page page) {
        this.page = page;
    }

    public LoginPage loginPage() {
        if (loginPage == null) {
            loginPage = new LoginPage(page);
        }
        return loginPage;
    }

    public HomePage homePage() {
        if (homePage == null) {
            homePage = new HomePage(page);
        }
        return homePage;
    }

    public AdminEventsPage adminEventsPage() {
        if (adminEventsPage == null) {
            adminEventsPage = new AdminEventsPage(page);
        }
        return adminEventsPage;
    }

    public EventsPage eventsPage() {
        if (eventsPage == null) {
            eventsPage = new EventsPage(page);
        }
        return eventsPage;
    }

    public BookingPage bookingPage() {
        if (bookingPage == null) {
            bookingPage = new BookingPage(page);
        }
        return bookingPage;
    }

    public BookingConfirmationPage bookingConfirmationPage() {
        if (bookingConfirmationPage == null) {
            bookingConfirmationPage = new BookingConfirmationPage(page);
        }
        return bookingConfirmationPage;
    }

    public MyBookingsPage myBookingsPage() {
        if (myBookingsPage == null) {
            myBookingsPage = new MyBookingsPage(page);
        }
        return myBookingsPage;
    }

    public JuiceShopPage juiceShopPage() {
        if (juiceShopPage == null) {
            juiceShopPage = new JuiceShopPage(page);
        }
        return juiceShopPage;
    }
}
