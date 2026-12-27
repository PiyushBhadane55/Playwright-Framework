package tests;

import pages.JuiceShopPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.DataProviderUtil;

import java.io.IOException;
import java.util.HashMap;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class JuiceShopLoginTests extends BaseTest {

    @DataProvider(name = "randomJuiceShopCredentials")
    public Object[][] randomJuiceShopCredentials() throws IOException {
        return DataProviderUtil.getJsonDataToMap("/src/test/resources/suites/juiceShopLoginData.json");
    }

    @Test(dataProvider = "randomJuiceShopCredentials",
            groups = {"regression", "ui"},
            description = "Verify Juice Shop rejects two random, non-existent accounts")
    public void rejectsRandomCredentials(HashMap<String, String> data) {
        JuiceShopPage juiceShop = pages().juiceShopPage();
        juiceShop.openOnlineDemoFromProject("https://owasp.org/projects/juice-shop");
        juiceShop.dismissInitialDialogs();
        juiceShop.openLoginPage();
        juiceShop.login(data.get("email"), data.get("password"));

        assertThat(juiceShop.getLoginError()).isVisible();
        assertThat(juiceShop.getLoginError()).hasText("Invalid email or password.");
    }
}
