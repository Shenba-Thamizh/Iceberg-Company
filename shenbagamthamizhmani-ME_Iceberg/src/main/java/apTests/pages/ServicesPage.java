package apTests.pages;

import org.openqa.selenium.WebDriver;

public class ServicesPage {
    private WebDriver driver;

    public ServicesPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}
