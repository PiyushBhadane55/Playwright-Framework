package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

public class MoreUITests {
    Playwright playwright;
    Browser browser;
    Page page;
    Page pageA;
    Page pageB;
    BrowserContext context;

    @BeforeMethod
    public void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        //Chrome Browser - incognito, browser
        context = browser.newContext();

        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));

        page = context.newPage();
        page.navigate("https://rahulshettyacademy.com/loginpagePractise/");

        BrowserContext context2 = browser.newContext();
        pageB = context2.newPage();

    }


    @AfterMethod()
    public void tearDown() {
        try {
            if (context != null) {
                context.tracing().stop(new Tracing.StopOptions()
                        .setPath(Paths.get("trace.zip")));
            }
        } finally {
            if (browser != null) {
                browser.close();
            }
            if (playwright != null) {
                playwright.close();
            }
        }
    }


    @Test
    public void ChildWindowHandle() {

        Locator blinkingText = page.locator(".blinkingText");
        Page newPage = context.waitForPage(() -> blinkingText.first().click());
        newPage.waitForLoadState();
        String childText = newPage.locator(".red").textContent();
        String emailId = childText.split("at ")[1].split(" ")[0];
        System.out.println(emailId);
        //New Page Handle Page. Where is Page???
        page.getByLabel("Username: ").fill(emailId);
        page.waitForTimeout(3000);
        System.out.println(page.getByLabel("Username: ").inputValue());

    }

    @Test
    public void UIControl() {
        Locator userRdBtn = page.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("User"));
        userRdBtn.click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click();
        Assert.assertTrue(userRdBtn.isChecked());

        Locator checkBoxTerm = page.getByRole(AriaRole.CHECKBOX,new Page.GetByRoleOptions().setName("I Agree to the terms and conditions"));
        checkBoxTerm.click();
        Assert.assertTrue(checkBoxTerm.isChecked());

        page.getByRole(AriaRole.COMBOBOX).selectOption("Teacher");

        page.waitForTimeout(3000);

    }

}