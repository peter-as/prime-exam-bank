package nl.tudelft.ewi.group19a.primeexambank.selenium.tests;

import nl.tudelft.ewi.group19a.primeexambank.selenium.config.TestConfig;
import nl.tudelft.ewi.group19a.primeexambank.selenium.pages.ExamSearchPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ExamSearchTest extends BaseTest {

    private ExamSearchPage examSearchPage;

    @BeforeEach
    public void setup() {
        super.setup();
        examSearchPage = new ExamSearchPage(driver);
        examSearchPage.login(baseUrl, TestConfig.getProperty("selenium.user.admin.username"));
        examSearchPage.navigateTo(baseUrl, "/exams");
    }

    @Test
    public void testSearch() {
        examSearchPage.enterSearch("CSE2000");
        examSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("search=CSE2000"), "Expected search parameter to be present in URL");

        // Check if exams match the filters
        List<String> foundExams = examSearchPage.getFoundExams();
        assertEquals(1, foundExams.size());
        assertTrue(foundExams.contains("CSE2000 Exam"), "Expected exam to be present in search results");
    }

    @Test
    public void testTag() {
        examSearchPage.selectTag("CSE-2000");
        examSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("tags=CSE-2000"), "Expected tags parameter to be present in URL");

        // Check if exams match the filters
        List<String> foundExams = examSearchPage.getFoundExams();
        assertEquals(1, foundExams.size());
        assertTrue(foundExams.contains("CSE2000 Exam"), "Expected exam to be present in search results");
    }

    @Test
    public void testMultipleTags() {
        examSearchPage.selectTag("CSE-2000");
        examSearchPage.selectTag("CSE-1200");
        examSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("tags=CSE-2000,CSE-1200"), "Expected tags parameter to be present in URL");

        // Check that no results element is displayed
        assertDoesNotThrow(() -> driver.findElement(By.id("prime_no-exams")), "Expected no results element to be present");
    }

    @Test
    public void testDateRange() {
        examSearchPage.enterDateFilterLower("2020-05-28");
        examSearchPage.enterDateFilterUpper("2023-05-28");
        examSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("lowerDate=2020-05-28")
                && driver.getCurrentUrl().contains("upperDate=2023-05-28"),
                "Expected date filter parameters to be present in URL");

        // Check if exams match the filters
        List<String> foundExams = examSearchPage.getFoundExams();
        assertEquals(1, foundExams.size());
        assertTrue(foundExams.contains("CSE2000 Exam"), "Expected exam to be present in search results");
    }

    @Test
    public void testOwner() {
        examSearchPage.selectOwner("John CSE2000");
        examSearchPage.clickSearchButton();
        assertTrue(driver.getCurrentUrl().contains("owner=John%20CSE2000")
                || driver.getCurrentUrl().contains("owner=John CSE2000"), "Expected owner parameter to be present in URL");

        // Check if exams match the filters
        List<String> foundExams = examSearchPage.getFoundExams();
        assertEquals(1, foundExams.size());
        assertTrue(foundExams.contains("CSE2000 Exam"), "Expected exam to be present in search results");
    }

    @Test
    public void testAccess() {
        // Login as CSE1200 teacher
        examSearchPage.login(baseUrl, TestConfig.getProperty("selenium.user.teacher.username"));
        examSearchPage.navigateTo(baseUrl, "/exams");

        examSearchPage.enterSearch("CSE2000");
        examSearchPage.clickSearchButton();

        // Check that no results element is displayed
        assertDoesNotThrow(() -> driver.findElement(By.id("prime_no-exams")), "Expected no results element to be present");
    }

    @Test
    public void testNotLoggedIn() {
        // Logout
        driver.manage().deleteAllCookies();

        examSearchPage.navigateTo(baseUrl, "/exams");

        // Check that no access element is displayed
        assertDoesNotThrow(() -> driver.findElement(By.id("prime_not-logged-in")), "Expected no access element to be present");
    }
}
