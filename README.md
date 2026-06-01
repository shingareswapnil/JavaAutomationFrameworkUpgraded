# UI Automation Framework v2.0

Enterprise-grade Selenium 4 + TestNG framework following 2024/2025 industry standards.

---

## Tech Stack

| Layer | Library | Version |
|---|---|---|
| Browser automation | Selenium 4 | 4.21.0 |
| Driver management | WebDriverManager | 5.8.0 |
| Test runner | TestNG | 7.10.2 |
| Reporting | ExtentReports 5 + Allure | 5.1.2 / 2.27.0 |
| Logging | Log4j 2 | 2.23.1 |
| Excel data | Apache POI 5 | 5.2.5 |
| Fake test data | JavaFaker | 1.0.2 |
| Assertions | AssertJ | 3.25.3 |
| Config | Jackson YAML | 2.17.1 |
| Build | Maven | 3.9+ |
| Java | Java 17 | LTS |

---

## Project Structure

```
src/
├── main/java/com/automation/framework/
│   ├── config/
│   │   ├── ConfigLoader.java        # Loads YAML + env .properties
│   │   └── FrameworkConfig.java     # Config POJO
│   ├── core/
│   │   └── BasePage.java            # All page objects extend this
│   ├── drivers/
│   │   └── DriverManager.java       # ThreadLocal WebDriver (parallel-safe)
│   ├── listeners/
│   │   ├── RetryAnalyzer.java       # Auto-retry flaky tests
│   │   └── TestListener.java        # Global Extent + console logging
│   ├── pages/
│   │   └── LoginPage.java           # Sample page object
│   └── utils/
│       ├── DatabaseUtil.java        # JDBC helpers
│       ├── ExcelUtil.java           # POI 5 Excel reader
│       ├── ExtentReportManager.java # Thread-safe Extent 5
│       ├── ScreenshotUtil.java      # Auto-screenshot on failure
│       └── TestDataGenerator.java  # Faker-based test data
├── main/resources/
│   ├── config/
│   │   ├── framework-config.yaml   # Central config
│   │   ├── qa.properties           # QA environment values
│   │   └── staging.properties      # Staging environment values
│   └── log4j2.xml
└── test/java/com/automation/tests/
    ├── base/
    │   └── BaseTest.java            # All test classes extend this
    └── regression/
        └── LoginTest.java           # Sample test

testng-suites/
├── smoke-suite.xml
├── regression-suite.xml
└── parallel-suite.xml
```

---

## Running Tests

```bash
# Smoke suite (default)
mvn test -P smoke

# Full regression on staging with Firefox
mvn test -P regression -Denv=staging -Dbrowser=firefox

# Headless Chrome CI run
mvn test -P regression -Dbrowser=chrome -Dheadless=true

# Parallel execution (4 threads)
mvn test -P parallel

# Cross-browser in one command
mvn test -P parallel -Dheadless=true

# Retry flaky tests up to 2 times
mvn test -P regression -DretryCount=2
```

---

## Adding a New Page

1. Create a class in `src/main/java/com/automation/framework/pages/`
2. Extend `BasePage`
3. Declare `@FindBy` locators as private fields
4. Expose business-level methods (never raw Selenium in tests)

```java
public class CheckoutPage extends BasePage {

    @FindBy(id = "place-order-btn")
    private WebElement placeOrderButton;

    public void placeOrder() {
        click(placeOrderButton);
    }
}
```

---

## Adding a New Test

1. Create a class in `src/test/java/com/automation/tests/regression/`
2. Extend `BaseTest`
3. Use AssertJ for assertions, Allure annotations for reporting

```java
@Epic("Checkout") @Feature("Order")
public class CheckoutTest extends BaseTest {

    @Test @Severity(SeverityLevel.CRITICAL)
    public void testPlaceOrder() {
        CheckoutPage page = new CheckoutPage();
        page.placeOrder();
        Assertions.assertThat(page.isOrderConfirmed()).isTrue();
    }
}
```

---

## Data-Driven Tests

Place Excel files in `src/test/resources/testdata/`.

```java
@DataProvider(name = "loginData")
public Object[][] loginData() {
    try (ExcelUtil excel = new ExcelUtil("src/test/resources/testdata/LoginData.xlsx")) {
        return excel.getDataProviderArray("LoginData");
    }
}

@Test(dataProvider = "loginData")
public void testLogin(Map<String, String> data) {
    loginPage.loginWith(data.get("username"), data.get("password"));
}
```

---

## Reports

After the run, open:
- **Extent Report**: `target/reports/ExtentReport_<timestamp>.html`
- **Allure Report**: `mvn allure:serve` (opens browser automatically)
- **Logs**: `target/logs/automation.log`
- **Screenshots**: `target/screenshots/` (failures only)

---

## Key Upgrades from v1

| Old Framework | Upgraded Framework |
|---|---|
| Selenium 3.141 | Selenium 4.21 |
| Manual chromedriver.exe in repo | WebDriverManager (zero-config) |
| `System.setProperty("webdriver.chrome.driver", ...)` | Automatic via WDM |
| `DesiredCapabilities` (deprecated) | `ChromeOptions`, `FirefoxOptions` |
| ExtentReports 3 | ExtentReports 5 (Spark reporter) |
| TestNG 6.14 | TestNG 7.10 |
| Java 8 | Java 17 |
| `TimeUnit` implicit waits | `Duration` API |
| Windows-only path separators | Cross-platform `Paths.get()` |
| `WebDriverWait(driver, int)` | `WebDriverWait(driver, Duration)` |
| Single-threaded | ThreadLocal – parallel-safe |
| No retry logic | RetryAnalyzer |
| No Allure | Allure + Extent dual reporting |
| No CI/CD | GitHub Actions pipeline |
| POI 4 deprecated APIs | POI 5 + DataFormatter |
| MySQL connector 5 | MySQL connector 8 |
