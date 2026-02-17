package framework.core;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        driver = DriverFactory.createDriver();     // create new browser per test
        DriverFactory.setDriver(driver);           // store in ThreadLocal
        driver.get(Config.get("baseUrl"));         // open app
    }

    @AfterMethod
    public void tearDown() {
        WebDriver d = DriverFactory.getDriver();
        if (d != null) {
            d.quit();
            DriverFactory.removeDriver();
        }
    }
}
