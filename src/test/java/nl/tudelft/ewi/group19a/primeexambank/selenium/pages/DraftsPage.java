package nl.tudelft.ewi.group19a.primeexambank.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.How;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class DraftsPage extends BasePage {

    @FindBy(id = "prime_search-bar")
    private WebElement searchBar;

    @FindBy(id = "prime_search-button")
    private WebElement searchButton;

    @FindBy(id = "prime_tags-bar-container")
    private WebElement tagsBarContainer;

    @FindBy(id = "new-btn")
    private WebElement newButton;

    @FindBy(id = "drafts-btn")
    private WebElement myDraftsButton;

    @FindBy(id = "shared-btn")
    private WebElement sharedButton;

    @FindBy(id = "new-exam-btn")
    private WebElement newExamButton;

    @FindBy(id = "exam-title-view")
    private WebElement examTitleView;

    @FindBy(id = "exam-title-field")
    private WebElement examTitleField;

    @FindBy(id = "create-exam-btn")
    private WebElement createExamButton;

    @FindBy(id = "new-question-btn")
    private WebElement newQuestionButton;

    @FindBy(id = "sharedView")
    private WebElement sharedView;

    @FindBy(id = "draftsView")
    private WebElement draftsView;

    public DraftsPage(WebDriver driver) {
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

    public void clickNewButton() {
        wait.until(ExpectedConditions.elementToBeClickable(newButton));
        newButton.click();
        wait.until(ExpectedConditions.visibilityOf(newExamButton));
        wait.until(ExpectedConditions.visibilityOf(newQuestionButton));
    }

    public void clickNewExamButton() {
        wait.until(ExpectedConditions.elementToBeClickable(newExamButton));
        newExamButton.click();

        // wait until view of exam title field and create exam button are shown after clicking the New Exam button
        wait.until(ExpectedConditions.visibilityOf(examTitleView));
    }

    public void enterExamTitle(String title) {
        wait.until(ExpectedConditions.elementToBeClickable(examTitleField));
        examTitleField.clear();
        examTitleField.sendKeys(title);
    }

    public void clickCreateExamButton() {
        wait.until(ExpectedConditions.elementToBeClickable(createExamButton));
        createExamButton.click();

        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }

    public void clickNewQuestionButton() {
        wait.until(ExpectedConditions.elementToBeClickable(newQuestionButton));
        newQuestionButton.click();

        // Wait for the page to finish loading
        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }

    public void clickMyDraftsButton() {
        wait.until(ExpectedConditions.visibilityOf(myDraftsButton));
        myDraftsButton.click();
        wait.until(ExpectedConditions.invisibilityOf(sharedView));
        wait.until(ExpectedConditions.visibilityOf(draftsView));
    }

    public void clickSharedButton() {
        wait.until(ExpectedConditions.visibilityOf(sharedButton));
        sharedButton.click();
        wait.until(ExpectedConditions.visibilityOf(sharedView));
        wait.until(ExpectedConditions.invisibilityOf(draftsView));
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

    public List<String> getFoundQuestions() {
        return driver.findElements(By.cssSelector("#questions_list > li > a > div > div:first-child > div:first-child"))
                .stream().map(WebElement::getText).toList();
    }

    public List<String> getFoundExams() {
        return driver.findElements(By.cssSelector("#exams_list > li > a > div > div:first-child > div:first-child"))
                .stream().map(WebElement::getText).toList();
    }

    public boolean isExamsListEmpty() {
        return driver.findElements(By.cssSelector("#exams_list > li")).isEmpty();
    }

    public boolean isQuestionsListEmpty() {
        return driver.findElements(By.cssSelector("#questions_list > li")).isEmpty();
    }

}
