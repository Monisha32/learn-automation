package framework.pages;

import framework.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class AdminPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Navigation
    private final By adminMenuItem = By.xpath("//span[text()='Admin']");
    private final By pageHeader = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");

    // User Management
    private final By addButton = By.cssSelector("button.oxd-button--secondary");
    private final By usernameSearchField = By.xpath("//label[text()='Username']/parent::div/following-sibling::div/input");
    private final By searchButton = By.cssSelector("button[type='submit']");
    private final By userRecords = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By noRecordsFound = By.xpath("//*[contains(text(),'No Records Found')]");

    // User roles and status filters
    private final By userRoleDropdown = By.xpath("//label[text()='User Role']/parent::div/following-sibling::div");
    private final By statusDropdown = By.xpath("//label[text()='Status']/parent::div/following-sibling::div");

    public AdminPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicitWait")));
    }

    public void navigateToAdmin() {
        wait.until(ExpectedConditions.elementToBeClickable(adminMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/admin"));
    }

    public boolean isAdminPageDisplayed() {
        try {
            return wait.until(ExpectedConditions.urlContains("/admin"));
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageHeader() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeader)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public void clickAddButton() {
        wait.until(ExpectedConditions.elementToBeClickable(addButton)).click();
    }

    public void searchUserByUsername(String username) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameSearchField)).clear();
        driver.findElement(usernameSearchField).sendKeys(username);
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();

        // Wait for search results or no records message
        try {
            wait.until(driver1 ->
                    driver1.findElements(userRecords).size() > 0 ||
                    driver1.findElements(noRecordsFound).size() > 0
            );
        } catch (Exception e) {
            // Continue if wait times out
        }
    }

    public int getUserRecordsCount() {
        try {
            // Wait a moment for records to load
            Thread.sleep(1000);
            List<WebElement> records = driver.findElements(userRecords);
            return records.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isNoRecordsFoundDisplayed() {
        try {
            return driver.findElements(noRecordsFound).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAddButtonDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(addButton)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean areUserRecordsDisplayed() {
        try {
            // Wait for records to load
            Thread.sleep(2000);
            return driver.findElements(userRecords).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
