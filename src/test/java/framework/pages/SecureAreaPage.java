package framework.pages;

import framework.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SecureAreaPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // OrangeHRM Dashboard locators
    private final By dashboardHeader = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
    private final By userDropdown = By.cssSelector(".oxd-userdropdown");
    private final By logoutLink = By.linkText("Logout");

    public SecureAreaPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicitWait")));
    }

    public boolean isDashboardDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardHeader)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getDashboardHeaderText() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardHeader)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public void logout() {
        // Click user dropdown
        wait.until(ExpectedConditions.elementToBeClickable(userDropdown)).click();

        // Click logout link
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink)).click();

        // Wait for login page to load
        wait.until(driver1 -> driver1.getCurrentUrl().contains("/login"));
    }

    public boolean isLoggedOut() {
        try {
            return driver.getCurrentUrl().contains("/login");
        } catch (Exception e) {
            return false;
        }
    }
}
