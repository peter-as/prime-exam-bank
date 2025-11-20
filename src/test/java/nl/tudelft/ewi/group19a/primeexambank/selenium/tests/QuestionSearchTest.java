package nl.tudelft.ewi.group19a.primeexambank.selenium.tests;

import nl.tudelft.ewi.group19a.primeexambank.selenium.config.TestConfig;
import nl.tudelft.ewi.group19a.primeexambank.selenium.pages.QuestionSearchPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class QuestionSearchTest extends BaseTest {

    private QuestionSearchPage questionSearchPage;

    @BeforeEach
    public void setup() {
        super.setup();
        questionSearchPage = new QuestionSearchPage(driver);
        questionSearchPage.login(baseUrl, TestConfig.getProperty("selenium.user.admin.username"));
        questionSearchPage.navigateTo(baseUrl, "/questions");
    }

    @Test
    public void testSearch() {
        questionSearchPage.enterSearch("pancake");
        questionSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("search=pancake"), "Expected search parameter to be present in URL");

        // Check if questions match the filters
        List<String> foundQuestions = questionSearchPage.getFoundQuestions();
        assertEquals(1, foundQuestions.size());
        assertTrue(foundQuestions.contains("Do you like pancakes?"), "Expected question to be present in search results");
    }

    @Test
    public void testTag() {
        questionSearchPage.selectTag("CSE-2000");
        questionSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("tags=CSE-2000"), "Expected tags parameter to be present in URL");

        // Check if questions match the filters
        List<String> foundQuestions = questionSearchPage.getFoundQuestions();
        assertEquals(2, foundQuestions.size());
        assertTrue(foundQuestions.contains("Do you like cookies?"), "Expected question to be present in search results");
    }

    @Test
    public void testMultipleTags() {
        questionSearchPage.selectTag("CSE-2000");
        questionSearchPage.selectTag("CSE-1200");
        questionSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("tags=CSE-2000,CSE-1200"), "Expected tags parameter to be present in URL");

        // Check that no results element is displayed
        assertDoesNotThrow(() -> driver.findElement(By.id("prime_no-questions")), "Expected no results element to be present");
    }

    @Test
    public void testDateRange() {
        questionSearchPage.enterDateFilterLower("2020-05-28");
        questionSearchPage.enterDateFilterUpper("2023-05-28");
        questionSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("lowerDate=2020-05-28")
                        && driver.getCurrentUrl().contains("upperDate=2023-05-28"),
                "Expected date filter parameters to be present in URL");

        // Check if questions match the filters
        List<String> foundQuestions = questionSearchPage.getFoundQuestions();
        assertEquals(1, foundQuestions.size());
        assertTrue(foundQuestions.contains("Do you like pancakes?"), "Expected question to be present in search results");
    }

    @Test
    public void testStatisticsOnly() {
        questionSearchPage.clickStatisticsOnlyFilter();
        questionSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("statisticsOnly=true"),
                "Expected statistics only boolean to be present in URL");

        // Check if questions match the filters
        List<String> foundQuestions = questionSearchPage.getFoundQuestions();
        assertEquals(2, foundQuestions.size());
        assertTrue(foundQuestions.contains("Do you like cookies?"), "Expected question to be present in search results");
    }

    @Test
    public void testRirRange() {
        questionSearchPage.enterRirFilterLower(0.2f);
        questionSearchPage.enterRirFilterUpper(0.7f);
        questionSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("lowerRir=0.2")
                        && driver.getCurrentUrl().contains("upperRir=0.7"),
                "Expected rir filter parameters to be present in URL");

        // Check if questions match the filters
        List<String> foundQuestions = questionSearchPage.getFoundQuestions();
        assertEquals(4, foundQuestions.size());
        assertTrue(foundQuestions.contains("Do you like cookies?"), "Expected question to be present in search results");
    }

    @Test
    public void testDiffRange() {
        questionSearchPage.enterDiffFilterLower(0.5f);
        questionSearchPage.enterDiffFilterUpper(0.8f);
        questionSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("lowerDiff=0.5")
                        && driver.getCurrentUrl().contains("upperDiff=0.8"),
                "Expected difficulty filter parameters to be present in URL");

        // Check if questions match the filters
        List<String> foundQuestions = questionSearchPage.getFoundQuestions();
        assertEquals(5, foundQuestions.size());
        assertTrue(foundQuestions.contains("Do you like pancakes?"), "Expected question to be present in search results");
    }

    @Test
    public void testOwner() {
        questionSearchPage.selectOwner("John CSE2000");
        questionSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("owner=John%20CSE2000")
                || driver.getCurrentUrl().contains("owner=John CSE2000"), "Expected owner parameter to be present in URL");

        // Check if questions match the filters
        List<String> foundQuestions = questionSearchPage.getFoundQuestions();
        assertEquals(2, foundQuestions.size());
        assertTrue(foundQuestions.contains("Do you like pancakes?"), "Expected question to be present in search results");
    }

    @Test
    public void testAccess() {
        // Login as CSE1200 teacher
        questionSearchPage.login(baseUrl, TestConfig.getProperty("selenium.user.teacher.username"));
        questionSearchPage.navigateTo(baseUrl, "/questions");

        questionSearchPage.enterSearch("pancake");
        questionSearchPage.clickSearchButton();

        // Check that no results element is displayed
        assertDoesNotThrow(() -> driver.findElement(By.id("prime_no-questions")), "Expected no results element to be present");
    }

    @Test
    public void testNotLoggedIn() {
        // Logout
        driver.manage().deleteAllCookies();

        questionSearchPage.navigateTo(baseUrl, "/questions");

        // Check that no access element is displayed
        assertDoesNotThrow(() -> driver.findElement(By.id("prime_not-logged-in")), "Expected no access element to be present");
    }
}
