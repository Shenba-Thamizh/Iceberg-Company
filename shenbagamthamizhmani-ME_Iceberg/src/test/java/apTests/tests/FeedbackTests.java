package apTests.tests;

import apTests.base.BaseTest;
import apTests.utils.ScreenshotUtils;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.openqa.selenium.By;

public class FeedbackTests extends BaseTest {

    @Test
    public void testHomePageTitle() {
        String title = driver.getTitle();
        String path = ScreenshotUtils.captureScreenshot(driver, "HomePageTitle");
        test.addScreenCaptureFromPath(path);
        Assert.assertTrue(title.contains("Rising Iceberg"),
            "Expected title to contain 'Rising Iceberg' but was: " + title);
    }

    @Test(timeOut = 30000)
    public void testNavigateAboutPage() {
        driver.findElement(By.linkText("About")).click();
        String path = ScreenshotUtils.captureScreenshot(driver, "AboutPage");
        test.addScreenCaptureFromPath(path);
        Assert.assertTrue(driver.getTitle().contains("About"));
    }

    @Test
    public void testNavigateServicesPage() {
        driver.findElement(By.linkText("Services")).click();
        String path = ScreenshotUtils.captureScreenshot(driver, "ServicesPage");
        test.addScreenCaptureFromPath(path);
        Assert.assertTrue(driver.getTitle().contains("Services"));
    }

    @Test
    public void testNavigateContactPage() {
        driver.findElement(By.linkText("Contact")).click();
        String path = ScreenshotUtils.captureScreenshot(driver, "ContactPage");
        test.addScreenCaptureFromPath(path);
        Assert.assertTrue(driver.getTitle().contains("Contact"));
    }
}
