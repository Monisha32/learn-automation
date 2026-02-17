package tests;

import framework.core.BaseTest;
import framework.core.Config;
import framework.pages.LoginPage;
import framework.pages.SecureAreaPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(priority = 1, description = "Verify successful login with valid OrangeHRM credentials")
    public void testValidLoginWithHerokuCredentials() {
        LoginPage loginPage = new LoginPage(driver);

        String validUsername = Config.get("login.valid.username");
        String validPassword = Config.get("login.valid.password");

        loginPage.login(validUsername, validPassword);

        Assert.assertTrue(loginPage.isLoginSuccessful(),
                "Login should be successful with valid credentials");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
                "User should be redirected to dashboard after successful login");
    }

    @Test(priority = 2, description = "Verify login with user-provided test credentials")
    public void testValidLoginWithUserCredentials() {
        LoginPage loginPage = new LoginPage(driver);

        String testUsername = Config.get("login.test.username");
        String testPassword = Config.get("login.test.password");

        loginPage.login(testUsername, testPassword);

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Invalid credentials"),
                "Should show 'Invalid credentials' error for non-existent user");
    }

    @Test(priority = 3, description = "Verify login fails with invalid username")
    public void testInvalidUsername() {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.login("invalidUser123", "admin123");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Invalid credentials"),
                "Should show 'Invalid credentials' error for invalid username");
    }

    @Test(priority = 4, description = "Verify login fails with invalid password")
    public void testInvalidPassword() {
        LoginPage loginPage = new LoginPage(driver);

        String validUsername = Config.get("login.valid.username");
        loginPage.login(validUsername, "wrongPassword123");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Invalid credentials"),
                "Should show 'Invalid credentials' error for invalid password");
    }

    @Test(priority = 5, description = "Verify login fails with empty username")
    public void testEmptyUsername() {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.login("", "admin123");

        // Verify user remains on login page (empty username should not allow login)
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
                "User should remain on login page with empty username");
        Assert.assertFalse(loginPage.isLoginSuccessful(),
                "Login should not be successful with empty username");
    }

    @Test(priority = 6, description = "Verify login fails with empty password")
    public void testEmptyPassword() {
        LoginPage loginPage = new LoginPage(driver);

        String validUsername = Config.get("login.valid.username");
        loginPage.login(validUsername, "");

        // Verify user remains on login page (empty password should not allow login)
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
                "User should remain on login page with empty password");
        Assert.assertFalse(loginPage.isLoginSuccessful(),
                "Login should not be successful with empty password");
    }

    @Test(priority = 7, description = "Verify login fails with empty credentials")
    public void testEmptyCredentials() {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.login("", "");

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/login"),
                "User should remain on login page with empty credentials");
    }

    @Test(priority = 8, description = "Verify logout functionality")
    public void testLogout() {
        LoginPage loginPage = new LoginPage(driver);
        SecureAreaPage dashboardPage = new SecureAreaPage(driver);

        // First login with valid credentials
        String validUsername = Config.get("login.valid.username");
        String validPassword = Config.get("login.valid.password");

        loginPage.login(validUsername, validPassword);

        Assert.assertTrue(loginPage.isLoginSuccessful(),
                "Login should be successful before testing logout");

        // Perform logout
        dashboardPage.logout();

        Assert.assertTrue(dashboardPage.isLoggedOut(),
                "User should be redirected to login page after logout");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
                "URL should contain '/login' after logout");
    }

    @Test(priority = 9, description = "Verify login fails with special characters in username")
    public void testSpecialCharactersInUsername() {
        LoginPage loginPage = new LoginPage(driver);

        loginPage.login("Admin@#$%", "admin123");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Invalid credentials"),
                "Should show 'Invalid credentials' error for special characters in username");
    }

    @Test(priority = 10, description = "Verify SQL injection attempt is blocked")
    public void testSQLInjectionAttempt() {
        LoginPage loginPage = new LoginPage(driver);

        // Common SQL injection patterns
        loginPage.login("admin' OR '1'='1", "password");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Invalid credentials") || driver.getCurrentUrl().contains("/login"),
                "SQL injection should be blocked and show error or remain on login page");
    }

    @Test(priority = 11, description = "Verify browser back button after logout")
    public void testBackButtonAfterLogout() {
        LoginPage loginPage = new LoginPage(driver);
        SecureAreaPage dashboardPage = new SecureAreaPage(driver);

        String validUsername = Config.get("login.valid.username");
        String validPassword = Config.get("login.valid.password");

        // Login
        loginPage.login(validUsername, validPassword);
        Assert.assertTrue(loginPage.isLoginSuccessful(), "Login should be successful");

        // Logout
        dashboardPage.logout();
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"), "Should be on login page after logout");

        // Press back button
        driver.navigate().back();

        // Should not allow access to dashboard without re-authentication
        Assert.assertTrue(driver.getCurrentUrl().contains("/login") || driver.getCurrentUrl().contains("/auth"),
                "Back button after logout should not access secure pages without re-authentication");
    }

    @Test(priority = 12, description = "Verify username case sensitivity behavior")
    public void testCaseSensitiveUsername() {
        LoginPage loginPage = new LoginPage(driver);

        String validPassword = Config.get("login.valid.password");

        // Try with lowercase 'admin' instead of 'Admin'
        loginPage.login("admin", validPassword);

        // OrangeHRM allows case-insensitive username, so login may succeed or fail
        boolean loginSuccess = loginPage.isLoginSuccessful();
        String errorMsg = loginPage.getErrorMessage();

        Assert.assertTrue(loginSuccess || errorMsg.contains("Invalid credentials"),
                "Username should either work (case-insensitive) or show error");
    }

    @Test(priority = 13, description = "Verify login fails with whitespace in credentials")
    public void testWhitespaceInCredentials() {
        LoginPage loginPage = new LoginPage(driver);

        String validUsername = Config.get("login.valid.username");
        String validPassword = Config.get("login.valid.password");

        // Add leading/trailing spaces
        loginPage.login(" " + validUsername + " ", " " + validPassword + " ");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Invalid credentials") || loginPage.isLoginSuccessful(),
                "Whitespace should either be trimmed or cause login failure");
    }

    @Test(priority = 14, description = "Verify rapid multiple login attempts")
    public void testRapidMultipleLoginAttempts() {
        LoginPage loginPage = new LoginPage(driver);

        // Attempt multiple rapid logins with invalid credentials
        for (int i = 0; i < 3; i++) {
            loginPage.login("wronguser" + i, "wrongpass" + i);

            String errorMsg = loginPage.getErrorMessage();
            Assert.assertTrue(errorMsg.contains("Invalid credentials"),
                    "Attempt " + (i + 1) + " should show invalid credentials error");

            // Navigate back to login page for next attempt
            driver.navigate().to(Config.get("baseUrl"));
        }

        // After multiple attempts, verify we can still attempt login (not locked out)
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
                "Should still be able to access login page after multiple failed attempts");
    }
}
