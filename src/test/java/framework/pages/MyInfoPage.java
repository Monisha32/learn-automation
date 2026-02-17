package framework.pages;

import framework.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class MyInfoPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Navigation
    private final By myInfoMenuItem = By.xpath("//span[text()='My Info']");
    private final By pageHeader = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");

    // Personal Details tab
    private final By firstNameField = By.name("firstName");
    private final By middleNameField = By.name("middleName");
    private final By lastNameField = By.name("lastName");
    private final By employeeIdField = By.xpath("//label[text()='Employee Id']/parent::div/following-sibling::div/input");
    private final By saveButton = By.cssSelector("button[type='submit']");

    // Success/Error messages
    private final By successMessage = By.cssSelector(".oxd-toast-content--success");
    private final By errorMessage = By.cssSelector(".oxd-toast-content--error");

    public MyInfoPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicitWait")));
    }

    public void navigateToMyInfo() {
        wait.until(ExpectedConditions.elementToBeClickable(myInfoMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/pim/viewPersonalDetails"));
    }

    public boolean isMyInfoPageDisplayed() {
        try {
            return wait.until(ExpectedConditions.urlContains("/pim/viewPersonalDetails"));
        } catch (Exception e) {
            return false;
        }
    }

    public String getFirstName() {
        try {
            WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField));
            return field.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    public String getMiddleName() {
        try {
            WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(middleNameField));
            return field.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    public String getLastName() {
        try {
            WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameField));
            return field.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    public String getEmployeeId() {
        try {
            WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(employeeIdField));
            return field.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    public void updateFirstName(String firstName) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField));
        field.clear();
        field.sendKeys(firstName);
    }

    public void updateMiddleName(String middleName) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(middleNameField));
        field.clear();
        field.sendKeys(middleName);
    }

    public void updateLastName(String lastName) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameField));
        field.clear();
        field.sendKeys(lastName);
    }

    public void clickSave() {
        wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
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
}
