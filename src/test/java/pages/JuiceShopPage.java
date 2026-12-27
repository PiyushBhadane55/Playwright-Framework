package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class JuiceShopPage extends BasePage {

    private final Locator projectWebsiteLink;
    private final Locator dismissCookieButton;
    private final Locator closeWelcomeBannerButton;
    private final Locator accountMenuButton;
    private final Locator loginMenuItem;
    private final Locator emailInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator loginError;

    public JuiceShopPage(Page page) {
        super(page);
        this.projectWebsiteLink = page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName("Visit official Website").setExact(true));
        this.dismissCookieButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("dismiss cookie message").setExact(true));
        this.closeWelcomeBannerButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Close Welcome Banner").setExact(true));
        this.accountMenuButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Show/hide account menu").setExact(true));
        this.loginMenuItem = page.getByRole(AriaRole.MENUITEM,
                new Page.GetByRoleOptions().setName("Go to login page").setExact(true));
        this.emailInput = page.getByRole(AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName("Text field for the login email").setExact(true));
        this.passwordInput = page.getByRole(AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName("Text field for the login password").setExact(true));
        this.loginButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Login").setExact(true));
        this.loginError = page.getByRole(AriaRole.ALERT);
    }

    public void openOnlineDemoFromProject(String projectUrl) {
        navigateTo(projectUrl);
        String projectWebsiteUrl = projectWebsiteLink.getAttribute("href");
        navigateTo(projectWebsiteUrl);
        navigateTo("https://demo.owasp-juice.shop/");
    }

    public void dismissInitialDialogs() {
        closeWelcomeBannerButton.click();
        dismissCookieButton.click();
    }

    public void openLoginPage() {
        accountMenuButton.click();
        loginMenuItem.click();
    }

    public void login(String email, String password) {
        emailInput.fill(email);
        passwordInput.fill(password);
        loginButton.click();
    }

    public Locator getLoginError() {
        return loginError;
    }
}
