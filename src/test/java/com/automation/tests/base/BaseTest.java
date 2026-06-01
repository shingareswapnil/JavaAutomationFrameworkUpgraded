package com.automation.tests.base;

import com.automation.framework.config.ConfigLoader;
import com.automation.framework.drivers.DriverManager;
import com.automation.framework.utils.ExtentReportManager;
import com.automation.framework.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import io.qameta.allure.Attachment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;

/**
 * Base class for all test classes.
 * Handles driver lifecycle, reporting (Extent + Allure), and screenshots.
 *
 * Usage:
 *   public class LoginTest extends BaseTest {
 *       @Test
 *       public void testLogin() { ... }
 *   }
 *
 * Override getBrowser() in a subclass to specify a different browser.
 */
public abstract class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    protected ExtentTest extentTest;

    /** Override in a subclass to change the browser for that class only. */
    protected String getBrowser() {
        return ConfigLoader.getInstance().getFrameworkConfig().getBrowser();
    }

    // ─── Suite lifecycle ─────────────────────────────────────────────────────

    @BeforeSuite(alwaysRun = true)
    public void initSuite() {
        ExtentReportManager.initReports();
        log.info("===== Test Suite Started =====");
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        ExtentReportManager.flushReports();
        log.info("===== Test Suite Finished =====");
    }

    // ─── Test lifecycle ──────────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        DriverManager.initDriver(getBrowser());
        extentTest = ExtentReportManager.createTest(method.getName(),
                method.getAnnotation(Test.class) != null
                        ? method.getAnnotation(Test.class).description()
                        : "");
        log.info(">>> TEST STARTED: {}", method.getName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getName();

        switch (result.getStatus()) {
            case ITestResult.SUCCESS -> {
                extentTest.log(Status.PASS, testName + " PASSED");
                log.info("<<< TEST PASSED: {}", testName);
            }
            case ITestResult.FAILURE -> {
                byte[] screenshot = attachScreenshot(testName);
                extentTest.log(Status.FAIL, result.getThrowable());
                extentTest.addScreenCaptureFromBase64String(
                        java.util.Base64.getEncoder().encodeToString(screenshot), "Failure Screenshot");
                log.error("<<< TEST FAILED: {} | Cause: {}", testName, result.getThrowable().getMessage());
            }
            case ITestResult.SKIP -> {
                extentTest.log(Status.SKIP, testName + " SKIPPED: " + result.getThrowable());
                log.warn("<<< TEST SKIPPED: {}", testName);
            }
        }

        DriverManager.quitDriver();
    }

    // ─── Allure attachment ───────────────────────────────────────────────────

    @Attachment(value = "Screenshot on failure", type = "image/png")
    private byte[] attachScreenshot(String testName) {
        return ScreenshotUtil.captureAsBytes(testName);
    }
}
