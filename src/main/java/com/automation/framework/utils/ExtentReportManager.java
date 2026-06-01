package com.automation.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Thread-safe ExtentReports 5 manager.
 * Generates a timestamped Spark HTML report under target/reports/.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();

    private ExtentReportManager() {}

    public static synchronized void initReports() {
        if (extent != null) return;

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportPath = System.getProperty("user.dir") + "/target/reports/ExtentReport_" + timestamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setReportName("UI Automation Report");
        spark.config().setDocumentTitle("Test Results");
        spark.config().setEncoding("utf-8");
        spark.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Framework",  "Selenium 4 + TestNG");
        extent.setSystemInfo("Java",       System.getProperty("java.version"));
        extent.setSystemInfo("OS",         System.getProperty("os.name"));
        extent.setSystemInfo("Browser",    System.getProperty("browser", "chrome"));
        extent.setSystemInfo("Environment",System.getProperty("env",     "qa"));

        log.info("Extent report initialised: {}", reportPath);
    }

    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = description != null && !description.isBlank()
                ? extent.createTest(testName, description)
                : extent.createTest(testName);
        extentTestThreadLocal.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return extentTestThreadLocal.get();
    }

    public static synchronized void flushReports() {
        if (extent != null) {
            extent.flush();
        }
    }
}
