package nl.tudelft.ewi.group19a.primeexambank.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.How;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class QuestionPage extends BasePage {

    @FindBy(how = How.CSS, using = "a.btn")
    private WebElement editButton;

    @FindBy(how = How.CSS, using = ".btn-danger")
    private WebElement deleteButton;

    @FindBy(how = How.CSS, using = ".btn-success")
    private WebElement duplicateButton;

    @FindBy(how = How.CSS, using = ".btn-info")
    private WebElement statsButton;

    @FindBy(id = "versionsDropdown")
    private WebElement versionsDropdownButton;

    @FindBy(how = How.CSS, using = "#.dropdown-menu")
    private WebElement dropDownMenu;

    @FindBy(how = How.CSS, using = "label.btn:nth-child(4)")
    private WebElement viewDutchButton;

    public QuestionPage(WebDriver driver) {
        super(driver);
    }

    public void clickEditButton() {
        wait.until(ExpectedConditions.elementToBeClickable(editButton));
        editButton.click();

        // Wait for the page to finish loading
        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }

    public void clickDeleteButton() {
        wait.until(ExpectedConditions.elementToBeClickable(deleteButton));
        deleteButton.click();

        // Wait for the page to finish loading
        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }

    public void clickDuplicateButton() {
        wait.until(ExpectedConditions.elementToBeClickable(duplicateButton));
        duplicateButton.click();

        // Wait for the page to finish loading
        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }

    public void clickStatsButton() {
        wait.until(ExpectedConditions.elementToBeClickable(statsButton));
        statsButton.click();

        // Wait for the page to finish loading
        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }

    public void selectVersion(String version) {
        wait.until(ExpectedConditions.elementToBeClickable(versionsDropdownButton));
        versionsDropdownButton.click();

        // Get all version options from the versions dropdown
        List<WebElement> tagsElements = dropDownMenu.findElements(By.cssSelector("li > a"));

        // Loop through all version options and find the one that matches the given version, then click it
        for (WebElement v : tagsElements) {
            if (v.getText().equals(version)) {
                wait.until(ExpectedConditions.visibilityOf(v));
                v.click();

                // Wait for the page to finish loading
                wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                        .executeScript("return document.readyState").equals("complete"));
            }
        }
    }

    public void clickDutchButton() {
        wait.until(ExpectedConditions.elementToBeClickable(viewDutchButton));
        viewDutchButton.click();
    }

    public String getDutchDescription() {
        By containerLocator = By.cssSelector("#section-dutch .pdf-preview-container");
        getWait().until(ExpectedConditions.visibilityOfElementLocated(containerLocator));
        getWait().until(driver -> ((JavascriptExecutor) driver)
                .executeScript("return document.querySelector('#section-dutch .pdf-preview-container iframe') !== null"));
        WebElement iframe = driver.findElement(By.cssSelector("#section-dutch .pdf-preview-container iframe"));
        return iframe.getAttribute("src");
    }

}
