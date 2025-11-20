package nl.tudelft.ewi.group19a.primeexambank.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class QuestionSearchPage extends BasePage {

    @FindBy(id = "prime_search-bar")
    private WebElement searchBar;

    @FindBy(id = "prime_search-button")
    private WebElement searchButton;

    @FindBy(id = "prime_tags-bar-container")
    private WebElement tagsBarContainer;

    @FindBy(id = "prime_owner-filter")
    private WebElement ownerFilter;

    @FindBy(id = "prime_filter-statistics-only")
    private WebElement statisticsOnlyFilter;


    public QuestionSearchPage(WebDriver driver) {
        super(driver);
    }

    public void enterSearch(String search) {
        wait.until(ExpectedConditions.visibilityOf(searchBar));
        searchBar.clear();
        searchBar.sendKeys(search);
    }

    public void clickSearchButton() {
        wait.until(ExpectedConditions.elementToBeClickable(searchButton));
        searchButton.click();

        // Wait for the page to finish loading
        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }

    public void selectTag(String tag) {
        wait.until(ExpectedConditions.visibilityOf(tagsBarContainer));
        WebElement tagBox = tagsBarContainer.findElement(By.cssSelector("div:first-child"));
        wait.until(ExpectedConditions.elementToBeClickable(tagBox));
        tagBox.click();

        // Get the initial state of the tag search bar form
        WebElement tagForm = tagBox.findElement(By.cssSelector("div:first-child"));
        String initialState = tagForm.getAttribute("outerHTML");

        // Get all tag options from the tag search bar
        List<WebElement> tagsElements = tagBox.findElements(By.cssSelector("ul > li > a"));

        // Loop through all tag options and find the one that matches the given tag, then click it
        for (WebElement t : tagsElements) {
            if (t.getText().equals(tag)) {
                wait.until(ExpectedConditions.visibilityOf(t));
                t.click();

                // Wait for the tag search bar form to update, so we know the tag has been selected
                wait.until(driver -> !tagForm.getAttribute("outerHTML").equals(initialState));
                break;
            }
        }
    }

    public void enterDateFilterLower(String date) {
        // Use javascript to ensure cross-browser compatibility
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.getElementById('prime_filter-date-lower').value='" + date + "'");
    }

    public void enterDateFilterUpper(String date) {
        // Use javascript to ensure cross-browser compatibility
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.getElementById('prime_filter-date-upper').value='" + date + "'");
    }

    public void selectOwner(String owner) {
        wait.until(ExpectedConditions.elementToBeClickable(ownerFilter));
        ownerFilter.click();
        ownerFilter.sendKeys(owner);
    }

    public void clickStatisticsOnlyFilter() {
        // Use javascript to ensure cross-browser compatibility
        wait.until(ExpectedConditions.elementToBeClickable(statisticsOnlyFilter));
        statisticsOnlyFilter.click();
    }

    public void enterRirFilterLower(float rir) {
        // Use javascript to ensure cross-browser compatibility
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.getElementById('prime_filter-rir-lower').value='" + rir + "'");
    }

    public void enterRirFilterUpper(float rir) {
        // Use javascript to ensure cross-browser compatibility
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.getElementById('prime_filter-rir-upper').value='" + rir + "'");
    }

    public void enterDiffFilterLower(float diff) {
        // Use javascript to ensure cross-browser compatibility
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.getElementById('prime_filter-diff-lower').value='" + diff + "'");
    }

    public void enterDiffFilterUpper(float diff) {
        // Use javascript to ensure cross-browser compatibility
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.getElementById('prime_filter-diff-upper').value='" + diff + "'");
    }

    public List<String> getFoundQuestions() {
        return driver.findElements(By.cssSelector("#prime_list > li > a > div > div:first-child > div:first-child"))
                .stream().map(WebElement::getText).toList();
    }
}
