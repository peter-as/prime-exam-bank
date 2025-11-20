package nl.tudelft.ewi.group19a.primeexambank.selenium.tests;

import nl.tudelft.ewi.group19a.primeexambank.selenium.pages.LoginPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeEach
    public void setup() {
        super.setup();
        loginPage = new LoginPage(driver);
    }

    @Test
    public void testSuccessfulLogin() {
        // Navigate to login page and perform login
        loginPage.login(baseUrl, "cse2000@domain.nl");

        assertTrue(driver.getCurrentUrl().equals(baseUrl + "/") || driver.getCurrentUrl().equals(baseUrl),
                "Expected to be redirected to home page");
    }
}
