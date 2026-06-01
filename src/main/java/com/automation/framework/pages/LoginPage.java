package com.automation.framework.pages;

import com.automation.framework.core.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Sample Login Page Object.
 * Demonstrates the Page Object Model pattern with BasePage.
 *
 * Each page class:
 *  1. Extends BasePage
 *  2. Declares @FindBy locators as fields
 *  3. Exposes business-level methods (not raw Selenium calls)
 */
public class LoginPage extends BasePage {

    // ─── Locators ────────────────────────────────────────────────────────────

    @FindBy(id = "username")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(css = "button[type='submit']")
    private WebElement loginButton;

    @FindBy(css = ".error-message")
    private WebElement errorMessage;

    @FindBy(css = ".welcome-text")
    private WebElement welcomeText;

    // ─── Actions ─────────────────────────────────────────────────────────────

    public LoginPage enterUsername(String username) {
        type(usernameField, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordField, password);
        return this;
    }

    public void clickLogin() {
        click(loginButton);
    }

    /** Fluent login shortcut. */
    public void loginWith(String username, String password) {
        enterUsername(username)
                .enterPassword(password);
        clickLogin();
    }

    // ─── Assertions helpers ──────────────────────────────────────────────────

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isLoggedIn() {
        return isDisplayed(welcomeText);
    }

    public String getWelcomeText() {
        return getText(welcomeText);
    }
}
