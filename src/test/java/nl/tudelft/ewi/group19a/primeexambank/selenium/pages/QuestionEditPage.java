package nl.tudelft.ewi.group19a.primeexambank.selenium.pages;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.How;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class QuestionEditPage extends BasePage {

    @FindBy(how = How.CSS, using = "label.btn-outline-primary:nth-child(4)")
    WebElement editDutchButton;

    @FindBy(id = "latexDescriptionNL")
    WebElement dutchLatex;

    @FindBy(how = How.CSS, using = ".btn-success")
    WebElement saveButton;

    public QuestionEditPage(WebDriver driver) {
        super(driver);
    }

    public void clickDutchButton() {
        wait.until(ExpectedConditions.elementToBeClickable(editDutchButton));
        editDutchButton.click();

        wait.until(ExpectedConditions.visibilityOf(dutchLatex));
    }

    public void setDutchDescription(String dutchDescription) {
        dutchLatex.clear();
        dutchLatex.sendKeys(dutchDescription);
    }

    public void clickSaveButton() {
        wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        saveButton.click();

        wait.until(ExpectedConditions.urlMatches(".*questions/[0-9]+$"));
        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
    }

}
