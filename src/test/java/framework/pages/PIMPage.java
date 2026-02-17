package framework.pages;

import framework.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PIMPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Navigation
    private final By pimMenuItem = By.xpath("//span[text()='PIM']");
    private final By addEmployeeMenuItem = By.xpath("//a[text()='Add Employee']");
    private final By employeeListMenuItem = By.xpath("//a[text()='Employee List']");

    // Add Employee form
    private final By firstNameField = By.name("firstName");
    private final By middleNameField = By.name("middleName");
    private final By lastNameField = By.name("lastName");
    private final By employeeIdField = By.xpath("//label[text()='Employee Id']/parent::div/following-sibling::div/input");
    private final By createLoginCheckbox = By.cssSelector("input[type='checkbox']");
    private final By saveButton = By.cssSelector("button[type='submit']");

    // Employee List
    private final By employeeNameSearchField = By.xpath("//label[text()='Employee Name']/parent::div/following-sibling::div//input");
    private final By employeeIdSearchField = By.xpath("//label[text()='Employee Id']/parent::div/following-sibling::div/input");
    private final By searchButton = By.cssSelector("button[type='submit']");
    private final By employeeRecords = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By noRecordsFound = By.xpath("//*[contains(text(),'No Records Found')]");

    // Success/Error messages
    private final By successMessage = By.cssSelector(".oxd-toast-content--success");

    public PIMPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicitWait")));
    }

    public void navigateToPIM() {
        wait.until(ExpectedConditions.elementToBeClickable(pimMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/pim"));
    }

    public void clickAddEmployee() {
        wait.until(ExpectedConditions.elementToBeClickable(addEmployeeMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/addEmployee"));
    }

    public void clickEmployeeList() {
        wait.until(ExpectedConditions.elementToBeClickable(employeeListMenuItem)).click();
        wait.until(ExpectedConditions.urlContains("/viewEmployeeList"));
    }

    public boolean isAddEmployeePageDisplayed() {
        try {
            return wait.until(ExpectedConditions.urlContains("/addEmployee"));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEmployeeListPageDisplayed() {
        try {
            return wait.until(ExpectedConditions.urlContains("/viewEmployeeList"));
        } catch (Exception e) {
            return false;
        }
    }

    public void fillEmployeeDetails(String firstName, String middleName, String lastName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField)).sendKeys(firstName);
        driver.findElement(middleNameField).sendKeys(middleName);
        driver.findElement(lastNameField).sendKeys(lastName);
    }

    public String getGeneratedEmployeeId() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(employeeIdField))
                    .getAttribute("value");
        } catch (Exception e) {
            return "";
        }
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

    public void searchEmployeeByName(String employeeName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(employeeNameSearchField)).sendKeys(employeeName);
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();

        // Wait for search results or no records message
        try {
            wait.until(driver1 ->
                    driver1.findElements(employeeRecords).size() > 0 ||
                    driver1.findElements(noRecordsFound).size() > 0
            );
        } catch (Exception e) {
            // Continue if wait times out
        }
    }

    public void searchEmployeeById(String employeeId) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(employeeIdSearchField)).sendKeys(employeeId);
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();

        // Wait for search results or no records message
        try {
            wait.until(driver1 ->
                    driver1.findElements(employeeRecords).size() > 0 ||
                    driver1.findElements(noRecordsFound).size() > 0
            );
        } catch (Exception e) {
            // Continue if wait times out
        }
    }

    public int getEmployeeRecordsCount() {
        try {
            List<WebElement> records = driver.findElements(employeeRecords);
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
}
