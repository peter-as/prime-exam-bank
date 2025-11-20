package nl.tudelft.ewi.group19a.primeexambank.selenium.tests;

import nl.tudelft.ewi.group19a.primeexambank.selenium.config.TestConfig;
import nl.tudelft.ewi.group19a.primeexambank.selenium.pages.HomePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class HomeTest extends BaseTest {

    private HomePage homePage;

    @BeforeEach
    public void setup() {
        super.setup();
        homePage = new HomePage(driver);
        homePage.login(baseUrl, TestConfig.getProperty("selenium.user.teacher.username"));
    }

    @Test
    public void testCourses() {
        List<String> courses = homePage.getCourses();
        assertEquals(1, courses.size());
        assertTrue(courses.contains("CSE-1200 | READ"), "Expected course to be present in home page");
    }

    @Test
    public void testExams() {
        List<String> exams = homePage.getExams();
        assertEquals(1, exams.size());
        assertTrue(exams.contains("CSE1200 Exam"), "Expected exam to be present in home page");
    }

    @Test
    public void testRecents() {
        // TODO: implement this method once home page is done
    }
}
