package com.automation.framework.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retry analyzer – automatically retries failed tests up to MAX_RETRY times.
 *
 * Apply to a single test:
 *   @Test(retryAnalyzer = RetryAnalyzer.class)
 *
 * Apply globally via RetryListener (registered in testng-suites/*.xml).
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRY = Integer.parseInt(System.getProperty("retryCount", "1"));
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            log.warn("Retrying failed test '{}' – attempt {}/{}", result.getName(), retryCount, MAX_RETRY);
            return true;
        }
        return false;
    }
}
