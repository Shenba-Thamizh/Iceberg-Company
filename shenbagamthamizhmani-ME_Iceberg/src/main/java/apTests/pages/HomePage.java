package apTests.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import apTests.utils.WaitUtils;

public class HomePage {
    private WebDriver driver;

    private By aboutLink = By.linkText("About");
    private By servicesLink = By.linkText("Services");
    private By contactLink = By.linkText("Contact");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void clickAboutLink() {
        WaitUtils.waitForElementClickable(driver, aboutLink, 10).click();
    }

    public void clickServicesLink() {
        WaitUtils.waitForElementClickable(driver, servicesLink, 10).click();
    }

    public void clickContactLink() {
        WaitUtils.waitForElementClickable(driver, contactLink, 10).click();
    }
}
