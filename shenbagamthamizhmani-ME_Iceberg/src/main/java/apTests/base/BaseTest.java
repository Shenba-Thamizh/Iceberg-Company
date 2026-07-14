package apTests.base;

import apTests.utils.ConfigReader;
import apTests.utils.WaitUtils;
import apTests.utils.ScreenshotUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.*;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class BaseTest {
    protected WebDriver driver;
    protected static ConfigReader config;
    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    protected static ExtentReports extent;
    protected static ExtentTest test;

    @BeforeClass(alwaysRun = true)
    public void globalSetup() throws IOException {
        logger.info("Global setup started...");
        if (config == null) {
            config = new ConfigReader("src/main/resources/config.properties");
        }

        WebDriverManager.chromedriver().setup();

        // Ensure test-output folder exists
        File reportDir = new File("test-output");
        if (!reportDir.exists()) {
            reportDir.mkdirs();
        }

        // Initialize ExtentSparkReporter
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter("test-output/ExtentReport.html");
        sparkReporter.config().setReportName("Iceberg Automation Report");
        sparkReporter.config().setDocumentTitle("Automation Results");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        extent.setSystemInfo("Tester", "Shenba");
        extent.setSystemInfo("Environment", "QA");
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        test = extent.createTest(method.getName());

        ChromeOptions options = new ChromeOptions();
        //options.addArguments("--headless");          
    options.addArguments("--disable-gpu");      
    options.addArguments("--window-size=1920,1080");

    if (Boolean.parseBoolean(config.getProperty("headless"))) {
        options.addArguments("--headless");
        logger.info("Running in headless mode.");
    } else {
        logger.info("Running with visible browser.");
    }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
        //driver.manage().window().maximize();
        driver.get(config.getProperty("baseUrl"));

        // Try closing popup
        try {
            By closePopup = By.cssSelector(".popup-close, .modal-close, .close-button, .close");
            WaitUtils.waitForElementClickable(driver, closePopup, 5).click();
        } catch (Exception e) {
            logger.info("No popup appeared.");
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver != null) {
            if (result.getStatus() == ITestResult.FAILURE) {
                test.fail("Test failed: " + result.getThrowable());
                String path = ScreenshotUtils.captureScreenshot(driver, result.getName());
                if (path != null) {
                    test.addScreenCaptureFromPath(path);
                }
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                test.pass("Test passed");
            } else if (result.getStatus() == ITestResult.SKIP) {
                test.skip("Test skipped");
            }
            try {
                driver.quit();   // close browser
            } catch (Exception e) {
                logger.error("Error quitting driver: " + e.getMessage());
            } finally {
                driver = null;   // clear reference so Gradle doesn’t hang
            }
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDownReport() {
        try {
            if (driver != null) {
                driver.quit();
                driver = null;
                logger.info("Browser closed by fail-safe cleanup.");
            }
        } catch (Exception e) {
            logger.error("Error during browser cleanup: " + e.getMessage());
        } finally {
            if (extent != null) {
                extent.flush(); //  ensures ExtentReport.html is written
                System.out.println("Extent report generated at: " +
                    new File("test-output/ExtentReport.html").getAbsolutePath());
            }
        }
    }
}
