package com.automation.framework.utils;

import com.automation.framework.drivers.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Screenshot utility.
 * - captureAsBytes()  → used by Allure @Attachment
 * - captureToFile()   → saves to target/screenshots/
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR = System.getProperty("user.dir") + "/target/screenshots/";

    private ScreenshotUtil() {}

    /** Capture screenshot as byte array (for Allure attachments). */
    public static byte[] captureAsBytes(String testName) {
        try {
            WebDriver driver = DriverManager.getDriver();
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            saveToFile(testName, bytes);
            return bytes;
        } catch (Exception e) {
            log.error("Screenshot capture failed for: {}", testName, e);
            return new byte[0];
        }
    }

    /** Save screenshot bytes to file and return the file path. */
    public static String captureToFile(String testName) {
        byte[] bytes = captureAsBytes(testName);
        return saveToFile(testName, bytes);
    }

    private static String saveToFile(String testName, byte[] bytes) {
        try {
            Path dir = Paths.get(SCREENSHOT_DIR);
            Files.createDirectories(dir);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName  = testName + "_" + timestamp + ".png";
            Path   filePath  = dir.resolve(fileName);

            Files.write(filePath, bytes);
            log.info("Screenshot saved: {}", filePath);
            return filePath.toString();
        } catch (IOException e) {
            log.error("Failed to save screenshot for: {}", testName, e);
            return "";
        }
    }
}
