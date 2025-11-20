package nl.tudelft.ewi.group19a.primeexambank.selenium.tests;

import nl.tudelft.ewi.group19a.primeexambank.selenium.config.TestConfig;
import nl.tudelft.ewi.group19a.primeexambank.selenium.pages.ExamSearchPage;
import nl.tudelft.ewi.group19a.primeexambank.selenium.pages.QuestionEditPage;
import nl.tudelft.ewi.group19a.primeexambank.selenium.pages.QuestionPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class QuestionTest extends BaseTest {

    private QuestionPage questionPage;
    private QuestionEditPage questionEditPage;

    @BeforeEach
    public void setup() {
        super.setup();
        questionPage = new QuestionPage(driver);
        questionEditPage = new QuestionEditPage(driver);
        questionPage.login(baseUrl, TestConfig.getProperty("selenium.user.teacher.username"));
        questionPage.navigateTo(baseUrl, "/questions/3");
    }

    @Test
    public void editTest() {
        questionPage.clickEditButton();
        assertTrue(driver.getCurrentUrl().contains("edit"));

        // Enter new description
        WebElement editEN = driver.findElement(By.id("latexDescriptionEN"));
        editEN.clear();
        editEN.sendKeys("Testing whether editing a question works properly!");

        // Press Save
        By buttonLocator = By.cssSelector(".btn-success");
        questionPage.getWait().until(ExpectedConditions.elementToBeClickable(buttonLocator));
        driver.findElement(buttonLocator).click();

        // Wait for the page to finish loading
        questionPage.getWait().until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));

        // Get description on question page
        By descriptionLocator = By.cssSelector("#section-english .pdf-preview-container iframe");
        questionPage.getWait().until(ExpectedConditions.visibilityOfElementLocated(descriptionLocator));
        WebElement description = driver.findElement(descriptionLocator);
        assertTrue(description.getAttribute("src").startsWith("blob:"));
    }

    @Test
    public void editDutchTest() {
        questionPage.clickEditButton();
        assertTrue(driver.getCurrentUrl().contains("edit"));

        questionEditPage.clickDutchButton();
        questionEditPage.setDutchDescription("Testen of het bewerken van een vraag goed werkt!");
        questionEditPage.clickSaveButton();
        questionPage.clickDutchButton();
        assertTrue(questionPage.getDutchDescription().startsWith("blob:"));
    }

    @Test
    public void statsButtonTest() {
        questionPage.login(baseUrl, TestConfig.getProperty("selenium.user.teacher2000.username"));
        questionPage.navigateTo(baseUrl, "/questions/1");
        questionPage.clickStatsButton();
        assertTrue(driver.getCurrentUrl().contains("/questions/1/stats"));
    }
}
