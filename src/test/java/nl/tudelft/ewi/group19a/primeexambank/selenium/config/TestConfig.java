package nl.tudelft.ewi.group19a.primeexambank.selenium.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Configuration class for Selenium tests.
 * Loads and manages test settings from properties file and provides
 * common configuration methods for test setup.
 */
public class TestConfig {

    private static final String CONFIG_FILE = "/selenium/test-config.properties";
    private static Properties properties;

    // Default values
    private static final int DEFAULT_TIMEOUT_IMPLICIT = 0;
    private static final int DEFAULT_TIMEOUT_PAGE = 5;
    private static final int DEFAULT_TIMEOUT_SCRIPT = 5;
    private static final int DEFAULT_WINDOW_WIDTH = 1920;
    private static final int DEFAULT_WINDOW_HEIGHT = 1080;
    private static final boolean DEFAULT_HEADLESS = true;

    static {
        loadProperties();
    }

    /**
     * Load properties from configuration file
     */
    private static void loadProperties() {
        properties = new Properties();
        try (InputStream input = TestConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException ex) {
            System.err.println("Unable to load test configuration: " + ex.getMessage());
        }
    }

    /**
     * Get implicit timeout in seconds
     *
     * @return timeout in seconds
     */
    public static int getImplicitTimeout() {
        try {
            return Integer.parseInt(properties.getProperty("selenium.timeout.implicit",
                    String.valueOf(DEFAULT_TIMEOUT_IMPLICIT)));
        } catch (NumberFormatException e) {
            return DEFAULT_TIMEOUT_IMPLICIT;
        }
    }

    /**
     * Get implicit timeout in seconds
     *
     * @return timeout in seconds
     */
    public static int getPageTimeout() {
        try {
            return Integer.parseInt(properties.getProperty("selenium.timeout.page", String.valueOf(DEFAULT_TIMEOUT_PAGE)));
        } catch (NumberFormatException e) {
            return DEFAULT_TIMEOUT_PAGE;
        }
    }

    /**
     * Get implicit timeout in seconds
     *
     * @return timeout in seconds
     */
    public static int getScriptTimeout() {
        try {
            return Integer.parseInt(properties.getProperty("selenium.timeout.script", String.valueOf(DEFAULT_TIMEOUT_SCRIPT)));
        } catch (NumberFormatException e) {
            return DEFAULT_TIMEOUT_SCRIPT;
        }
    }

    /**
     * Check if tests should run in headless mode
     *
     * @return true if headless mode is enabled
     */
    public static boolean isHeadless() {
        return Boolean.parseBoolean(properties.getProperty("selenium.headless", String.valueOf(DEFAULT_HEADLESS)));
    }

    /**
     * Get window width for browser
     *
     * @return window width in pixels
     */
    public static int getWindowWidth() {
        try {
            return Integer.parseInt(properties.getProperty("selenium.window.width", String.valueOf(DEFAULT_WINDOW_WIDTH)));
        } catch (NumberFormatException e) {
            return DEFAULT_WINDOW_WIDTH;
        }
    }

    /**
     * Get window height for browser
     *
     * @return window height in pixels
     */
    public static int getWindowHeight() {
        try {
            return Integer.parseInt(properties.getProperty("selenium.window.height", String.valueOf(DEFAULT_WINDOW_HEIGHT)));
        } catch (NumberFormatException e) {
            return DEFAULT_WINDOW_HEIGHT;
        }
    }

    /**
     * Get base URL of application
     *
     * @return base URL
     */
    public static String getBaseUrl() {
        return properties.getProperty("selenium.baseurl.host");
    }


    /**
     * Retrieves the value of a specified property from the loaded configuration.
     *
     * @param property the name of the property to retrieve
     * @return the value of the specified property, or null if the property does not exist
     */
    public static String getProperty(String property) {
        return properties.getProperty(property);
    }


    /**
     * Create ChromeOptions with configured settings
     *
     * @return configured ChromeOptions
     */
    public static ChromeOptions getChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        if (isHeadless()) {
            options.addArguments("--headless");
            options.addArguments("--disable-gpu");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        return options;
    }

    /**
     * Create FirefoxOptions with configured settings
     *
     * @return configured FirefoxOptions
     */
    public static FirefoxOptions getFirefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        if (isHeadless()) {
            options.addArguments("--headless");
        }

        return options;
    }

    /**
     * Configure the WebDriver with standard settings
     *
     * @param driver WebDriver instance to configure
     */
    public static void configureDriver(WebDriver driver) {
        // Set browser window size
        driver.manage().window().setSize(new Dimension(getWindowWidth(), getWindowHeight()));

        // Set timeouts
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(getImplicitTimeout()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(getPageTimeout()));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(getScriptTimeout()));

        // Delete cookies
        driver.manage().deleteAllCookies();
    }

}