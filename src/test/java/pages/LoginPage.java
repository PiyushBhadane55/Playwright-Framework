package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import data.UserCredentials;

public class LoginPage extends BasePage {

    private final Locator emailInput;
    private final Locator passwordInput;
    private final Locator signInButton;

    public LoginPage(Page page) {
        super(page);
        this.emailInput = page.getByLabel("Email");
        this.passwordInput = page.getByLabel("Password");
        this.signInButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Sign in"));
    }

    public void open(String loginUrl) {
        navigateTo(loginUrl);
    }

    public void login(UserCredentials credentials) {
        login(credentials.email(), credentials.password());
    }

    public void login(String email, String password) {
        emailInput.fill(email);
        passwordInput.fill(password);
        signInButton.click();
    }
}
