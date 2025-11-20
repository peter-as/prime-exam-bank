package nl.tudelft.ewi.group19a.primeexambank.selenium.tests;

import nl.tudelft.ewi.group19a.primeexambank.selenium.config.TestConfig;
import nl.tudelft.ewi.group19a.primeexambank.services.TestService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

import java.net.MalformedURLException;
import java.net.URL;

@TestPropertySource(locations = "classpath:application-test.properties")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BaseTest {

    @Autowired
    protected TestService testService;

    @LocalServerPort
    private int port;

    protected WebDriver driver;

    protected String baseUrl;

    @BeforeEach
    public void setup() {
        // Reset database and create fresh test data
        testService.createTestDataSQL();

        String browser = TestConfig.getProperty("selenium.browser");

        ChromeOptions chromeOptions = TestConfig.getChromeOptions();
        FirefoxOptions firefoxOptions = TestConfig.getFirefoxOptions();

        String seleniumUrl = System.getenv("SELENIUM_REMOTE_URL");

        if (seleniumUrl != null && !seleniumUrl.isEmpty()) {
            // CI pipeline - use remote driver
            try {
                driver = new RemoteWebDriver(new URL(seleniumUrl), chromeOptions);
            } catch (MalformedURLException e) {
                throw new RuntimeException("Invalid Selenium URL", e);
            }
        } else {
            // Local environment - use regular ChromeDriver or FirefoxDriver
            if (browser.equals("firefox")) {
                driver = new FirefoxDriver(firefoxOptions);
            } else if (browser.equals("chrome")) {
                driver = new ChromeDriver(chromeOptions);
            }
        }

        // Setup WebDriver
        TestConfig.configureDriver(this.driver);
        this.baseUrl = TestConfig.getBaseUrl() + this.port;
    }

    @AfterEach
    public void tearDown() {
        if (this.driver != null) {
            this.driver.quit();
        }
    }
}