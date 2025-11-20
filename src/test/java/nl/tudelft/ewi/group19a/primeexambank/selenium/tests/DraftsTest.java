package nl.tudelft.ewi.group19a.primeexambank.selenium.tests;

import nl.tudelft.ewi.group19a.primeexambank.selenium.config.TestConfig;
import nl.tudelft.ewi.group19a.primeexambank.selenium.pages.DraftsPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DraftsTest extends BaseTest {

    private DraftsPage draftsPage;

    @BeforeEach
    public void setup() {
        super.setup();
        draftsPage = new DraftsPage(driver);
        draftsPage.login(baseUrl, TestConfig.getProperty("selenium.user.teacher.username"));
        draftsPage.navigateTo(baseUrl, "/drafts");
    }

    @Test
    public void testSearch() {
        draftsPage.enterSearch("kilobyte");
        draftsPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("search=kilobyte"));

        // Check if questions match the filters
        List<String> foundQuestions = draftsPage.getFoundQuestions();
        assertEquals(1, foundQuestions.size());
        assertTrue(foundQuestions.contains("How many bytes are there in a kilobyte?"));

        // Check if exams match the filters
        List<String> foundExams = draftsPage.getFoundExams();
        assertEquals(1, foundExams.size());
        assertTrue(foundExams.contains("CSE1200 Exam"));
    }

    @Test
    public void testTag() {
        draftsPage.selectTag("Bytes");
        draftsPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("tags=Bytes"));

        // Check if questions match the filters
        List<String> foundQuestions = draftsPage.getFoundQuestions();
        assertEquals(1, foundQuestions.size());
        assertTrue(foundQuestions.contains("How many bytes are there in a kilobyte?"));

        assertTrue(draftsPage.isExamsListEmpty(), "Expected exams list to be empty");
    }

    @Test
    public void testMultipleTags() {
        draftsPage.selectTag("Looooooong Tag");
        draftsPage.selectTag("Bytes");
        draftsPage.clickSearchButton();

        assertTrue(driver.getCurrentUrl().contains("Looooooong"));
        assertTrue(driver.getCurrentUrl().contains("Bytes"));

        // Check that no results are found
        assertTrue(draftsPage.isExamsListEmpty(), "Expected exams list to be empty");
        assertTrue(draftsPage.isQuestionsListEmpty(), "Expected questions list to be empty");
    }

    @Test
    public void testNewExam() {
        draftsPage.clickNewButton();
        draftsPage.clickNewExamButton();
        draftsPage.enterExamTitle("Exam title");
        draftsPage.clickCreateExamButton();

        assertTrue(driver.getCurrentUrl().contains("exams/4"));
    }

    @Test
    public void testNewQuestion() {
        draftsPage.clickNewButton();
        draftsPage.clickNewQuestionButton();
        assertTrue(driver.getCurrentUrl().contains("questions/6/edit"));
    }

    @Test
    public void testViews() {
        draftsPage.clickSharedButton();

        By sharedExamLocator = By.cssSelector("#shared_list > li:nth-child(1) > " +
                "a:nth-child(1) > div:nth-child(1) > div:nth-child(1) > div:nth-child(1)");
        draftsPage.getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#shared_list > li:nth-child(1) > " +
                        "a:nth-child(1) > div:nth-child(1) > div:nth-child(1) > div:nth-child(1)")));

        assertEquals("CSE1200 Exam Two", driver.findElement(sharedExamLocator).getText());

        draftsPage.clickMyDraftsButton();

        By ownExamLocator = By.cssSelector("#exams_list > li:nth-child(1) > " +
                "a:nth-child(1) > div:nth-child(1) > div:nth-child(1) > div:nth-child(1)");
        draftsPage.getWait().until(ExpectedConditions.visibilityOfElementLocated(ownExamLocator));

        By ownQuestionLocator = By.cssSelector("#questions_list > li:nth-child(1) > " +
                "a:nth-child(1) > div:nth-child(1) > div:nth-child(1) > div:nth-child(1)");
        draftsPage.getWait().until(ExpectedConditions.visibilityOfElementLocated(ownQuestionLocator));

        assertEquals("CSE1200 Exam", driver.findElement(ownExamLocator).getText());
        assertEquals("How many bytes are there in a kilobyte?", driver.findElement(ownQuestionLocator).getText());
    }

}
