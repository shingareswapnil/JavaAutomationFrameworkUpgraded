package com.automation.tests.regression;

import com.automation.framework.config.ConfigLoader;
import com.automation.framework.drivers.DriverManager;
import com.automation.framework.pages.LoginPage;
import com.automation.framework.utils.ExcelUtil;
import com.automation.tests.base.BaseTest;
import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * Sample Login tests demonstrating:
 * - Page Object usage
 * - AssertJ fluent assertions
 * - Allure annotations for rich reporting
 * - Data-driven testing with Excel
 */
@Epic("Authentication")
@Feature("Login")
public class LoginTest extends BaseTest {

    private LoginPage loginPage() {
        String baseUrl = ConfigLoader.getInstance().get("baseURL");
        LoginPage page = new LoginPage();
        page.navigateTo(baseUrl);
        return page;
    }

    @Test(description = "Valid login succeeds")
    @Story("Valid credentials")
    @Severity(SeverityLevel.BLOCKER)
    public void testValidLogin() {
        String username = ConfigLoader.getInstance().get("adminUsername");
        String password = ConfigLoader.getInstance().get("adminPassword");

        LoginPage page = loginPage();
        page.loginWith(username, password);

        Assertions.assertThat(page.isLoggedIn())
                .as("User should be logged in after valid credentials")
                .isTrue();
    }

    @Test(description = "Invalid login shows error message")
    @Story("Invalid credentials")
    @Severity(SeverityLevel.CRITICAL)
    public void testInvalidLogin() {
        LoginPage page = loginPage();
        page.loginWith("invalid@example.com", "wrongpassword");

        Assertions.assertThat(page.isErrorDisplayed())
                .as("Error message should appear for invalid credentials")
                .isTrue();
        Assertions.assertThat(page.getErrorMessage())
                .contains("Invalid");
    }

    @Test(description = "Login with blank credentials shows validation error")
    @Story("Empty credentials")
    @Severity(SeverityLevel.NORMAL)
    public void testBlankCredentialsLogin() {
        LoginPage page = loginPage();
        page.loginWith("", "");

        Assertions.assertThat(page.isErrorDisplayed()).isTrue();
    }

    /** Data-driven test reading from Excel. */
    @Test(description = "Data-driven login scenarios",
          dataProvider = "loginDataProvider")
    @Story("Data-driven scenarios")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginDataDriven(Map<String, String> testData) {
        LoginPage page = loginPage();
        page.loginWith(testData.get("username"), testData.get("password"));

        boolean expectedLogin = Boolean.parseBoolean(testData.get("expectedLogin"));
        Assertions.assertThat(page.isLoggedIn())
                .as("Login result mismatch for user: " + testData.get("username"))
                .isEqualTo(expectedLogin);
    }

    @DataProvider(name = "loginDataProvider")
    public Object[][] loginDataProvider() {
        String testFile = System.getProperty("user.dir")
                + "/src/test/resources/testdata/LoginData.xlsx";
        try (ExcelUtil excel = new ExcelUtil(testFile)) {
            return excel.getDataProviderArray("LoginData");
        }
    }
}
