package com.automation.framework.drivers;

import com.automation.framework.config.ConfigLoader;
import com.automation.framework.config.FrameworkConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Thread-safe WebDriver manager using ThreadLocal.
 * Uses WebDriverManager – NO manual driver binaries needed.
 *
 * Usage:
 *   DriverManager.initDriver();          // uses config defaults
 *   DriverManager.initDriver("firefox"); // override browser
 *   WebDriver driver = DriverManager.getDriver();
 *   DriverManager.quitDriver();
 */
public class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {}

    // ─── Public API ─────────────────────────────────────────────────────────

    public static void initDriver() {
        FrameworkConfig cfg = ConfigLoader.getInstance().getFrameworkConfig();
        initDriver(cfg.getBrowser());
    }

    public static void initDriver(String browser) {
        FrameworkConfig cfg = ConfigLoader.getInstance().getFrameworkConfig();
        WebDriver driver;

        if (cfg.isRemoteExecution()) {
            driver = createRemoteDriver(browser, cfg);
        } else {
            driver = createLocalDriver(browser, cfg);
        }

        driver.manage().window().maximize();
        driver.manage().deleteAllCookies();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(cfg.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(cfg.getPageLoadTimeout()));

        driverThreadLocal.set(driver);
        log.info("Driver initialised: {} | headless={} | thread={}", browser, cfg.isHeadless(), Thread.currentThread().getId());
    }

    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialised. Call DriverManager.initDriver() first.");
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            log.info("Driver quit and removed from ThreadLocal.");
        }
    }

    // ─── Private helpers ────────────────────────────────────────────────────

    private static WebDriver createLocalDriver(String browser, FrameworkConfig cfg) {
        return switch (browser.toLowerCase().trim()) {
            case "chrome" -> {
                WebDriverManager.chromedriver().setup();
                yield new ChromeDriver(buildChromeOptions(cfg));
            }
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                yield new FirefoxDriver(buildFirefoxOptions(cfg));
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                yield new EdgeDriver(buildEdgeOptions(cfg));
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }

    private static WebDriver createRemoteDriver(String browser, FrameworkConfig cfg) {
        try {
            return switch (browser.toLowerCase().trim()) {
                case "chrome"  -> new RemoteWebDriver(new URL(cfg.getGridUrl()), buildChromeOptions(cfg));
                case "firefox" -> new RemoteWebDriver(new URL(cfg.getGridUrl()), buildFirefoxOptions(cfg));
                case "edge"    -> new RemoteWebDriver(new URL(cfg.getGridUrl()), buildEdgeOptions(cfg));
                default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
            };
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Selenium Grid URL: " + cfg.getGridUrl(), e);
        }
    }

    private static ChromeOptions buildChromeOptions(FrameworkConfig cfg) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-notifications");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");
        if (cfg.isHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions(FrameworkConfig cfg) {
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--no-sandbox");
        options.setAcceptInsecureCerts(true);
        if (cfg.isHeadless()) {
            options.addArguments("--headless");
            options.addArguments("--width=1920");
            options.addArguments("--height=1080");
        }
        return options;
    }

    private static EdgeOptions buildEdgeOptions(FrameworkConfig cfg) {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--no-sandbox");
        if (cfg.isHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        return options;
    }
}
