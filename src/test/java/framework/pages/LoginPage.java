package framework.pages;

import framework.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // OrangeHRM locators
    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By errorAlert = By.cssSelector(".oxd-alert-content-text");
    private final By dashboardHeader = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicitWait")));
    }

    public void login(String user, String pass) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField)).clear();
        driver.findElement(usernameField).sendKeys(user);

        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField)).clear();
        driver.findElement(passwordField).sendKeys(pass);

        clickStaleSafe(loginButton);

        // Wait for either dashboard or error message
        try {
            wait.until(driver1 ->
                    driver1.findElements(dashboardHeader).size() > 0 ||
                    driver1.findElements(errorAlert).size() > 0
            );
        } catch (Exception e) {
            // Continue if wait times out
        }
    }

    private void clickStaleSafe(By locator) {
        int attempts = 0;
        while (attempts < 2) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
                return;
            } catch (StaleElementReferenceException e) {
                attempts++;
            }
        }
        // final try (let it throw if still failing)
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    public String getErrorMessage() {
        try {
            List<WebElement> errorElements = driver.findElements(errorAlert);
            if (errorElements.size() > 0) {
                return wait.until(ExpectedConditions.visibilityOf(errorElements.get(0))).getText();
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isLoginSuccessful() {
        try {
            return driver.getCurrentUrl().contains("/dashboard");
        } catch (Exception e) {
            return false;
        }
    }
}
