package nl.tudelft.ewi.group19a.primeexambank.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    public WebDriverWait getWait() {
        return wait;
    }

    /**
     * Navigates to a specific URL by combining the base URL with the given path.
     *
     * @param baseUrl The base URL of the application
     * @param url     The specific path to navigate to
     */
    public void navigateTo(String baseUrl, String url) {
        driver.get(baseUrl + url);
        wait.until(ExpectedConditions.urlContains(url));
    }

    /**
     * Performs login operation by navigating to login page and submitting email.
     *
     * @param baseUrl The base URL of the application
     * @param email   The email address to login with
     */
    public void login(String baseUrl, String email) {
        navigateTo(baseUrl, "/login");
        WebElement emailField = driver.findElement(By.id("email"));
        WebElement loginButton = driver.findElement(By.id("login-button"));

        // Enter email
        wait.until(ExpectedConditions.visibilityOf(emailField));
        emailField.clear();
        emailField.sendKeys(email);

        // Press login button
        wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginButton.click();
        wait.until(ExpectedConditions.urlMatches("[0-9]$|[0-9]/$"));
    }
}
