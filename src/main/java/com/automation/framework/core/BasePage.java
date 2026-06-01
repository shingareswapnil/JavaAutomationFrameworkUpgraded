package com.automation.framework.core;

import com.automation.framework.config.ConfigLoader;
import com.automation.framework.drivers.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Base class for all Page Objects.
 * Provides fluent, self-healing-ready wrappers over raw Selenium calls.
 * Extend this class in every page object – do not use WebDriver directly in tests.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Actions actions;
    protected final JavascriptExecutor js;
    private static final Logger log = LogManager.getLogger(BasePage.class);

    protected BasePage() {
        this.driver  = DriverManager.getDriver();
        int timeout  = ConfigLoader.getInstance().getFrameworkConfig().getExplicitWait();
        this.wait    = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        this.actions = new Actions(driver);
        this.js      = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    // ─── Navigation ─────────────────────────────────────────────────────────

    public void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
    }

    public String getCurrentUrl() { return driver.getCurrentUrl(); }
    public String getTitle()      { return driver.getTitle(); }

    // ─── Element interaction ─────────────────────────────────────────────────

    public void click(WebElement element) {
        waitForClickable(element);
        log.debug("Clicking: {}", element);
        element.click();
    }

    public void jsClick(WebElement element) {
        log.debug("JS click: {}", element);
        js.executeScript("arguments[0].click();", element);
    }

    public void type(WebElement element, String text) {
        waitForVisible(element);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element", text);
    }

    public void typeAndPressEnter(WebElement element, String text) {
        type(element, text);
        element.sendKeys(Keys.ENTER);
    }

    public String getText(WebElement element) {
        waitForVisible(element);
        return element.getText().trim();
    }

    public String getAttribute(WebElement element, String attribute) {
        waitForVisible(element);
        return element.getAttribute(attribute);
    }

    public boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    public boolean isEnabled(WebElement element) {
        return element.isEnabled();
    }

    public boolean isSelected(WebElement element) {
        return element.isSelected();
    }

    // ─── Dropdowns ───────────────────────────────────────────────────────────

    public void selectByVisibleText(WebElement element, String text) {
        new Select(element).selectByVisibleText(text);
    }

    public void selectByValue(WebElement element, String value) {
        new Select(element).selectByValue(value);
    }

    public void selectByIndex(WebElement element, int index) {
        new Select(element).selectByIndex(index);
    }

    public List<String> getDropdownOptions(WebElement element) {
        return new Select(element).getOptions()
                .stream().map(WebElement::getText).toList();
    }

    // ─── Waits ───────────────────────────────────────────────────────────────

    public WebElement waitForVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public boolean waitForInvisible(WebElement element) {
        return wait.until(ExpectedConditions.invisibilityOf(element));
    }

    public void waitForUrl(String partialUrl) {
        wait.until(ExpectedConditions.urlContains(partialUrl));
    }

    public void waitForTitle(String partialTitle) {
        wait.until(ExpectedConditions.titleContains(partialTitle));
    }

    // ─── Scroll ──────────────────────────────────────────────────────────────

    public void scrollToElement(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView({behavior:'smooth',block:'center'});", element);
    }

    public void scrollToTop() {
        js.executeScript("window.scrollTo(0, 0);");
    }

    public void scrollToBottom() {
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    // ─── Actions ─────────────────────────────────────────────────────────────

    public void hover(WebElement element) {
        actions.moveToElement(element).perform();
    }

    public void dragAndDrop(WebElement source, WebElement target) {
        actions.dragAndDrop(source, target).perform();
    }

    public void doubleClick(WebElement element) {
        actions.doubleClick(element).perform();
    }

    public void rightClick(WebElement element) {
        actions.contextClick(element).perform();
    }

    // ─── Frames ──────────────────────────────────────────────────────────────

    public void switchToFrame(WebElement frameElement) {
        driver.switchTo().frame(frameElement);
    }

    public void switchToFrame(String nameOrId) {
        driver.switchTo().frame(nameOrId);
    }

    public void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    // ─── Alerts ──────────────────────────────────────────────────────────────

    public void acceptAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    public void dismissAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();
    }

    public String getAlertText() {
        return wait.until(ExpectedConditions.alertIsPresent()).getText();
    }

    // ─── Windows ─────────────────────────────────────────────────────────────

    public void switchToNewWindow() {
        String current = driver.getWindowHandle();
        driver.getWindowHandles().stream()
              .filter(h -> !h.equals(current))
              .findFirst()
              .ifPresent(h -> driver.switchTo().window(h));
    }

    public void closeCurrentWindowAndSwitch() {
        driver.close();
        driver.switchTo().window(driver.getWindowHandles().iterator().next());
    }
}
