/**
 * @author: Navdeep
 * Date: 2025-11-27
 * Time: 10:02 a.m.
 */
package com.example.tests;

import com.example.driver.WebDriverFactory;
import com.example.locator.LocatorHealer;
import com.example.locator.LocatorStore;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

public class BaseTest {
    protected WebDriver driver;
    protected LocatorStore locatorStore;
    protected LocatorHealer healer;

    @BeforeClass
    public void setUp() {
        driver = WebDriverFactory.createChrome();
        locatorStore = new LocatorStore("locators.json"); // resource path
        healer = new LocatorHealer(driver, locatorStore);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}
