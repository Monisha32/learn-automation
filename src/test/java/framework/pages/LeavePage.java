package framework.pages;

import framework.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class LeavePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Navigation
    private final By leaveMenuItem = By.xpath("//span[text()='Leave']");
    private final By applyMenuItem = By.xpath("//a[text()='Apply']");
    private final By myLeaveMenuItem = By.xpath("//a[text()='My Leave']");
    private final By leaveListMenuItem = By.xpath("//a[text()='Leave List']");

    // Apply Leave form
    private final By leaveTypeDropdown = By.xpath("//label[text()='Leave Type']/parent::div/following-sibling::div");
    private final By fromDateField = By.xpath("//label[text()='From Date']/parent::div/following-sibling::div//input");
    private final By toDateField = By.xpath("//label[text()='To Date']/parent::div/following-sibling::div//input");
    private final By commentsField = By.cssSelector("textarea[placeholder='Type comment here']");
    private final By applyButton = By.cssSelector("button[type='submit']");

    // Leave List
    private final By leaveRecords = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By noRecordsFound = By.xpath("//*[contains(text(),'No Records Found')]");

    // Success/Error messages
    private final By successMessage = By.cssSelector(".oxd-toast-content--success");
    private final By errorMessage = By.cssSelector(".oxd-toast-content--error");

    public LeavePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicitWait")));
    }

    public void navigateToLeave() {
        wait.until(ExpectedConditions.elementToBeClickable(leaveMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/leave"));
    }

    public void clickApply() {
        wait.until(ExpectedConditions.elementToBeClickable(applyMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/applyLeave"));
    }

    public void clickMyLeave() {
        wait.until(ExpectedConditions.elementToBeClickable(myLeaveMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/viewMyLeaveList"));
    }

    public void clickLeaveList() {
        wait.until(ExpectedConditions.elementToBeClickable(leaveListMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/viewLeaveList"));
    }

    public boolean isApplyLeavePageDisplayed() {
        try {
            return wait.until(ExpectedConditions.urlContains("/applyLeave"));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isLeaveListPageDisplayed() {
        try {
            return wait.until(ExpectedConditions.urlContains("/viewLeaveList")) ||
                   wait.until(ExpectedConditions.urlContains("/viewMyLeaveList"));
        } catch (Exception e) {
            return false;
        }
    }

    public void selectLeaveType(String leaveType) {
        wait.until(ExpectedConditions.elementToBeClickable(leaveTypeDropdown)).click();

        By leaveOption = By.xpath("//div[@role='option']//span[contains(text(),'" + leaveType + "')]");
        wait.until(ExpectedConditions.elementToBeClickable(leaveOption)).click();
    }

    public void enterFromDate(String date) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(fromDateField));
        field.clear();
        field.sendKeys(date);
    }

    public void enterToDate(String date) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(toDateField));
        field.clear();
        field.sendKeys(date);
    }

    public void enterComments(String comments) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(commentsField)).sendKeys(comments);
    }

    public void clickApplyButton() {
        wait.until(ExpectedConditions.elementToBeClickable(applyButton)).click();
    }

    public boolean isSuccessMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getSuccessMessage() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public int getLeaveRecordsCount() {
        try {
            // Wait for records to load
            Thread.sleep(2000);
            List<WebElement> records = driver.findElements(leaveRecords);
            return records.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean areLeaveRecordsDisplayed() {
        try {
            Thread.sleep(2000);
            return driver.findElements(leaveRecords).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isNoRecordsFoundDisplayed() {
        try {
            return driver.findElements(noRecordsFound).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
