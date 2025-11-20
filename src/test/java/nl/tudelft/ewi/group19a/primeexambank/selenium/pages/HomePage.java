package nl.tudelft.ewi.group19a.primeexambank.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.How;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class HomePage extends BasePage {

    @FindBy(how = How.CSS, using = "div.col-md-4 > div:nth-of-type(1) > ul.list-group")
    private WebElement courseList;

    @FindBy(how = How.CSS, using = "div.col-md-4 > div:nth-of-type(2) > ul.list-group")
    private WebElement examsList;

    @FindBy(how = How.CSS, using = "div.col-md-8 > div:nth-of-type(1) > ul.list-group")
    private WebElement editList;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public List<String> getCourses() {
        wait.until(ExpectedConditions.visibilityOf(courseList));
        By entriesLocator = By.cssSelector("li .item-title");
        return courseList.findElements(entriesLocator).stream().map(WebElement::getText).toList();
    }

    public List<String> getExams() {
        wait.until(ExpectedConditions.visibilityOf(examsList));
        By entriesLocator = By.cssSelector("li .item-title");
        return examsList.findElements(entriesLocator).stream().map(WebElement::getText).toList();
    }

    public List<String> getRecentEdits() {
        wait.until(ExpectedConditions.visibilityOf(editList));
        // TODO: implement this method once home page is done
        return null; // temporary return for compilation
    }
}
