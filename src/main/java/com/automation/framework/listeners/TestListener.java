package com.automation.framework.listeners;

import com.automation.framework.utils.ExtentReportManager;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Global TestNG listener.
 * Hooks into test lifecycle to log to Extent and console.
 * Register in testng-suites/*.xml:
 *   <listeners>
 *     <listener class-name="com.automation.framework.listeners.TestListener"/>
 *   </listeners>
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("====== Suite: {} | Started ======", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("====== Suite: {} | Finished | Passed={} Failed={} Skipped={} ======",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info(">>> TEST STARTED: {}", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("<<< TEST PASSED: {}", result.getName());
        logToExtent(Status.PASS, result.getName() + " PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("<<< TEST FAILED: {} | {}", result.getName(), result.getThrowable().getMessage());
        logToExtent(Status.FAIL, result.getName() + " FAILED: " + result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("<<< TEST SKIPPED: {}", result.getName());
        logToExtent(Status.SKIP, result.getName() + " SKIPPED");
    }

    private void logToExtent(Status status, String message) {
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(status, message);
        }
    }
}
