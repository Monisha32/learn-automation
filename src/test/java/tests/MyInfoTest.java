package tests;

import framework.core.BaseTest;
import framework.core.Config;
import framework.pages.LoginPage;
import framework.pages.MyInfoPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class MyInfoTest extends BaseTest {

    private LoginPage loginPage;
    private MyInfoPage myInfoPage;

    @BeforeMethod
    public void loginBeforeTest() {
        loginPage = new LoginPage(driver);
        myInfoPage = new MyInfoPage(driver);

        // Login with valid credentials before each test
        String validUsername = Config.get("login.valid.username");
        String validPassword = Config.get("login.valid.password");
        loginPage.login(validUsername, validPassword);

        Assert.assertTrue(loginPage.isLoginSuccessful(),
                "Login should be successful before running My Info tests");
    }

    @Test(priority = 1, description = "Verify navigation to My Info page")
    public void testNavigateToMyInfo() {
        myInfoPage.navigateToMyInfo();

        Assert.assertTrue(myInfoPage.isMyInfoPageDisplayed(),
                "My Info page should be displayed after navigation");
    }

    @Test(priority = 2, description = "Verify personal details are displayed")
    public void testPersonalDetailsDisplayed() {
        myInfoPage.navigateToMyInfo();

        String firstName = myInfoPage.getFirstName();
        String lastName = myInfoPage.getLastName();
        String employeeId = myInfoPage.getEmployeeId();

        // Fields may be empty or populated depending on OrangeHRM demo data
        Assert.assertNotNull(firstName, "First name field should be accessible");
        Assert.assertNotNull(lastName, "Last name field should be accessible");
        Assert.assertNotNull(employeeId, "Employee ID field should be accessible");
    }

    @Test(priority = 3, description = "Verify middle name can be retrieved")
    public void testMiddleNameRetrieval() {
        myInfoPage.navigateToMyInfo();

        String middleName = myInfoPage.getMiddleName();

        // Middle name can be empty, so just verify method works
        Assert.assertNotNull(middleName, "Middle name field should return a value (can be empty)");
    }

    @Test(priority = 4, description = "Verify employee ID field is accessible")
    public void testEmployeeIdDisplayed() {
        myInfoPage.navigateToMyInfo();

        String employeeId = myInfoPage.getEmployeeId();

        Assert.assertNotNull(employeeId,
                "Employee ID field should be accessible on My Info page");
    }
}
